package com.itera.pam.p7.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Ganti dari in-memory ke berkas agar data bertahan setelah aplikasi ditutup.
        // Cek dulu sebelum buka koneksi (koneksi JDBC akan membuat file kosong).
        val dbFile = File("catatan.db")
        val isNew = !dbFile.exists()
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:catatan.db")
        if (isNew) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
