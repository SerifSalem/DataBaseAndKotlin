package org.example.app

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


// PHASE 3: Table definition (schema mapping)
object Wadsongs : Table("wadsongs") {
    val id = integer("id").autoIncrement()
    val title = text("title")
    val artist = text("artist")
    val year = integer("year")
    val downloads = integer("downloads")
    val price = float("price")
    val quantity = integer("quantity")
    override val primaryKey = PrimaryKey(id)
}

fun main() {
    // PHASE 2: Database connection (JDBC via Exposed)
    Database.connect(
        url = "jdbc:sqlite:wadsongs.db",
        driver = "org.sqlite.JDBC"
    )

    // PHASE 4: Schema creation
    // - All Exposed database operations must execute inside a transaction.
    // - SchemaUtils.create(...) creates the table if it does not exist.
    transaction {
        SchemaUtils.create(Wadsongs)
    }

    println("Table ensured: wadsongs")
}

