package app.ember.core.qr

import app.ember.core.money.MoneyFormatter
import app.ember.domain.model.IouDirection
import org.json.JSONObject
import java.util.UUID

sealed class QrPayload {
    data class NewIouRequest(
        val ref: String,
        val senderDirection: IouDirection,
        val amountPaise: Long,
        val reason: String,
        val createdEpochDay: Long,
        val dueEpochDay: Long?,
        val senderName: String,
        val note: String
    ) : QrPayload() {
        val receiverDirection: IouDirection
            get() = if (senderDirection == IouDirection.THEY_OWE_ME) {
                IouDirection.I_OWE_THEM
            } else {
                IouDirection.THEY_OWE_ME
            }
    }

    data class PaymentRequest(
        val ref: String,
        val amountPaise: Long,
        val nonce: String,
        val senderName: String,
        val note: String
    ) : QrPayload()
}

object IouQrCodec {
    private const val APP_ID = "ember"
    private const val VERSION = 1
    private const val TYPE_IOU = "iou"
    private const val TYPE_PAY = "pay"

    fun newRef(): String = "nv-${UUID.randomUUID().toString().replace("-", "").take(12)}"
    fun newNonce(): String = "p-${UUID.randomUUID().toString().replace("-", "").take(12)}"

    fun encodeNewIou(payload: QrPayload.NewIouRequest): String =
        JSONObject().apply {
            put("app", APP_ID)
            put("v", VERSION)
            put("t", TYPE_IOU)
            put("ref", payload.ref)
            put("dir", payload.senderDirection.id)
            put("amt", payload.amountPaise)
            put("rsn", payload.reason)
            put("day", payload.createdEpochDay)
            if (payload.dueEpochDay != null) put("due", payload.dueEpochDay)
            else put("due", JSONObject.NULL)
            put("by", payload.senderName)
            put("note", payload.note)
        }.toString()

    fun encodePayment(payload: QrPayload.PaymentRequest): String =
        JSONObject().apply {
            put("app", APP_ID)
            put("v", VERSION)
            put("t", TYPE_PAY)
            put("ref", payload.ref)
            put("amt", payload.amountPaise)
            put("nonce", payload.nonce)
            put("by", payload.senderName)
            put("note", payload.note)
        }.toString()

    fun decode(raw: String): Result<QrPayload> = runCatching {
        require(raw.length <= 2048) { "QR payload too large" }
        val obj = JSONObject(raw.trim())
        require(obj.optString("app") == APP_ID) { "Not an Ember QR code" }
        val version = obj.optInt("v", -1)
        require(version == VERSION) { "Unsupported Ember QR version" }
        val ref = obj.getString("ref").trim().take(48)
        require(ref.isNotEmpty()) { "Missing IOU reference" }
        val amt = obj.getLong("amt")
        require(amt in 1L..MoneyFormatter.MAX_MINOR_UNITS) { "Invalid amount in QR" }

        when (obj.getString("t")) {
            TYPE_IOU -> {
                val day = obj.getLong("day")
                val due = if (obj.isNull("due")) null else obj.getLong("due")
                if (due != null) require(due >= day) { "Invalid due date in QR" }
                QrPayload.NewIouRequest(
                    ref = ref,
                    senderDirection = IouDirection.fromId(obj.getString("dir")),
                    amountPaise = amt,
                    reason = obj.getString("rsn").trim().take(100).ifEmpty { "Shared IOU" },
                    createdEpochDay = day,
                    dueEpochDay = due,
                    senderName = obj.optString("by", "").trim().take(60).ifEmpty { "Ember user" },
                    note = obj.optString("note", "").trim().take(150)
                )
            }
            TYPE_PAY -> {
                val nonce = obj.getString("nonce").trim().take(48)
                require(nonce.isNotEmpty()) { "Missing payment nonce" }
                QrPayload.PaymentRequest(
                    ref = ref,
                    amountPaise = amt,
                    nonce = nonce,
                    senderName = obj.optString("by", "").trim().take(60).ifEmpty { "Ember user" },
                    note = obj.optString("note", "").trim().take(120)
                )
            }
            else -> error("Unknown Ember QR type")
        }
    }
}
