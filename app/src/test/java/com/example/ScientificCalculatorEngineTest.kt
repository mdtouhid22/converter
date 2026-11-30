package com.example

import com.example.domain.math.AngleMode
import com.example.domain.math.ScientificCalculatorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class ScientificCalculatorEngineTest {

    private val engine = ScientificCalculatorEngine()

    @Test
    fun `trig functions work accurately in DEG and RAD modes`() {
        assertEquals("0.5", engine.evaluate("sin(30)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0", engine.evaluate("cos(90)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("1", engine.evaluate("tan(45)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertTrue(engine.evaluate("tan(90)", AngleMode.DEG).isFailure)

        assertEquals("1", engine.evaluate("sin(π÷2)", AngleMode.RAD).getOrThrow().formattedDecimal)
        assertEquals("-1", engine.evaluate("cos(π)", AngleMode.RAD).getOrThrow().formattedDecimal)
    }

    @Test
    fun `inverse trig functions respect DEG and RAD modes and domain`() {
        assertEquals("30", engine.evaluate("sin⁻¹(0.5)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("60", engine.evaluate("cos⁻¹(0.5)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("45", engine.evaluate("tan⁻¹(1)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertTrue(engine.evaluate("sin⁻¹(2)", AngleMode.DEG).isFailure)

        val radRes = engine.evaluate("sin⁻¹(1)", AngleMode.RAD).getOrThrow().value
        assertEquals(PI / 2.0, radRes, 1e-8)
    }

    @Test
    fun `hyperbolic, logarithms, exponentials, powers, roots, reciprocal, and factorial`() {
        assertEquals("0", engine.evaluate("sinh(0)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("1", engine.evaluate("cosh(0)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0", engine.evaluate("tanh(0)", AngleMode.DEG).getOrThrow().formattedDecimal)

        assertEquals("2", engine.evaluate("log(100)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("1", engine.evaluate("ln(e)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("1000", engine.evaluate("10^3", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("1", engine.evaluate("e^0", AngleMode.DEG).getOrThrow().formattedDecimal)

        assertEquals("9", engine.evaluate("√(81)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("25", engine.evaluate("5²", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("32", engine.evaluate("2^5", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0.25", engine.evaluate("4⁻¹", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("120", engine.evaluate("5!", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("1", engine.evaluate("0!", AngleMode.DEG).getOrThrow().formattedDecimal)
    }

    @Test
    fun `parentheses, implicit multiplication, Ans, and fractions work cleanly`() {
        val frac = engine.evaluate("1÷2+1÷3", AngleMode.DEG).getOrThrow()
        assertEquals("5/6", frac.formattedFraction)

        val paren = engine.evaluate("2(3+4)×5", AngleMode.DEG).getOrThrow()
        assertEquals("70", paren.formattedDecimal)

        val withAns = engine.evaluate("Ans+10", AngleMode.DEG, ansValue = 15.0).getOrThrow()
        assertEquals("25", withAns.formattedDecimal)

        val piMult = engine.evaluate("2π", AngleMode.RAD).getOrThrow()
        assertNotNull(piMult.formattedDecimal)
        assertEquals(2 * PI, piMult.value, 1e-8)
    }

    @Test
    fun `scientific EXP notation, percentage, and inverse hyperbolic functions work accurately`() {
        assertEquals("2000", engine.evaluate("2E3", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0.0015", engine.evaluate("1.5E-3", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("6000", engine.evaluate("3×2E3", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0.5", engine.evaluate("50%", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("30", engine.evaluate("200×15%", AngleMode.DEG).getOrThrow().formattedDecimal)

        assertEquals("0", engine.evaluate("sinh⁻¹(0)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0", engine.evaluate("cosh⁻¹(1)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertEquals("0", engine.evaluate("tanh⁻¹(0)", AngleMode.DEG).getOrThrow().formattedDecimal)
        assertTrue(engine.evaluate("cosh⁻¹(0.5)", AngleMode.DEG).isFailure)
        assertTrue(engine.evaluate("tanh⁻¹(1)", AngleMode.DEG).isFailure)
    }

    @Test
    fun `domain and syntax errors return failures safely`() {
        assertTrue(engine.evaluate("5÷0", AngleMode.DEG).isFailure)
        assertTrue(engine.evaluate("√(-4)", AngleMode.DEG).isFailure)
        assertTrue(engine.evaluate("ln(0)", AngleMode.DEG).isFailure)
        assertTrue(engine.evaluate("(-3)!", AngleMode.DEG).isFailure)
    }
}
