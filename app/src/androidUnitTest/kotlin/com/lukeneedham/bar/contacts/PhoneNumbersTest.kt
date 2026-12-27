package com.lukeneedham.bar.contacts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PhoneNumbersTest {

    @Test
    fun theNormalizedNumberIsUsedWhenThePhoneHasIt() {
        assertEquals("+447700900123", PhoneNumbers.international("+447700900123", "07700 900123"))
    }

    @Test
    fun aRawNumberWithACountryCodeIsCleaned() {
        assertEquals("+447700900123", PhoneNumbers.international(null, "+44 (7700) 900-123"))
    }

    @Test
    fun aDoubleZeroPrefixBecomesAPlus() {
        assertEquals("+447700900123", PhoneNumbers.international(null, "0044 7700 900123"))
    }

    @Test
    fun aNationalNumberHasNoCountryAndIsNotGuessed() {
        assertNull(PhoneNumbers.international(null, "07700 900123"))
    }
}
