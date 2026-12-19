package com.remindme.app.ui.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatedInternetTest {
    @Test
    fun networkWithoutInternetIsOffline() {
        assertFalse(hasValidatedInternet(hasInternet = true, isValidated = false))
    }

    @Test
    fun validatedInternetIsOnline() {
        assertTrue(hasValidatedInternet(hasInternet = true, isValidated = true))
    }

    @Test
    fun validatedCapabilityWithoutInternetIsOffline() {
        assertFalse(hasValidatedInternet(hasInternet = false, isValidated = true))
    }
}
