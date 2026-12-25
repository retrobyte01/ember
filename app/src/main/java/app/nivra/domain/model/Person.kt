package app.nivra.domain.model

data class Person(
    val id: Long = 0L,
    val name: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
