package dev.dsh.webnative.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UploadProgressTest {
    @Test
    fun reportsTheFirstAndFinalChunk() {
        assertTrue(shouldReportUploadProgress(786, -1, 786, 786))
        assertFalse(shouldReportUploadProgress(131_072, 65_536, 10_000_000, 65_536))
        assertTrue(shouldReportUploadProgress(10_000_000, 9_200_000, 10_000_000, 65_536))
    }

    @Test
    fun reportsAboutOncePerMebibyteWhenTotalIsUnknown() {
        assertFalse(shouldReportUploadProgress(2_048_000, 1_114_112, -1, 65_536))
        assertTrue(shouldReportUploadProgress(2_162_688, 1_114_112, -1, 65_536))
        assertTrue(shouldReportUploadProgress(3_145_728, 2_097_152, -1, 65_536))
    }
}
