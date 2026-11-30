package com.example.domain.math

import com.example.domain.model.CalcOperation
import com.example.domain.model.CalculationExplanation
import com.example.domain.model.ExplanationStep
import com.example.domain.model.NumberSystem
import com.example.domain.model.ValidationResult
import java.math.BigInteger

internal object CalculatorExplanationEngine {

    private val converterEngine = ConverterEngine()

    fun generate(
        operands: List<ValidationResult.Valid>,
        scaledValues: List<BigInteger>,
        resultScaled: BigInteger,
        resultValue: String,
        maxFracLen: Int,
        system: NumberSystem,
        operation: CalcOperation
    ): CalculationExplanation {
        val base = system.base
        val opSym = operation.symbol
        val formattedOperands = operands.map { MathUnicode.formatWithBase(it.normalizedInput, system) }
        val problemExpr = "${formattedOperands.joinToString(" $opSym ")} = (?)${system.subscript}"
        val solvedExpr = "${formattedOperands.joinToString(" $opSym ")} = ${MathUnicode.formatWithBase(resultValue, system)}"

        val steps = mutableListOf<ExplanationStep>()
        var stepNum = 1

        // Compute decimal equivalents for verification
        val operandDecimals = operands.map { toExactDecimal(it, system) }
        val resultDec = toExactDecimal(parseValidFromResult(resultValue, system), system)

        when (operation) {
            CalcOperation.ADDITION -> {
                val allNonNeg = scaledValues.all { it >= BigInteger.ZERO }
                val allNonPos = scaledValues.all { it <= BigInteger.ZERO }

                if (allNonNeg || allNonPos) {
                    val isAllNeg = allNonPos && resultScaled < BigInteger.ZERO
                    val unsignedOperands = operands.map {
                        it.copy(
                            normalizedInput = it.normalizedInput.removePrefix("-"),
                            isNegative = false
                        )
                    }
                    if (isAllNeg) {
                        steps.add(
                            ExplanationStep(
                                stepNumber = stepNum++,
                                title = "Factor Out Negative Sign",
                                description = "All numbers are negative, so add their magnitudes and apply the negative sign at the end.",
                                calculationLines = listOf(
                                    "${formattedOperands.joinToString(" + ")} = −(${unsignedOperands.joinToString(" + ") { MathUnicode.formatWithBase(it.normalizedInput, system) }})"
                                )
                            )
                        )
                    }

                    stepNum = appendAdditionSteps(
                        steps = steps,
                        startStep = stepNum,
                        operands = unsignedOperands,
                        system = system,
                        maxFracLen = maxFracLen,
                        unsignedResult = resultValue.removePrefix("-"),
                        isFinalNegative = isAllNeg
                    )
                } else {
                    // Mixed signs: sum positive group, sum negative group, then subtract smaller magnitude from larger
                    val posOps = operands.filter { !it.isNegative }
                    val negOps = operands.filter { it.isNegative }.map {
                        it.copy(normalizedInput = it.normalizedInput.removePrefix("-"), isNegative = false)
                    }

                    val posSumScaled = scaledValues.filter { it >= BigInteger.ZERO }.fold(BigInteger.ZERO, BigInteger::add)
                    val negMagScaled = scaledValues.filter { it < BigInteger.ZERO }.fold(BigInteger.ZERO) { acc, v -> acc.add(v.abs()) }

                    val posSumStr = formatScaled(posSumScaled, system, maxFracLen)
                    val negMagStr = formatScaled(negMagScaled, system, maxFracLen)

                    val groupLines = mutableListOf<String>()
                    groupLines.add("Positive sum: ${posOps.joinToString(" + ") { it.normalizedInput }} = ($posSumStr)${system.subscript}")
                    groupLines.add("Negative magnitude sum: ${negOps.joinToString(" + ") { it.normalizedInput }} = ($negMagStr)${system.subscript}")

                    steps.add(
                        ExplanationStep(
                            stepNumber = stepNum++,
                            title = "Group Positive and Negative Numbers",
                            description = "Combine positive terms and negative magnitudes separately before subtracting.",
                            calculationLines = groupLines
                        )
                    )

                    val posValid = parseValidFromResult(posSumStr, system)
                    val negValid = parseValidFromResult(negMagStr, system)
                    val isFinalNeg = negMagScaled > posSumScaled
                    val larger = if (isFinalNeg) negValid else posValid
                    val smaller = if (isFinalNeg) posValid else negValid

                    if (isFinalNeg) {
                        steps.add(
                            ExplanationStep(
                                stepNumber = stepNum++,
                                title = "Compare Magnitudes",
                                description = "Since (${negMagStr})${system.subscript} > (${posSumStr})${system.subscript}, subtract the smaller magnitude and keep the negative sign.",
                                calculationLines = listOf("−((${negMagStr})${system.subscript} − (${posSumStr})${system.subscript})")
                            )
                        )
                    }

                    stepNum = appendSubtractionSteps(
                        steps = steps,
                        startStep = stepNum,
                        minuend = larger,
                        subtrahend = smaller,
                        system = system,
                        maxFracLen = maxFracLen,
                        unsignedResult = resultValue.removePrefix("-"),
                        isFinalNegative = isFinalNeg
                    )
                }
            }

            CalcOperation.SUBTRACTION -> {
                val a = operands[0]
                val b = operands[1]
                val aVal = scaledValues[0]
                val bVal = scaledValues[1]

                when {
                    !a.isNegative && !b.isNegative -> {
                        if (aVal >= bVal) {
                            stepNum = appendSubtractionSteps(
                                steps = steps,
                                startStep = stepNum,
                                minuend = a,
                                subtrahend = b,
                                system = system,
                                maxFracLen = maxFracLen,
                                unsignedResult = resultValue,
                                isFinalNegative = false
                            )
                        } else {
                            steps.add(
                                ExplanationStep(
                                    stepNumber = stepNum++,
                                    title = "Rewrite Subtraction for Negative Result",
                                    formula = "A − B = −(B − A) when A < B",
                                    description = "Since (${a.normalizedInput})${system.subscript} < (${b.normalizedInput})${system.subscript}, subtract the smaller number from the larger one and apply a minus sign.",
                                    calculationLines = listOf(
                                        "(${a.normalizedInput})${system.subscript} − (${b.normalizedInput})${system.subscript} = −((${b.normalizedInput})${system.subscript} − (${a.normalizedInput})${system.subscript})"
                                    )
                                )
                            )
                            stepNum = appendSubtractionSteps(
                                steps = steps,
                                startStep = stepNum,
                                minuend = b,
                                subtrahend = a,
                                system = system,
                                maxFracLen = maxFracLen,
                                unsignedResult = resultValue.removePrefix("-"),
                                isFinalNegative = true
                            )
                        }
                    }

                    !a.isNegative && b.isNegative -> {
                        val bPos = b.copy(normalizedInput = b.normalizedInput.removePrefix("-"), isNegative = false)
                        steps.add(
                            ExplanationStep(
                                stepNumber = stepNum++,
                                title = "Simplify Double Negative",
                                formula = "A − (−B) = A + B",
                                description = "Subtracting a negative number is equivalent to adding its positive magnitude.",
                                calculationLines = listOf(
                                    "(${a.normalizedInput})${system.subscript} − (${b.normalizedInput})${system.subscript} = (${a.normalizedInput})${system.subscript} + (${bPos.normalizedInput})${system.subscript}"
                                )
                            )
                        )
                        stepNum = appendAdditionSteps(
                            steps = steps,
                            startStep = stepNum,
                            operands = listOf(a, bPos),
                            system = system,
                            maxFracLen = maxFracLen,
                            unsignedResult = resultValue,
                            isFinalNegative = false
                        )
                    }

                    a.isNegative && !b.isNegative -> {
                        val aPos = a.copy(normalizedInput = a.normalizedInput.removePrefix("-"), isNegative = false)
                        steps.add(
                            ExplanationStep(
                                stepNumber = stepNum++,
                                title = "Combine Negative Terms",
                                formula = "−A − B = −(A + B)",
                                description = "Subtracting a positive value from a negative value adds their magnitudes with a negative sign.",
                                calculationLines = listOf(
                                    "(${a.normalizedInput})${system.subscript} − (${b.normalizedInput})${system.subscript} = −((${aPos.normalizedInput})${system.subscript} + (${b.normalizedInput})${system.subscript})"
                                )
                            )
                        )
                        stepNum = appendAdditionSteps(
                            steps = steps,
                            startStep = stepNum,
                            operands = listOf(aPos, b),
                            system = system,
                            maxFracLen = maxFracLen,
                            unsignedResult = resultValue.removePrefix("-"),
                            isFinalNegative = resultScaled < BigInteger.ZERO
                        )
                    }

                    else -> {
                        // -A - (-B) = B - A
                        val aPos = a.copy(normalizedInput = a.normalizedInput.removePrefix("-"), isNegative = false)
                        val bPos = b.copy(normalizedInput = b.normalizedInput.removePrefix("-"), isNegative = false)
                        steps.add(
                            ExplanationStep(
                                stepNumber = stepNum++,
                                title = "Simplify Signs",
                                formula = "−A − (−B) = B − A",
                                description = "Subtracting a negative term turns it into addition.",
                                calculationLines = listOf(
                                    "(${a.normalizedInput})${system.subscript} − (${b.normalizedInput})${system.subscript} = (${bPos.normalizedInput})${system.subscript} − (${aPos.normalizedInput})${system.subscript}"
                                )
                            )
                        )
                        val aMag = aVal.abs()
                        val bMag = bVal.abs()
                        val isFinalNeg = bMag < aMag
                        val larger = if (isFinalNeg) aPos else bPos
                        val smaller = if (isFinalNeg) bPos else aPos
                        stepNum = appendSubtractionSteps(
                            steps = steps,
                            startStep = stepNum,
                            minuend = larger,
                            subtrahend = smaller,
                            system = system,
                            maxFracLen = maxFracLen,
                            unsignedResult = resultValue.removePrefix("-"),
                            isFinalNegative = isFinalNeg
                        )
                    }
                }
            }
        }

        val methodTitle = when (operation) {
            CalcOperation.ADDITION -> "Base-$base Column Addition (with Carry)"
            CalcOperation.SUBTRACTION -> "Base-$base Column Subtraction (with Borrow)"
        }

        val intro = when (operation) {
            CalcOperation.ADDITION ->
                "Align the numbers by their radix point and add digits from right to left in ${system.displayName} (Base $base). Whenever a column sum reaches $base or more, carry (sum ÷ $base) to the next column on the left."
            CalcOperation.SUBTRACTION ->
                "Align the numbers by their radix point and subtract digits from right to left in ${system.displayName} (Base $base). Whenever a top digit is smaller than the bottom digit, borrow 1 group of $base from the next column on the left."
        }

        val decExpr = "${operandDecimals.joinToString(" $opSym ")} = $resultDec"
        val verification = "Decimal check: $decExpr, which equals ${MathUnicode.formatWithBase(resultValue, system)}."

        return CalculationExplanation(
            problemExpression = problemExpr,
            solvedExpression = solvedExpr,
            numberSystem = system,
            operation = operation,
            methodTitle = methodTitle,
            introduction = intro,
            steps = steps,
            finalAnswer = solvedExpr,
            verificationNote = verification
        )
    }

