# Keep Room entities & DAOs
-keep class app.nivra.data.local.entity.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**
