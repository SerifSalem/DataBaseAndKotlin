package org.example.app

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.core.Table

fun main() {
    // PHASE 2: Database connection (JDBC via Exposed)
    // - url: JDBC connection string (SQLite database file name)
    // - driver: the SQLite JDBC driver class (Xerial driver)
    Database.connect(
        url = "jdbc:sqlite:wadsongs.db",
        driver = "org.sqlite.JDBC"
    )

// PHASE 3: Table definition (schema mapping)
// - Exposed represents a database table using a singleton object inheriting from Table.
// - Singleton is appropriate because we need exactly one representation of this table.
    object Wadsongs : Table("wadsongs") {

        // Column definitions (typed, mapped to SQL columns)
        val id = integer("id").autoIncrement()
        val title = text("title")
        val artist = text("artist")
        val year = integer("year")
        val downloads = integer("downloads")
        val price = float("price")
        val quantity = integer("quantity")

        // Primary key definition
        override val primaryKey = PrimaryKey(id)
    }

    // At this stage we are only confirming connectivity.
    println("Connected to SQLite via Exposed.")
}