    private fun appendAdditionSteps(
        steps: MutableList<ExplanationStep>,
        startStep: Int,
        operands: List<ValidationResult.Valid>,
        system: NumberSystem,
        maxFracLen: Int,
        unsignedResult: String,
        isFinalNegative: Boolean
    ): Int {
        var stepNum = startStep
        val base = system.base
        val maxIntLen = operands.maxOf { it.integerPart.length }

        val alignedInt = operands.map { it.integerPart.padStart(maxIntLen, '0') }
        val alignedFrac = operands.map { it.fractionPart.padEnd(maxFracLen, '0') }
        val fullStrings = operands.indices.map { idx ->
            if (maxFracLen > 0) "${alignedInt[idx]}.${alignedFrac[idx]}" else alignedInt[idx]
        }

        // Step: Align operands
        val alignLines = fullStrings.mapIndexed { idx, s ->
            val prefix = if (idx == fullStrings.lastIndex) "+ " else "  "
            "$prefix$s"
        }
        steps.add(
            ExplanationStep(
                stepNumber = stepNum++,
                title = "Align Digits Around the Radix Point",
                description = "Pad integer parts on the left and fractional parts on the right with zeros so every column lines up.",
                calculationLines = alignLines
            )
        )

        // Step: Column-by-column addition right-to-left
        val rawDigitColumns = operands.indices.map { idx -> alignedInt[idx] + alignedFrac[idx] }
        val totalCols = maxIntLen + maxFracLen
        val colLines = mutableListOf<String>()
        val resultDigits = CharArray(totalCols)
        var carry = 0

        for (offset in 0 until totalCols) {
            val strIdx = totalCols - 1 - offset
            val power = offset - maxFracLen
            val posLabel = "$base${MathUnicode.toSuperscript(power)}"

            val digitsInCol = rawDigitColumns.map { chStr ->
                system.charToDigit(chStr[strIdx]) ?: 0
            }
            val sum = digitsInCol.sum() + carry
            val writeDigit = sum % base
            val nextCarry = sum / base
            resultDigits[strIdx] = system.digitToChar(writeDigit)

            val termsText = digitsInCol.map { d ->
                val sym = system.digitToChar(d)
                if (base == 16 && d >= 10) "$sym($d)" else "$sym"
            }.joinToString(" + ")

            val carryText = if (carry > 0) " + carry $carry" else ""
            val writeChar = system.digitToChar(writeDigit)
            val writeText = if (base == 16 && writeDigit >= 10) "$writeChar($writeDigit)" else "$writeChar"
            val sumInBase = if (sum >= base) " = (${converterEngine.formatIntegerInBase(BigInteger.valueOf(sum.toLong()), base)})${system.subscript}" else ""

            colLines.add("$posLabel: $termsText$carryText = $sum$sumInBase → write $writeText, carry $nextCarry")
            carry = nextCarry
        }

        val finalCarryDigits = mutableListOf<Char>()
        var remCarry = carry
        while (remCarry > 0) {
            finalCarryDigits.add(system.digitToChar(remCarry % base))
            remCarry /= base
        }
        val carryPrefix = finalCarryDigits.reversed().joinToString("")
        if (carryPrefix.isNotEmpty()) {
            colLines.add("Remaining carry → prepend $carryPrefix")
        }

        val combinedRawDigits = carryPrefix + String(resultDigits)
        val combinedWithDot = if (maxFracLen > 0) {
            val splitAt = combinedRawDigits.length - maxFracLen
            "${combinedRawDigits.substring(0, splitAt)}.${combinedRawDigits.substring(splitAt)}"
        } else {
            combinedRawDigits
        }

        steps.add(
            ExplanationStep(
                stepNumber = stepNum++,
                title = "Add Column by Column (Right to Left) with Carry",
                formula = "columnSum = Σdigits + carryIn;  write = sum mod $base;  carryOut = sum ÷ $base",
                description = "Add each column from right to left, carrying multiples of $base to the next column.",
                calculationLines = colLines,
                resultHighlight = "($combinedWithDot)${system.subscript}"
            )
        )

        // Step: Format final result
        val signedOut = if (isFinalNegative && unsignedResult != "0") "-$unsignedResult" else unsignedResult
        val finalLines = mutableListOf<String>()
        if (combinedWithDot != unsignedResult) {
            finalLines.add("Trim extra outer zeros: ($unsignedResult)${system.subscript}")
        } else {
            finalLines.add("Result: ($unsignedResult)${system.subscript}")
        }
        if (isFinalNegative && unsignedResult != "0") {
            finalLines.add("Apply negative sign: ($signedOut)${system.subscript}")
        }

        steps.add(
            ExplanationStep(
                stepNumber = stepNum++,
                title = "Write Final ${system.displayName} Sum",
                description = "Clean any redundant outer zeros to obtain the final answer.",
                calculationLines = finalLines,
                resultHighlight = MathUnicode.formatWithBase(signedOut, system)
            )
        )

        return stepNum
    }

