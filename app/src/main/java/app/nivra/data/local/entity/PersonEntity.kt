package app.nivra.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import app.nivra.domain.model.Person

@Entity(
    tableName = "people",
    indices = [Index(value = ["nameNormalized"], unique = true)]
)
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val nameNormalized: String,
    val createdAtMillis: Long
) {
    fun toDomain(): Person = Person(
        id = id,
        name = name,
        createdAtMillis = createdAtMillis
    )

    companion object {
        fun normalize(name: String): String = name.trim().lowercase()

        fun create(name: String, createdAtMillis: Long = System.currentTimeMillis()): PersonEntity {
            val clean = name.trim()
            return PersonEntity(
                name = clean,
                nameNormalized = normalize(clean),
                createdAtMillis = createdAtMillis
            )
        }
    }
}
