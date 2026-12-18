package dev.dsh.webnative.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateLogicTest {
    @Test
    fun onlyStrictlyHigherVersionCodeIsAnUpdate() {
        assertTrue(isNewerVersion(remoteVersionCode = 5, localVersionCode = 4))
        assertFalse(isNewerVersion(remoteVersionCode = 4, localVersionCode = 4))
        assertFalse(isNewerVersion(remoteVersionCode = 3, localVersionCode = 4))
    }
}