    private fun appendSubtractionSteps(
        steps: MutableList<ExplanationStep>,
        startStep: Int,
        minuend: ValidationResult.Valid,
        subtrahend: ValidationResult.Valid,
        system: NumberSystem,
        maxFracLen: Int,
        unsignedResult: String,
        isFinalNegative: Boolean
    ): Int {
        var stepNum = startStep
        val base = system.base
        val maxIntLen = maxOf(minuend.integerPart.length, subtrahend.integerPart.length)

        val minInt = minuend.integerPart.padStart(maxIntLen, '0')
        val subInt = subtrahend.integerPart.padStart(maxIntLen, '0')
        val minFrac = minuend.fractionPart.padEnd(maxFracLen, '0')
        val subFrac = subtrahend.fractionPart.padEnd(maxFracLen, '0')

        val minDisplay = if (maxFracLen > 0) "$minInt.$minFrac" else minInt
        val subDisplay = if (maxFracLen > 0) "$subInt.$subFrac" else subInt

        steps.add(
            ExplanationStep(
                stepNumber = stepNum++,
                title = "Align Digits Around the Radix Point",
                description = "Pad integer and fractional parts with zeros so corresponding place values align.",
                calculationLines = listOf(
                    "  $minDisplay",
                    "− $subDisplay"
                )
            )
        )

        val minCols = minInt + minFrac
        val subCols = subInt + subFrac
        val totalCols = maxIntLen + maxFracLen
        val colLines = mutableListOf<String>()
        val resultDigits = CharArray(totalCols)
        var borrow = 0

        for (offset in 0 until totalCols) {
            val strIdx = totalCols - 1 - offset
            val power = offset - maxFracLen
            val posLabel = "$base${MathUnicode.toSuperscript(power)}"

            val d1Orig = system.charToDigit(minCols[strIdx]) ?: 0
            val d2 = system.charToDigit(subCols[strIdx]) ?: 0
            val d1AfterBorrow = d1Orig - borrow

            val d1Label = formatDigitLabel(d1Orig, system)
            val d2Label = formatDigitLabel(d2, system)

            if (d1AfterBorrow < d2) {
                val borrowedTop = d1AfterBorrow + base
                val diff = borrowedTop - d2
                resultDigits[strIdx] = system.digitToChar(diff)
                val diffLabel = formatDigitLabel(diff, system)
                val borrowNote = if (borrow > 0) "($d1Label − borrow 1)" else d1Label
                colLines.add("$posLabel: $borrowNote < $d2Label → borrow $base → $borrowedTop − $d2 = $diffLabel (next borrow = 1)")
                borrow = 1
            } else {
                val diff = d1AfterBorrow - d2
                resultDigits[strIdx] = system.digitToChar(diff)
                val diffLabel = formatDigitLabel(diff, system)
                val topNote = if (borrow > 0) "($d1Label − borrow 1 = $d1AfterBorrow)" else d1Label
                colLines.add("$posLabel: $topNote − $d2Label = $diffLabel (borrow = 0)")
                borrow = 0
            }
        }

        val combinedRaw = String(resultDigits)
        val combinedWithDot = if (maxFracLen > 0) {
            val splitAt = combinedRaw.length - maxFracLen
            "${combinedRaw.substring(0, splitAt)}.${combinedRaw.substring(splitAt)}"
        } else {
            combinedRaw
        }

        steps.add(
            ExplanationStep(
                stepNumber = stepNum++,
                title = "Subtract Column by Column (Right to Left) with Borrow",
                formula = "If (top − borrowIn) < bottom, add $base to top and set borrowOut = 1",
                description = "Subtract each column from right to left, borrowing 1 group of $base from the next higher column whenever needed.",
                calculationLines = colLines,
                resultHighlight = "($combinedWithDot)${system.subscript}"
            )
        )

        val signedOut = if (isFinalNegative && unsignedResult != "0") "-$unsignedResult" else unsignedResult
        val finalLines = mutableListOf<String>()
        if (combinedWithDot != unsignedResult) {
            finalLines.add("Remove leading/trailing zeros: ($unsignedResult)${system.subscript}")
        } else {
            finalLines.add("Result: ($unsignedResult)${system.subscript}")
        }
        if (isFinalNegative && unsignedResult != "0") {
            finalLines.add("Apply negative sign: ($signedOut)${system.subscript}")
        }

        steps.add(
            ExplanationStep(
                stepNumber = stepNum++,
                title = "Write Final ${system.displayName} Difference",
                description = "Remove redundant outer zeros to write the simplified result.",
                calculationLines = finalLines,
                resultHighlight = MathUnicode.formatWithBase(signedOut, system)
            )
        )

        return stepNum
    }

