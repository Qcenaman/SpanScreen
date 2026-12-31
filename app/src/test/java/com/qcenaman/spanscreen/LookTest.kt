package com.qcenaman.spanscreen

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LookTest {
    @Test fun neutralLookLeavesColoursAlone() {
        assertArrayEquals(floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f), Look.OFF.matrix(), 1e-5f)
    }

    @Test fun saturationKeepsWhiteWhite() {
        for (s in listOf(0.5f, 1.4f)) {
            val m = Look(0.5f, s, 0f).matrix()
            for (row in 0..2) assertEquals(1f, m[row * 3] + m[row * 3 + 1] + m[row * 3 + 2], 1e-4f)
        }
    }

    @Test fun warmthLowersBlueAndCoolLowersRed() {
        val warm = Look(0.5f, 1f, 1f).matrix()
        assertTrue(warm[8] < warm[4] && warm[4] < warm[0])
        val cool = Look(0.5f, 1f, -1f).matrix()
        assertTrue(cool[0] < cool[4] && cool[4] < cool[8])
    }

    @Test fun savedLookComesBackAndBadDataIsIgnored() {
        val l = Look(0.7f, 1.2f, -0.25f)
        assertEquals(l, Look.decode(l.encode()))
        assertEquals(Look.START, Look.decode(null))
        assertEquals(Look.START, Look.decode("x;1"))
        assertEquals(Look.START, Look.decode("NaN;1;0"))
    }
}
