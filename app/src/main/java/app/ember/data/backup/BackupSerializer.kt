package app.ember.data.backup

import app.ember.core.date.DateUtils
import app.ember.core.money.MoneyFormatter
import app.ember.data.local.entity.CategoryBudgetEntity
import app.ember.data.local.entity.IouEntity
import app.ember.data.local.entity.IouPaymentEntity
import app.ember.data.local.entity.PersonEntity
import app.ember.data.local.entity.RecurringRuleEntity
import app.ember.data.local.entity.TransactionEntity
import app.ember.domain.model.AppCurrency
import app.ember.domain.model.CategoryId
import app.ember.domain.model.IouDirection
import app.ember.domain.model.RecurringFrequency
import app.ember.domain.model.TransactionType
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val version: Int = CURRENT_VERSION,
    val exportedAtMillis: Long,
    val openingBalancePaise: Long,
    val currency: AppCurrency,
    val monthlyBudgetPaise: Long = 0L,
    val displayName: String = "",
    val transactions: List<TransactionEntity>,
    val people: List<PersonEntity>,
    val ious: List<IouEntity>,
    val iouPayments: List<IouPaymentEntity>,
    val recurringRules: List<RecurringRuleEntity> = emptyList(),
    val categoryBudgets: List<CategoryBudgetEntity> = emptyList()
) {
    companion object {
        const val CURRENT_VERSION = 3
    }
}

object BackupSerializer {

    fun encode(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("app", "ember")
        root.put("version", payload.version)
        root.put("exportedAtMillis", payload.exportedAtMillis)
        root.put("openingBalancePaise", payload.openingBalancePaise)
        root.put("currencyCode", payload.currency.code)
        root.put("monthlyBudgetPaise", payload.monthlyBudgetPaise)
        if (payload.displayName.isNotBlank()) root.put("displayName", payload.displayName)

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

        val recurringArray = JSONArray()
        for (rule in payload.recurringRules) {
            recurringArray.put(
                JSONObject().apply {
                    put("id", rule.id)
                    put("type", rule.type)
                    put("amountPaise", rule.amountPaise)
                    put("categoryId", rule.categoryId)
                    put("note", rule.note)
                    put("frequency", rule.frequency)
                    put("nextDueEpochDay", rule.nextDueEpochDay)
                    put("active", rule.active)
                }
            )
        }
        root.put("recurringRules", recurringArray)

        val budgetsArray = JSONArray()
        for (b in payload.categoryBudgets) {
            budgetsArray.put(
                JSONObject().apply {
                    put("categoryId", b.categoryId)
                    put("limitPaise", b.limitPaise)
                }
            )
        }
        root.put("categoryBudgets", budgetsArray)

        return root.toString(2)
    }

    fun encodeTransactionsCsv(transactions: List<TransactionEntity>, currency: AppCurrency): String {
        val sb = StringBuilder()
        sb.append("Date,Type,Category,Amount,Currency,Note\n")
        for (tx in transactions) {
            val dateStr = DateUtils.formatFullDateTime(tx.timestampMillis)
            val cat = CategoryId.fromId(tx.categoryId).label
            val amt = MoneyFormatter.toEditableAmount(tx.amountPaise)
            sb.append(csvCell(dateStr)).append(',')
                .append(csvCell(tx.type)).append(',')
                .append(csvCell(cat)).append(',')
                .append(csvCell(amt)).append(',')
                .append(csvCell(currency.code)).append(',')
                .append(csvCell(tx.note)).append('\n')
        }
        return sb.toString()
    }