    private fun formatDigitLabel(digit: Int, system: NumberSystem): String {
        val ch = system.digitToChar(digit)
        return if (system == NumberSystem.HEXADECIMAL && digit >= 10) "$ch($digit)" else "$ch"
    }

    private fun formatScaled(scaled: BigInteger, system: NumberSystem, maxFracLen: Int): String {
        return CalculatorEngine().formatScaledToBase(scaled, system, maxFracLen)
    }

    private fun parseValidFromResult(value: String, system: NumberSystem): ValidationResult.Valid {
        return when (val v = converterEngine.validateInput(value, system)) {
            is ValidationResult.Valid -> v
            is ValidationResult.Invalid -> ValidationResult.Valid("0", false, "0", "")
        }
    }

    private fun toExactDecimal(valid: ValidationResult.Valid, system: NumberSystem): String {
        if (system == NumberSystem.DECIMAL) return valid.normalizedInput
        val intVal = converterEngine.parseIntegerInBase(valid.integerPart, system.base)
        val (fNum, fDen) = converterEngine.parseFractionRational(valid.fractionPart, system.base)
        val unsigned = converterEngine.computeExactDecimalString(intVal, fNum, fDen)
        return if (valid.isNegative && unsigned != "0") "-$unsigned" else unsigned
    }
}
