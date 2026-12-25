# Keep Room entities & DAOs
-keep class app.nivra.data.local.entity.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# Keep SQLCipher JNI callbacks
-keep class net.zetetic.database.** { *; }
-keep class net.zetetic.database.sqlcipher.** { *; }

# Keep ML Kit native barcode callbacks cleanly
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
