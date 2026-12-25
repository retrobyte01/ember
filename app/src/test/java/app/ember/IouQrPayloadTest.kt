package app.ember

import app.ember.core.qr.QrPayload
import app.ember.domain.model.IouDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class IouQrPayloadTest {
    @Test
    fun receiverDirectionAlwaysFlipsSenderPerspective() {
        val theyOweSender = QrPayload.NewIouRequest(
            ref = "nv-123",
            senderDirection = IouDirection.THEY_OWE_ME,
            amountPaise = 1500_00L,
            reason = "Tickets",
            createdEpochDay = 200,
            dueEpochDay = 210,
            senderName = "Rahul",
            note = ""
        )
        assertEquals(IouDirection.I_OWE_THEM, theyOweSender.receiverDirection)

        val senderOwesThem = theyOweSender.copy(senderDirection = IouDirection.I_OWE_THEM)
        assertEquals(IouDirection.THEY_OWE_ME, senderOwesThem.receiverDirection)
    }
}
