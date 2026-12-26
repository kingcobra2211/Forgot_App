package com.example

import com.example.data.repository.VersionComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun compare_semanticVersions() {
        assertTrue(VersionComparator.compare("1.1", "1.2") < 0)
        assertTrue(VersionComparator.compare("v1.2", "1.3-debug") < 0)
        assertEquals(0, VersionComparator.compare("v1.2", "1.2.0"))
        assertTrue(VersionComparator.compare("2.0", "1.9.9") > 0)
    }
}
