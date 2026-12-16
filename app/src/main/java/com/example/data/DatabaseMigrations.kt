package com.example.data

import androidx.room.migration.Migration

/**
 * فهرست Migrationهای دیتابیس پروژه‌ها.
 *
 * هر بار ساختار جدول‌ها یا `version` در [AppCircuitDatabase] تغییر کند، یک Migration اینجا اضافه کنید
 * تا پروژه‌های ذخیره‌شده‌ی کاربران قدیمی پاک نشوند و برنامه کرش نکند. مثال (بالابردن نسخه از ۱ به ۲):
 *
 * ```
 * private val MIGRATION_1_2 = object : Migration(1, 2) {
 *     override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
 *         db.execSQL("ALTER TABLE circuit_projects ADD COLUMN folder TEXT NOT NULL DEFAULT ''")
 *     }
 * }
 * val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
 * ```
 *
 * فایل schema هر نسخه با بیلد در `app/schemas/` ساخته می‌شود؛ آن را در گیت نگه دارید و
 * Migration را با آن مقایسه کنید.
 */
object DatabaseMigrations {
    val ALL: Array<Migration> = arrayOf()
}
