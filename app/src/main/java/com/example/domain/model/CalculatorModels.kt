package com.example.domain.model

enum class CalcOperation(
    val symbol: String,
    val displayName: String
) {
    ADDITION("+", "Addition"),
    SUBTRACTION("−", "Subtraction")
}

data class CalculationExplanation(
    val problemExpression: String,
    val solvedExpression: String,
    val numberSystem: NumberSystem,
    val operation: CalcOperation,
    val methodTitle: String,
    val introduction: String,
    val steps: List<ExplanationStep>,
    val finalAnswer: String,
    val verificationNote: String
)

data class CalculationResult(
    val operands: List<String>,
    val numberSystem: NumberSystem,
    val operation: CalcOperation,
    val resultValue: String,
    val isNegative: Boolean,
    val explanation: CalculationExplanation
)
