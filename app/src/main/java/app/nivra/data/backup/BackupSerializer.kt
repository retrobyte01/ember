package app.nivra.data.backup

import app.nivra.data.local.entity.IouEntity
import app.nivra.data.local.entity.IouPaymentEntity
import app.nivra.data.local.entity.PersonEntity
import app.nivra.data.local.entity.TransactionEntity
import app.nivra.domain.model.AppCurrency
import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val version: Int = CURRENT_VERSION,
    val exportedAtMillis: Long,
    val openingBalancePaise: Long,
    val currency: AppCurrency,
    val transactions: List<TransactionEntity>,
    val people: List<PersonEntity>,
    val ious: List<IouEntity>,
    val iouPayments: List<IouPaymentEntity>
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

object BackupSerializer {

    fun encode(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("app", "nivra")
        root.put("version", payload.version)
        root.put("exportedAtMillis", payload.exportedAtMillis)
        root.put("openingBalancePaise", payload.openingBalancePaise)
        root.put("currencyCode", payload.currency.code)

        val txArray = JSONArray()
        for (tx in payload.transactions) {
            txArray.put(
                JSONObject().apply {
                    put("id", tx.id)
                    put("type", tx.type)
                    put("amountPaise", tx.amountPaise)
                    put("categoryId", tx.categoryId)
                    put("timestampMillis", tx.timestampMillis)
                    put("note", tx.note)
                    put("createdAtMillis", tx.createdAtMillis)
                }
            )
        }
        root.put("transactions", txArray)

        val peopleArray = JSONArray()
        for (p in payload.people) {
            peopleArray.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("createdAtMillis", p.createdAtMillis)
                }
            )
        }
        root.put("people", peopleArray)

        val iousArray = JSONArray()
        for (iou in payload.ious) {
            iousArray.put(
                JSONObject().apply {
                    put("id", iou.id)
                    put("personId", iou.personId)
                    put("direction", iou.direction)
                    put("originalAmountPaise", iou.originalAmountPaise)
                    put("reason", iou.reason)
                    put("createdEpochDay", iou.createdEpochDay)
                    if (iou.dueEpochDay != null) put("dueEpochDay", iou.dueEpochDay)
                    else put("dueEpochDay", JSONObject.NULL)
                    put("note", iou.note)
                    put("createdAtMillis", iou.createdAtMillis)
                    if (iou.externalRef != null) put("externalRef", iou.externalRef)
                }
            )
        }
        root.put("ious", iousArray)

        val paymentsArray = JSONArray()
        for (pay in payload.iouPayments) {
            paymentsArray.put(
                JSONObject().apply {
                    put("id", pay.id)
                    put("iouId", pay.iouId)
                    put("amountPaise", pay.amountPaise)
                    put("paidAtMillis", pay.paidAtMillis)
                    put("note", pay.note)
                    if (pay.nonce != null) put("nonce", pay.nonce)
                }
            )
        }
        root.put("iouPayments", paymentsArray)

        return root.toString(2)
    }

    fun decode(json: String): Result<BackupPayload> = runCatching {
        val root = JSONObject(json)
        val app = root.optString("app")
        require(app == "nivra") { "Not a valid Nivra backup file" }

        val version = root.optInt("version", -1)
        require(version in 1..BackupPayload.CURRENT_VERSION) {
            "Unsupported backup version: $version"
        }

        val exportedAtMillis = root.optLong("exportedAtMillis", 0L)
        val openingBalancePaise = root.getLong("openingBalancePaise")
        require(openingBalancePaise >= 0L) { "Invalid opening balance in backup" }

        val currency = AppCurrency.fromCode(root.optString("currencyCode", "INR"))

        val transactions = ArrayList<TransactionEntity>()
        val txArray = root.getJSONArray("transactions")
        for (i in 0 until txArray.length()) {
            val obj = txArray.getJSONObject(i)
            val amount = obj.getLong("amountPaise")
            require(amount > 0L) { "Invalid transaction amount in backup" }
            transactions.add(
                TransactionEntity(
                    id = obj.getLong("id"),
                    type = TransactionType.fromId(obj.getString("type")).id,
                    amountPaise = amount,
                    categoryId = CategoryId.fromId(obj.getString("categoryId")).id,
                    timestampMillis = obj.getLong("timestampMillis"),
                    note = obj.optString("note", ""),
                    createdAtMillis = obj.optLong("createdAtMillis", obj.getLong("timestampMillis"))
                )
            )
        }

        val people = ArrayList<PersonEntity>()
        val peopleArray = root.getJSONArray("people")
        for (i in 0 until peopleArray.length()) {
            val obj = peopleArray.getJSONObject(i)
            val name = obj.getString("name").trim()
            require(name.isNotEmpty()) { "Invalid person name in backup" }
            people.add(
                PersonEntity(
                    id = obj.getLong("id"),
                    name = name,
                    nameNormalized = PersonEntity.normalize(name),
                    createdAtMillis = obj.optLong("createdAtMillis", 0L)
                )
            )
        }
        val personIds = people.map { it.id }.toSet()

        val ious = ArrayList<IouEntity>()
        val iousArray = root.getJSONArray("ious")
        for (i in 0 until iousArray.length()) {
            val obj = iousArray.getJSONObject(i)
            val personId = obj.getLong("personId")
            require(personId in personIds) { "IOU references missing person" }
            val orig = obj.getLong("originalAmountPaise")
            require(orig > 0L) { "Invalid IOU amount in backup" }
            val due = if (obj.isNull("dueEpochDay")) null else obj.getLong("dueEpochDay")
            ious.add(
                IouEntity(
                    id = obj.getLong("id"),
                    personId = personId,
                    direction = IouDirection.fromId(obj.getString("direction")).id,
                    originalAmountPaise = orig,
                    reason = obj.getString("reason"),
                    createdEpochDay = obj.getLong("createdEpochDay"),
                    dueEpochDay = due,
                    note = obj.optString("note", ""),
                    createdAtMillis = obj.optLong("createdAtMillis", 0L),
                    externalRef = if (obj.has("externalRef") && !obj.isNull("externalRef")) obj.optString("externalRef").ifBlank { null } else null
                )
            )
        }
        val iouIds = ious.map { it.id }.toSet()

        val payments = ArrayList<IouPaymentEntity>()
        val paymentsArray = root.getJSONArray("iouPayments")
        for (i in 0 until paymentsArray.length()) {
            val obj = paymentsArray.getJSONObject(i)
            val iouId = obj.getLong("iouId")
            require(iouId in iouIds) { "Payment references missing IOU" }
            val amount = obj.getLong("amountPaise")
            require(amount > 0L) { "Invalid payment amount in backup" }
            payments.add(
                IouPaymentEntity(
                    id = obj.getLong("id"),
                    iouId = iouId,
                    amountPaise = amount,
                    paidAtMillis = obj.getLong("paidAtMillis"),
                    note = obj.optString("note", ""),
                    nonce = if (obj.has("nonce") && !obj.isNull("nonce")) obj.optString("nonce").ifBlank { null } else null
                )
            )
        }

        BackupPayload(
            version = version,
            exportedAtMillis = exportedAtMillis,
            openingBalancePaise = openingBalancePaise,
            currency = currency,
            transactions = transactions,
            people = people,
            ious = ious,
            iouPayments = payments
        )
    }
}
