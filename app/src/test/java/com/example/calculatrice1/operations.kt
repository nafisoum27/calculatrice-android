package com.example.calculatrice1

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class operations {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
    @Test
    fun division_normale() {
        assertEquals(3.0, diviser(6.0, 2.0)!!, 0.001)
    }

    @Test
    fun division_par_zero() {
        assertNull(diviser(5.0, 0.0))
    }
}