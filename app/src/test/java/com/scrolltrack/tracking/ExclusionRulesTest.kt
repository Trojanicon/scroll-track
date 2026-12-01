package com.scrolltrack.tracking

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExclusionRulesTest {
    private val rules = ExclusionRules(setOf("launcher", "systemui"))

    @Test
    fun listedPackagesAreExcluded() {
        assertTrue(rules.isExcluded("launcher"))
        assertTrue(rules.isExcluded("systemui"))
    }

    @Test
    fun otherPackagesAreTracked() {
        assertFalse(rules.isExcluded("com.instagram.android"))
    }
}
