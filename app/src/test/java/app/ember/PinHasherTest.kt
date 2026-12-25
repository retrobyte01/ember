package app.ember

import app.ember.core.security.PinHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    @Test
    fun hashesAndVerifiesCorrectPin() {
        val hashed = PinHasher.hashPin("4829")
        assertTrue(PinHasher.verifyPin("4829", hashed.hashBase64, hashed.saltBase64))
        assertFalse(PinHasher.verifyPin("4820", hashed.hashBase64, hashed.saltBase64))
        assertFalse(PinHasher.verifyPin("1234", hashed.hashBase64, hashed.saltBase64))
    }

    @Test
    fun usesUniqueRandomSaltPerHash() {
        val a = PinHasher.hashPin("135790")
        val b = PinHasher.hashPin("135790")
        assertNotEquals(a.saltBase64, b.saltBase64)
        assertNotEquals(a.hashBase64, b.hashBase64)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsShortPin() {
        PinHasher.hashPin("123")
    }
}
