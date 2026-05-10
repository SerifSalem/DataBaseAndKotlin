package org.example.app

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.update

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
fun printAllSongs() {
    val results = Wadsongs.selectAll()
    results.forEach { row ->
        println(
            "ID: ${row[Wadsongs.id]}, " +
                    "Title: ${row[Wadsongs.title]}, " +
                    "Artist: ${row[Wadsongs.artist]}"
        )
    }
}

// PHASE 7A: RETRIEVE operation (SELECT with WHERE)
fun printSongsByArtist(chosenArtist: String) {
    val results = Wadsongs.selectAll()
        .where { Wadsongs.artist eq chosenArtist }
    results.forEach { row ->
        println(
            "Title: ${row[Wadsongs.title]}, " +
                    "Artist: ${row[Wadsongs.artist]}"
        )
    }
}


// PHASE 8A: UPDATE operation
// This function defines HOW existing records are modified in the database.
// It corrects a misspelt artist name using a WHERE condition.
// update(...) returns the number of rows affected by the UPDATE statement.
// Important: This function MUST be CALLED from inside a transaction.
fun fixArtistSpelling(): Int {
    return Wadsongs.update({ Wadsongs.artist eq "The Beetles" }) { stmt ->
        stmt[Wadsongs.artist] = "The Beatles"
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

        // PHASE 8B: UPDATE (Modify existing records)
        // This step demonstrates how to change existing data in the database
        // and how to check how many rows were affected.
        val nUpdated = fixArtistSpelling()
        println("Updated rows: $nUpdated")
    }

}

