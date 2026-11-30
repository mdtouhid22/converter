package com.example

import com.example.domain.math.CalculatorEngine
import com.example.domain.model.CalcOperation
import com.example.domain.model.NumberSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private val engine = CalculatorEngine()

    @Test
    fun `addition works accurately across all four bases with carry explanations`() {
        val bin = engine.calculate(listOf("1010", "1101"), NumberSystem.BINARY, CalcOperation.ADDITION).getOrThrow()
        assertEquals("10111", bin.resultValue)
        assertTrue(bin.explanation.steps.any { it.title.contains("Carry", ignoreCase = true) })

        val dec = engine.calculate(listOf("125", "75"), NumberSystem.DECIMAL, CalcOperation.ADDITION).getOrThrow()
        assertEquals("200", dec.resultValue)

        val oct = engine.calculate(listOf("17", "25"), NumberSystem.OCTAL, CalcOperation.ADDITION).getOrThrow()
        assertEquals("44", oct.resultValue)

        val hex = engine.calculate(listOf("a5", "1B"), NumberSystem.HEXADECIMAL, CalcOperation.ADDITION).getOrThrow()
        assertEquals("C0", hex.resultValue)
        assertTrue(hex.explanation.verificationNote.contains("192"))
    }

    @Test
    fun `subtraction works accurately across all four bases with borrow explanations`() {
        val bin = engine.calculate(listOf("10110", "1010"), NumberSystem.BINARY, CalcOperation.SUBTRACTION).getOrThrow()
        assertEquals("1100", bin.resultValue)
        assertTrue(bin.explanation.steps.any { it.title.contains("Borrow", ignoreCase = true) })

        val dec = engine.calculate(listOf("150", "75"), NumberSystem.DECIMAL, CalcOperation.SUBTRACTION).getOrThrow()
        assertEquals("75", dec.resultValue)

        val oct = engine.calculate(listOf("75", "25"), NumberSystem.OCTAL, CalcOperation.SUBTRACTION).getOrThrow()
        assertEquals("50", oct.resultValue)

        val hex = engine.calculate(listOf("FF", "1A"), NumberSystem.HEXADECIMAL, CalcOperation.SUBTRACTION).getOrThrow()
        assertEquals("E5", hex.resultValue)
    }

    @Test
    fun `multi operand addition and fractional arithmetic are exact`() {
        val multiBin = engine.calculate(
            listOf("101", "11", "110"),
            NumberSystem.BINARY,
            CalcOperation.ADDITION
        ).getOrThrow()
        assertEquals("1110", multiBin.resultValue)

        val fracBin = engine.calculate(
            listOf("10.11", "1.01"),
            NumberSystem.BINARY,
            CalcOperation.ADDITION
        ).getOrThrow()
        assertEquals("100", fracBin.resultValue)

        val fracHex = engine.calculate(
            listOf("A.8", "2.C"),
            NumberSystem.HEXADECIMAL,
            CalcOperation.SUBTRACTION
        ).getOrThrow()
        assertEquals("7.C", fracHex.resultValue)

        val fracOct = engine.calculate(
            listOf("12.5", "3.4"),
            NumberSystem.OCTAL,
            CalcOperation.ADDITION
        ).getOrThrow()
        assertEquals("16.1", fracOct.resultValue)
    }

    @Test
    fun `negative results and negative operands are computed accurately`() {
        val negSub = engine.calculate(
            listOf("1010", "10110"),
            NumberSystem.BINARY,
            CalcOperation.SUBTRACTION
        ).getOrThrow()
        assertEquals("-1100", negSub.resultValue)
        assertTrue(negSub.isNegative)
        assertTrue(negSub.explanation.steps.any { it.title.contains("Borrow", ignoreCase = true) })

        val negHex = engine.calculate(
            listOf("1A", "FF"),
            NumberSystem.HEXADECIMAL,
            CalcOperation.SUBTRACTION
        ).getOrThrow()
        assertEquals("-E5", negHex.resultValue)
        assertTrue(negHex.isNegative)

        val mixedAdd = engine.calculate(
            listOf("-5", "12"),
            NumberSystem.DECIMAL,
            CalcOperation.ADDITION
        ).getOrThrow()
        assertEquals("7", mixedAdd.resultValue)
        assertFalse(mixedAdd.isNegative)

        val doubleNegSub = engine.calculate(
            listOf("10", "-5"),
            NumberSystem.DECIMAL,
            CalcOperation.SUBTRACTION
        ).getOrThrow()
        assertEquals("15", doubleNegSub.resultValue)
    }

    @Test
    fun `invalid digits for selected base are rejected cleanly`() {
        val badBin = engine.calculate(listOf("102", "101"), NumberSystem.BINARY, CalcOperation.ADDITION)
        assertTrue(badBin.isFailure)

        val badOct = engine.calculate(listOf("78", "12"), NumberSystem.OCTAL, CalcOperation.SUBTRACTION)
        assertTrue(badOct.isFailure)

        val badHex = engine.calculate(listOf("1G", "1A"), NumberSystem.HEXADECIMAL, CalcOperation.ADDITION)
        assertTrue(badHex.isFailure)
    }
}
