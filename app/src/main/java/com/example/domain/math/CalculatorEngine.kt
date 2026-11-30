package com.example.domain.math

import com.example.domain.model.CalcOperation
import com.example.domain.model.CalculationResult
import com.example.domain.model.NumberSystem
import com.example.domain.model.ValidationResult
import java.math.BigInteger

class CalculatorEngine {

    private val converterEngine = ConverterEngine()

    fun validateLiveOperand(raw: String, system: NumberSystem): String? =
        converterEngine.validateLiveInput(raw, system)

    fun calculate(
        rawOperands: List<String>,
        system: NumberSystem,
        operation: CalcOperation
    ): Result<CalculationResult> {
        val expectedMin = 2
        if (rawOperands.size < expectedMin) {
            return Result.failure(IllegalArgumentException("Enter at least two ${system.displayName} numbers."))
        }
        val effectiveRaw = if (operation == CalcOperation.SUBTRACTION) {
            rawOperands.take(2)
        } else {
            rawOperands
        }

        val validatedList = mutableListOf<ValidationResult.Valid>()
        for ((index, raw) in effectiveRaw.withIndex()) {
            when (val res = converterEngine.validateInput(raw, system)) {
                is ValidationResult.Invalid -> {
                    return Result.failure(
                        IllegalArgumentException("Number ${index + 1}: ${res.message}")
                    )
                }
                is ValidationResult.Valid -> validatedList.add(res)
            }
        }

        val maxFracLen = validatedList.maxOf { it.fractionPart.length }
        val scaledValues = validatedList.map { valid ->
            parseScaledInteger(valid, system.base, maxFracLen)
        }

        val combinedScaled = when (operation) {
            CalcOperation.ADDITION -> scaledValues.fold(BigInteger.ZERO) { acc, v -> acc.add(v) }
            CalcOperation.SUBTRACTION -> scaledValues[0].subtract(scaledValues[1])
        }

        val resultValue = formatScaledToBase(combinedScaled, system, maxFracLen)
        val isNegative = combinedScaled < BigInteger.ZERO

        val explanation = CalculatorExplanationEngine.generate(
            operands = validatedList,
            scaledValues = scaledValues,
            resultScaled = combinedScaled,
            resultValue = resultValue,
            maxFracLen = maxFracLen,
            system = system,
            operation = operation
        )

        return Result.success(
            CalculationResult(
                operands = validatedList.map { it.normalizedInput },
                numberSystem = system,
                operation = operation,
                resultValue = resultValue,
                isNegative = isNegative,
                explanation = explanation
            )
        )
    }

    internal fun parseScaledInteger(
        valid: ValidationResult.Valid,
        base: Int,
        maxFracLen: Int
    ): BigInteger {
        val paddedFrac = valid.fractionPart.padEnd(maxFracLen, '0')
        val combinedDigits = valid.integerPart + paddedFrac
        val unsigned = converterEngine.parseIntegerInBase(combinedDigits, base)
        return if (valid.isNegative && unsigned != BigInteger.ZERO) {
            unsigned.negate()
        } else {
            unsigned
        }
    }

    internal fun formatScaledToBase(
        scaled: BigInteger,
        system: NumberSystem,
        maxFracLen: Int
    ): String {
        if (scaled == BigInteger.ZERO) return "0"
        val isNeg = scaled < BigInteger.ZERO
        val absDigits = converterEngine.formatIntegerInBase(scaled.abs(), system.base)

        val unsignedFormatted = if (maxFracLen == 0) {
            absDigits
        } else {
            val padded = absDigits.padStart(maxFracLen + 1, '0')
            val intPart = padded.substring(0, padded.length - maxFracLen)
            val fracPart = padded.substring(padded.length - maxFracLen).trimEnd('0')
            if (fracPart.isEmpty()) intPart else "$intPart.$fracPart"
        }

        return if (isNeg && unsignedFormatted != "0") "-$unsignedFormatted" else unsignedFormatted
    }
}
