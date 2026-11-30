package com.example.domain.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleMode {
    DEG,
    RAD
}

data class ScientificEvalResult(
    val value: Double,
    val formattedDecimal: String,
    val formattedFraction: String?
)

class ScientificCalculatorEngine {

    fun evaluate(
        expression: String,
        angleMode: AngleMode,
        ansValue: Double = 0.0
    ): Result<ScientificEvalResult> {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter an expression"))
        }

        return runCatching {
            val balanced = autoCloseParentheses(trimmed)
            val tokens = tokenize(balanced, ansValue)
            if (tokens.isEmpty()) {
                throw IllegalArgumentException("Enter an expression")
            }
            val parser = Parser(tokens, angleMode)
            val rawValue = parser.parseExpression()
            if (parser.hasMore()) {
                throw IllegalArgumentException("Syntax ERROR")
            }
            if (rawValue.isNaN() || rawValue.isInfinite()) {
                throw ArithmeticException("Math ERROR")
            }
            val cleaned = cleanFloatingNoise(rawValue)
            ScientificEvalResult(
                value = cleaned,
                formattedDecimal = formatDecimal(cleaned),
                formattedFraction = toMixedOrSimpleFraction(cleaned)
            )
        }
    }

    private fun autoCloseParentheses(expr: String): String {
        var openCount = 0
        for (ch in expr) {
            if (ch == '(') openCount++
            else if (ch == ')' && openCount > 0) openCount--
        }
        return if (openCount > 0) expr + ")".repeat(openCount) else expr
    }

    private sealed interface Token {
        data class Num(val value: Double) : Token
        data class Func(val name: String) : Token
        data class Op(val symbol: String) : Token
        data object LParen : Token
        data object RParen : Token
        data object Factorial : Token
        data object Square : Token
        data object Reciprocal : Token
        data object Percent : Token
    }

    private fun tokenize(input: String, ansValue: Double): List<Token> {
        val rawTokens = mutableListOf<Token>()
        var i = 0
        val n = input.length

        while (i < n) {
            val ch = input[i]
            if (ch.isWhitespace()) {
                i++
                continue
            }

            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotSeen = false
                    while (i < n && (input[i].isDigit() || (input[i] == '.' && !dotSeen))) {
                        if (input[i] == '.') dotSeen = true
                        i++
                    }
                    // Scientific E notation like 1.5E-3 or 2E5
                    if (i < n && (input[i] == 'E' || input[i] == 'e') &&
                        (i + 1 < n && (input[i + 1].isDigit() || input[i + 1] == '+' || input[i + 1] == '-' || input[i + 1] == '−'))
                    ) {
                        val expLookahead = if (input[i + 1] == '+' || input[i + 1] == '-' || input[i + 1] == '−') i + 2 else i + 1
                        if (expLookahead < n && input[expLookahead].isDigit()) {
                            i++ // consume E
                            if (input[i] == '+' || input[i] == '-' || input[i] == '−') i++
                            while (i < n && input[i].isDigit()) i++
                        }
                    }
                    val numStr = input.substring(start, i).replace('−', '-')
                    val num = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Syntax ERROR")
                    rawTokens.add(Token.Num(num))
                }

                ch == 'π' -> {
                    rawTokens.add(Token.Num(PI))
                    i++
                }

                ch == '√' -> {
                    rawTokens.add(Token.Func("sqrt"))
                    i++
                }

                ch == '²' -> {
                    rawTokens.add(Token.Square)
                    i++
                }

                ch == '!' -> {
                    rawTokens.add(Token.Factorial)
                    i++
                }

                ch == '%' -> {
                    rawTokens.add(Token.Percent)
                    i++
                }

                ch == '(' -> {
                    rawTokens.add(Token.LParen)
                    i++
                }

                ch == ')' -> {
                    rawTokens.add(Token.RParen)
                    i++
                }

                ch == '+' -> {
                    rawTokens.add(Token.Op("+"))
                    i++
                }

                ch == '-' || ch == '−' -> {
                    rawTokens.add(Token.Op("-"))
                    i++
                }

                ch == '*' || ch == '×' -> {
                    rawTokens.add(Token.Op("*"))
                    i++
                }

                ch == '/' || ch == '÷' || ch == '⌟' -> {
                    rawTokens.add(Token.Op("/"))
                    i++
                }

                ch == '^' -> {
                    rawTokens.add(Token.Op("^"))
                    i++
                }

                // Multi-character identifiers: sin⁻¹(, cos⁻¹(, tan⁻¹(, sinh(, cosh(, tanh(, sin(, cos(, tan(, log(, ln(, sqrt(, Ans, e, ⁻¹
                ch == '⁻' && input.startsWith("⁻¹", i) -> {
                    rawTokens.add(Token.Reciprocal)
                    i += 2
                }

                ch.isLetter() -> {
                    val matched = matchIdentifier(input, i)
                    when (matched) {
                        "Ans" -> {
                            rawTokens.add(Token.Num(ansValue))
                            i += 3
                        }
                        "e" -> {
                            rawTokens.add(Token.Num(Math.E))
                            i += 1
                        }
                        "pi" -> {
                            rawTokens.add(Token.Num(PI))
                            i += 2
                        }
                        "sin⁻¹", "cos⁻¹", "tan⁻¹",
                        "sinh⁻¹", "cosh⁻¹", "tanh⁻¹",
                        "asin", "acos", "atan",
                        "asinh", "acosh", "atanh",
                        "sinh", "cosh", "tanh",
                        "sin", "cos", "tan",
                        "log", "ln", "sqrt" -> {
                            rawTokens.add(Token.Func(matched))
                            i += matched.length
                        }
                        else -> throw IllegalArgumentException("Syntax ERROR")
                    }
                }

                else -> throw IllegalArgumentException("Syntax ERROR")
            }
        }

        // Insert implicit multiplication where appropriate:
        // e.g. Num -> LParen, Num -> Func, Num -> Num (like 2π or 2e), RParen -> LParen, RParen -> Num, RParen -> Func, Factorial/Square/Reciprocal/Percent -> Num/LParen/Func
        val finalTokens = mutableListOf<Token>()
        for (idx in rawTokens.indices) {
            val curr = rawTokens[idx]
            if (idx > 0) {
                val prev = rawTokens[idx - 1]
                val prevEndsValue = prev is Token.Num || prev is Token.RParen ||
                    prev is Token.Factorial || prev is Token.Square || prev is Token.Reciprocal || prev is Token.Percent
                val currStartsValue = curr is Token.Num || curr is Token.LParen || curr is Token.Func
                if (prevEndsValue && currStartsValue) {
                    finalTokens.add(Token.Op("*"))
                }
            }
            finalTokens.add(curr)
        }
        return finalTokens
    }

    private fun matchIdentifier(input: String, index: Int): String {
        val candidates = listOf(
            "sinh⁻¹", "cosh⁻¹", "tanh⁻¹",
            "sin⁻¹", "cos⁻¹", "tan⁻¹",
            "asinh", "acosh", "atanh",
            "sinh", "cosh", "tanh",
            "asin", "acos", "atan",
            "sqrt", "sin", "cos", "tan",
            "log", "Ans", "ln", "pi", "e"
        )
        for (cand in candidates) {
            if (input.startsWith(cand, startIndex = index)) {
                return cand
            }
        }
        return ""
    }

    private inner class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
                    consume()
                    val right = parseTerm()
                    left = if (t.symbol == "+") left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == "*" || t.symbol == "/")) {
                    consume()
                    val right = parseUnary()
                    if (t.symbol == "*") {
                        left *= right
                    } else {
                        if (abs(right) == 0.0) throw ArithmeticException("Math ERROR")
                        left /= right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val t = peek()
            if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
                consume()
                val v = parseUnary()
                return if (t.symbol == "-") -v else v
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val t = peek()
            if (t is Token.Op && t.symbol == "^") {
                consume()
                // Right-associative; unary allowed in exponent e.g. 10^-2
                val exponent = parseUnary()
                val res = base.pow(exponent)
                if (res.isNaN() || res.isInfinite()) throw ArithmeticException("Math ERROR")
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Factorial -> {
                        consume()
                        value = computeFactorial(value)
                    }
                    is Token.Square -> {
                        consume()
                        value *= value
                    }
                    is Token.Reciprocal -> {
                        consume()
                        if (abs(value) == 0.0) throw ArithmeticException("Math ERROR")
                        value = 1.0 / value
                    }
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            return when (val t = peek()) {
                is Token.Num -> {
                    consume()
                    t.value
                }
                is Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RParen) {
                        throw IllegalArgumentException("Syntax ERROR")
                    }
                    consume()
                    inner
                }
                is Token.Func -> {
                    consume()
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() !is Token.RParen) {
                            throw IllegalArgumentException("Syntax ERROR")
                        }
                        consume()
                        inner
                    } else {
                        // Allow e.g. √9 or sin30 without parentheses just like FX-100MS
                        parseUnary()
                    }
                    applyFunction(t.name, arg)
                }
                else -> throw IllegalArgumentException("Syntax ERROR")
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
            return when (name) {
                "sin" -> cleanTrigZero(sin(rad))
                "cos" -> cleanTrigZero(cos(rad))
                "tan" -> {
                    val c = cleanTrigZero(cos(rad))
                    if (c == 0.0) throw ArithmeticException("Math ERROR")
                    cleanTrigZero(tan(rad))
                }
                "sin⁻¹", "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Math ERROR")
                    val r = asin(arg)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(r) else r
                }
                "cos⁻¹", "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Math ERROR")
                    val r = acos(arg)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(r) else r
                }
                "tan⁻¹", "atan" -> {
                    val r = atan(arg)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(r) else r
                }
                "sinh" -> sinh(arg)
                "cosh" -> cosh(arg)
                "tanh" -> tanh(arg)
                "sinh⁻¹", "asinh" -> asinh(arg)
                "cosh⁻¹", "acosh" -> {
                    if (arg < 1.0) throw ArithmeticException("Math ERROR")
                    acosh(arg)
                }
                "tanh⁻¹", "atanh" -> {
                    if (arg <= -1.0 || arg >= 1.0) throw ArithmeticException("Math ERROR")
                    atanh(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw ArithmeticException("Math ERROR")
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw ArithmeticException("Math ERROR")
                    ln(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw ArithmeticException("Math ERROR")
                    sqrt(arg)
                }
                else -> throw IllegalArgumentException("Syntax ERROR")
            }
        }

        private fun computeFactorial(value: Double): Double {
            if (value < 0.0 || abs(value - floor(value)) > 1e-12 || value > 170.0) {
                throw ArithmeticException("Math ERROR")
            }
            val n = value.roundToLong().toInt()
            var acc = 1.0
            for (k in 2..n) {
                acc *= k
            }
            return acc
        }
    }

    private fun cleanTrigZero(v: Double): Double = if (abs(v) < 1e-13) 0.0 else v

    private fun cleanFloatingNoise(v: Double): Double {
        if (abs(v) < 1e-14) return 0.0
        val rounded = v.toBigDecimal().round(MathContext(12, RoundingMode.HALF_UP)).toDouble()
        return if (abs(rounded) == 0.0) 0.0 else rounded
    }

    internal fun formatDecimal(value: Double): String {
        if (value == 0.0) return "0"
        val bd = BigDecimal.valueOf(value)
            .round(MathContext(10, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val absVal = abs(value)
        return if (absVal >= 1e10 || (absVal > 0 && absVal < 1e-7)) {
            bd.toString()
        } else {
            bd.toPlainString()
        }
    }

    /**
     * Converts a terminating or clean rational number into a simplified fraction string (e.g. "3/4"),
     * returning null for integers or irrational numbers like pi.
     */
    internal fun toMixedOrSimpleFraction(value: Double): String? {
        if (value.isNaN() || value.isInfinite()) return null
        val absVal = abs(value)
        if (absVal > 1e7 || abs(value - value.roundToLong()) < 1e-10) return null

        // Continued fraction approximation
        val sign = if (value < 0) -1L else 1L
        var x = absVal
        var h1 = 1L
        var h0 = 0L
        var k1 = 0L
        var k0 = 1L
        var b = floor(x)
        var guard = 0
        while (guard++ < 30) {
            val h2 = b.toLong() * h1 + h0
            val k2 = b.toLong() * k1 + k0
            if (k2 > 10000L || h2 > 1_000_000_000L) break
            h0 = h1
            h1 = h2
            k0 = k1
            k1 = k2
            val frac = x - b
            if (frac < 1e-10) break
            x = 1.0 / frac
            b = floor(x)
        }
        if (k1 <= 1L) return null
        val approx = h1.toDouble() / k1.toDouble()
        if (abs(approx - absVal) > 1e-9) return null
        return "${sign * h1}/$k1"
    }
}