    /** Neutralizes spreadsheet formula injection (=, +, -, @, tab, CR) and quotes safely. */
    private fun csvCell(raw: String): String {
        val safe = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$raw"
        } else {
            raw
        }
        return "\"${safe.replace("\"", "\"\"")}\""
    }

    fun decode(json: String): Result<BackupPayload> = runCatching {
        val root = JSONObject(json)
        val app = root.optString("app")
        require(app == "ember") { "Not a valid Ember backup file" }

        val version = root.optInt("version", -1)
        require(version in 1..BackupPayload.CURRENT_VERSION) {
            "Unsupported backup version: $version"
        }

        val exportedAtMillis = root.optLong("exportedAtMillis", 0L)
        val openingBalancePaise = root.getLong("openingBalancePaise")
        require(openingBalancePaise in 0L..MoneyFormatter.MAX_MINOR_UNITS) {
            "Invalid opening balance in backup"
        }

        val currency = AppCurrency.fromCode(root.optString("currencyCode", "INR"))
        val monthlyBudget = root.optLong("monthlyBudgetPaise", 0L)
            .coerceIn(0L, MoneyFormatter.MAX_MINOR_UNITS)
        val displayName = root.optString("displayName", "").trim().take(40)

        val transactions = ArrayList<TransactionEntity>()
        val txArray = root.getJSONArray("transactions")
        for (i in 0 until txArray.length()) {
            val obj = txArray.getJSONObject(i)
            val amount = obj.getLong("amountPaise")
            require(amount in 1L..MoneyFormatter.MAX_MINOR_UNITS) {
                "Invalid transaction amount in backup"
            }
            transactions.add(
                TransactionEntity(
                    id = obj.getLong("id"),
                    type = TransactionType.fromId(obj.getString("type")).id,
                    amountPaise = amount,
                    categoryId = CategoryId.fromId(obj.getString("categoryId")).id,
                    timestampMillis = obj.getLong("timestampMillis"),
                    note = obj.optString("note", "").trim().take(150),
                    createdAtMillis = obj.optLong("createdAtMillis", obj.getLong("timestampMillis"))
                )
            )
        }

        val people = ArrayList<PersonEntity>()
        val seenNormalized = HashSet<String>()
        val peopleArray = root.getJSONArray("people")
        for (i in 0 until peopleArray.length()) {
            val obj = peopleArray.getJSONObject(i)
            val name = obj.getString("name").trim().take(60)
            require(name.isNotEmpty()) { "Invalid person name in backup" }
            val norm = PersonEntity.normalize(name)
            require(seenNormalized.add(norm)) { "Duplicate person entry in backup: $name" }
            people.add(
                PersonEntity(
                    id = obj.getLong("id"),
                    name = name,
                    nameNormalized = norm,
                    createdAtMillis = obj.optLong("createdAtMillis", 0L)
                )
            )
        }
        val personIds = people.map { it.id }.toSet()

        val ious = ArrayList<IouEntity>()
        val seenRefs = HashSet<String>()
        val iouOriginalById = HashMap<Long, Long>()
        val iousArray = root.getJSONArray("ious")
        for (i in 0 until iousArray.length()) {
            val obj = iousArray.getJSONObject(i)
            val personId = obj.getLong("personId")
            require(personId in personIds) { "IOU references missing person" }
            val orig = obj.getLong("originalAmountPaise")
            require(orig in 1L..MoneyFormatter.MAX_MINOR_UNITS) { "Invalid IOU amount in backup" }
            val createdDay = obj.getLong("createdEpochDay")
            val due = if (obj.isNull("dueEpochDay")) null else obj.getLong("dueEpochDay")
            if (due != null) require(due >= createdDay) { "IOU due date before created date" }
            val extRef = if (obj.has("externalRef") && !obj.isNull("externalRef")) {
                obj.optString("externalRef").trim().take(48).ifBlank { null }
            } else null
            if (extRef != null) require(seenRefs.add(extRef)) { "Duplicate IOU ref in backup" }

            val id = obj.getLong("id")
            iouOriginalById[id] = orig
            ious.add(
                IouEntity(
                    id = id,
                    personId = personId,
                    direction = IouDirection.fromId(obj.getString("direction")).id,
                    originalAmountPaise = orig,
                    reason = obj.getString("reason").trim().take(100).ifEmpty { "IOU" },
                    createdEpochDay = createdDay,
                    dueEpochDay = due,
                    note = obj.optString("note", "").trim().take(150),
                    createdAtMillis = obj.optLong("createdAtMillis", 0L),
                    externalRef = extRef
                )
            )
        }

        val payments = ArrayList<IouPaymentEntity>()
        val paidSumByIou = HashMap<Long, Long>()
        val seenNonces = HashSet<String>()
        val paymentsArray = root.getJSONArray("iouPayments")
        for (i in 0 until paymentsArray.length()) {
            val obj = paymentsArray.getJSONObject(i)
            val iouId = obj.getLong("iouId")
            val maxAllowed = iouOriginalById[iouId] ?: error("Payment references missing IOU")
            val amount = obj.getLong("amountPaise")
            require(amount in 1L..maxAllowed) { "Invalid payment amount in backup" }
            val newTotal = (paidSumByIou[iouId] ?: 0L) + amount
            require(newTotal <= maxAllowed) { "Backup payments exceed IOU amount" }
            paidSumByIou[iouId] = newTotal

            val nonce = if (obj.has("nonce") && !obj.isNull("nonce")) {
                obj.optString("nonce").trim().take(48).ifBlank { null }
            } else null
            if (nonce != null) require(seenNonces.add(nonce)) { "Duplicate payment nonce in backup" }

            payments.add(
                IouPaymentEntity(
                    id = obj.getLong("id"),
                    iouId = iouId,
                    amountPaise = amount,
                    paidAtMillis = obj.getLong("paidAtMillis"),
                    note = obj.optString("note", "").trim().take(120),
                    nonce = nonce
                )
            )
        }

        val recurringRules = ArrayList<RecurringRuleEntity>()
        val rulesArray = root.optJSONArray("recurringRules")
        if (rulesArray != null) {
            for (i in 0 until rulesArray.length()) {
                val obj = rulesArray.getJSONObject(i)
                val amount = obj.getLong("amountPaise")
                require(amount in 1L..MoneyFormatter.MAX_MINOR_UNITS) {
                    "Invalid recurring amount in backup"
                }
                recurringRules.add(
                    RecurringRuleEntity(
                        id = obj.getLong("id"),
                        type = TransactionType.fromId(obj.getString("type")).id,
                        amountPaise = amount,
                        categoryId = CategoryId.fromId(obj.getString("categoryId")).id,
                        note = obj.optString("note", "").trim().take(120),
                        frequency = RecurringFrequency.fromId(obj.optString("frequency", "MONTHLY")).id,
                        nextDueEpochDay = obj.getLong("nextDueEpochDay"),
                        active = obj.optBoolean("active", true)
                    )
                )
            }
        }

        val categoryBudgets = ArrayList<CategoryBudgetEntity>()
        val seenBudgetCats = HashSet<String>()
        val budgetsArray = root.optJSONArray("categoryBudgets")
        if (budgetsArray != null) {
            for (i in 0 until budgetsArray.length()) {
                val obj = budgetsArray.getJSONObject(i)
                val cat = CategoryId.fromId(obj.getString("categoryId"))
                val limit = obj.getLong("limitPaise")
                require(limit in 1L..MoneyFormatter.MAX_MINOR_UNITS) {
                    "Invalid category budget limit in backup"
                }
                if (seenBudgetCats.add(cat.id)) {
                    categoryBudgets.add(CategoryBudgetEntity(categoryId = cat.id, limitPaise = limit))
                }
            }
        }

        BackupPayload(
            version = version,
            exportedAtMillis = exportedAtMillis,
            openingBalancePaise = openingBalancePaise,
            currency = currency,
            monthlyBudgetPaise = monthlyBudget,
            displayName = displayName,
            transactions = transactions,
            people = people,
            ious = ious,
            iouPayments = payments,
            recurringRules = recurringRules,
            categoryBudgets = categoryBudgets
        )
    }
}
