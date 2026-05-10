package org.example.app

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll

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

// PHASE 5A: CREATE operation (INSERT) as a reusable function
fun insertSong(
    title: String,
    artist: String,
    year: Int,
    downloads: Int,
    price: Float,
    quantity: Int
): Int {
    return Wadsongs.insert {
        it[Wadsongs.title] = title
        it[Wadsongs.artist] = artist
        it[Wadsongs.year] = year
        it[Wadsongs.downloads] = downloads
        it[Wadsongs.price] = price
        it[Wadsongs.quantity] = quantity
    }[Wadsongs.id]
}

// PHASE 6A: RETRIEVE operation (SELECT ALL) as a reusable function
// This function defines HOW to read and display all rows from the Wadsongs table.
// Important: This function MUST be CALLED from inside a transaction.
fun printAllSongs() {
    val results = Wadsongs.selectAll()

    // Each iteration returns one ResultRow representing one row in the database.
    results.forEach { row ->
        println(
            "ID: ${row[Wadsongs.id]}, " +
                    "Title: ${row[Wadsongs.title]}, " +
                    "Artist: ${row[Wadsongs.artist]}"
        )
    }
}


fun main() {
    // PHASE 2: Database connection (JDBC via Exposed)
    Database.connect(
        url = "jdbc:sqlite:wadsongs.db",
        driver = "org.sqlite.JDBC"
    )

    // PHASE 4: Schema creation
    transaction {
        SchemaUtils.create(Wadsongs)
        // PHASE 6B: RETRIEVE (SELECT ALL)
        // This step verifies that INSERT worked by showing all rows currently in the table.
        println("All songs:")
        printAllSongs()
    }

}

