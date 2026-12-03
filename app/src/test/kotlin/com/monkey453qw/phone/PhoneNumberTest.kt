package com.monkey453qw.phone

import com.monkey453qw.phone.core.PhoneNumber
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PhoneNumberTest {

    @Test
    fun `digitsOf strips formatting`() {
        assertEquals("919876543210", PhoneNumber.digitsOf("+91 98765-43210"))
        assertEquals("112", PhoneNumber.digitsOf("1-1-2"))
        assertEquals("", PhoneNumber.digitsOf("abc"))
    }

    @Test
    fun `normalize keeps the last ten digits`() {
        assertEquals("9876543210", PhoneNumber.normalize("+91 98765 43210"))
        assertEquals("9876543210", PhoneNumber.normalize("09876543210"))
        assertEquals("123", PhoneNumber.normalize("123"))
    }

    @Test
    fun `t9 maps letters and keeps digits`() {
        assertEquals("2665", PhoneNumber.t9For("amol"))
        assertEquals("772628", PhoneNumber.t9For("Pranav".lowercase()))
        assertEquals("22554", PhoneNumber.t9For("balki"))
        assertEquals("2255", PhoneNumber.t9For("call"))
        assertEquals("1223", PhoneNumber.t9For("1a2d"))
        assertEquals("", PhoneNumber.t9For("अमोल"))
    }

    @Test
    fun `formatForDisplay groups digits and Indian numbers`() {
        assertEquals("+91 98765 43210", PhoneNumber.formatForDisplay("+919876543210"))
        assertEquals("98765 43210", PhoneNumber.formatForDisplay("9876543210"))
        assertEquals("*123#", PhoneNumber.formatForDisplay("*123#"))
        assertEquals("", PhoneNumber.formatForDisplay(""))
    }

    @Test
    fun `formatDuration never goes negative`() {
        assertEquals("00:00", PhoneNumber.formatDuration(0))
        assertEquals("00:07", PhoneNumber.formatDuration(7))
        assertEquals("01:01", PhoneNumber.formatDuration(61))
        assertEquals("00:00", PhoneNumber.formatDuration(-4))
    }

    @Test
    fun `sanitizeForUri keeps dial characters only`() {
        assertEquals("+919876543210", PhoneNumber.sanitizeForUri("+91 (98765) 43210"))
        assertEquals("*123#", PhoneNumber.sanitizeForUri("*123# now"))
        assertEquals("", PhoneNumber.sanitizeForUri("hello"))
        assertEquals("1234", PhoneNumber.sanitizeForUri("12,34"))
        assertFalse(PhoneNumber.sanitizeForUri("98765").isEmpty())
    }
}
