package org.example.app

import org.jetbrains.exposed.v1.jdbc.Database

fun main() {
    // PHASE 2: Database connection (JDBC via Exposed)
    // - url: JDBC connection string (SQLite database file name)
    // - driver: the SQLite JDBC driver class (Xerial driver)
    Database.connect(
        url = "jdbc:sqlite:wadsongs.db",
        driver = "org.sqlite.JDBC"
    )

    // At this stage we are only confirming connectivity.
    println("Connected to SQLite via Exposed.")
}

