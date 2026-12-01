package xin.dponnood.remoteservice.core.update

import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ApkVerifierPolicyTest {
    @Test
    @Suppress("DEPRECATION")
    fun signingInfoIsRequestedOnEverySdkWhereItIsRead() {
        assertEquals(PackageManager.GET_SIGNATURES, ApkVerifier.signingQueryFlags(27))
        for (sdk in listOf(28, 32, 33, 36)) {
            assertEquals("API $sdk", PackageManager.GET_SIGNING_CERTIFICATES, ApkVerifier.signingQueryFlags(sdk))
        }
    }

    @Test
    fun advertisedNewVersionIsAccepted() {
        ApkVerifier.verifyVersionCode(archive = 36, installed = 34, advertised = 36)
    }

    @Test
    fun newerApkStillHasToMatchAdvertisedVersion() {
        val error = assertThrows(UpdateException.Verification::class.java) {
            ApkVerifier.verifyVersionCode(archive = 35, installed = 34, advertised = 36)
        }
        assertEquals(UpdateErrorCode.APK_VERSION_MISMATCH, error.code)
    }

    @Test
    fun matchingManifestCannotDowngradeCurrentVersion() {
        val error = assertThrows(UpdateException.Verification::class.java) {
            ApkVerifier.verifyVersionCode(archive = 34, installed = 35, advertised = 34)
        }
        assertEquals(UpdateErrorCode.APK_VERSION_NOT_NEWER, error.code)
    }
}
