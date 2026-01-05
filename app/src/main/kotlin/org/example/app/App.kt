package org.example.app

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.deleteWhere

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
fun fixArtistSpelling(): Int {
    return Wadsongs.update({ Wadsongs.artist eq "The Beetles" }) { stmt ->
        stmt[Wadsongs.artist] = "The Beatles"
    }
}

// PHASE 9A: DELETE operation
// This function defines HOW a record is removed from the database.
// The WHERE condition ensures that only a specific row is deleted.
// deleteWhere(...) returns the number of rows removed.
// Important: This function MUST be CALLED from inside a transaction.
fun deleteSongById(id: Int): Int {
    return Wadsongs.deleteWhere { Wadsongs.id eq id }
}

// PHASE 10A: RETRIEVE a single row by primary key (SELECT by ID)
// This function demonstrates how to retrieve exactly one record.
// singleOrNull() returns:
// - a ResultRow if one row is found
// - null if no matching row exists
// Important: This function MUST be CALLED from inside a transaction.
fun printSongById(id: Int) {

    val row = Wadsongs
        .selectAll()
        .where { Wadsongs.id eq id }
        .singleOrNull()

    // Verification step: handle the case where no record matches the given ID
    if (row == null) {
        println("No song found with ID $id")
    } else {
        println("Found: ${row[Wadsongs.title]} by ${row[Wadsongs.artist]}")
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

        transaction {
            // PHASE 10B: Execute SELECT by ID
            // Try an ID that may not exist to confirm the 'not found' path.
            printSongById(1)

            // Optionally, use an ID returned from Phase 5 insert to confirm the 'found' path.
            // printSongById(id1)
        }

    }

}
