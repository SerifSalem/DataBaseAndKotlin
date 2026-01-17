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

// ---------- CRUD FUNCTIONS (must be called from inside a transaction) ----------

// CREATE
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

// READ: select all
fun printAllSongs() {
    val results = Wadsongs.selectAll()
    if (results.empty()) {
        println("No songs found.")
        return
    }

    results.forEach { row ->
        println(
            "ID: ${row[Wadsongs.id]}, " +
                    "Title: ${row[Wadsongs.title]}, " +
                    "Artist: ${row[Wadsongs.artist]}, " +
                    "Year: ${row[Wadsongs.year]}, " +
                    "Downloads: ${row[Wadsongs.downloads]}, " +
                    "Price: ${row[Wadsongs.price]}, " +
                    "Qty: ${row[Wadsongs.quantity]}"
        )
    }
}

// READ: select by artist
fun printSongsByArtist(chosenArtist: String) {
    val results = Wadsongs.selectAll()
        .where { Wadsongs.artist eq chosenArtist }

    if (results.empty()) {
        println("No songs found for artist: $chosenArtist")
        return
    }

    results.forEach { row ->
        println("ID: ${row[Wadsongs.id]} | ${row[Wadsongs.title]} by ${row[Wadsongs.artist]}")
    }
}

// READ: select by ID
fun printSongById(id: Int) {
    val row = Wadsongs
        .selectAll()
        .where { Wadsongs.id eq id }
        .singleOrNull()

    if (row == null) {
        println("No song found with ID $id")
    } else {
        println(
            "Found: ID ${row[Wadsongs.id]} | ${row[Wadsongs.title]} by ${row[Wadsongs.artist]} " +
                    "(Year ${row[Wadsongs.year]}, Downloads ${row[Wadsongs.downloads]}, " +
                    "Price ${row[Wadsongs.price]}, Qty ${row[Wadsongs.quantity]})"
        )
    }
}

// UPDATE: example "fix artist spelling"
fun fixArtistSpelling(): Int {
    return Wadsongs.update({ Wadsongs.artist eq "The Beetles" }) { stmt ->
        stmt[Wadsongs.artist] = "The Beatles"
    }
}

// DELETE: delete by ID
fun deleteSongById(id: Int): Int {
    return Wadsongs.deleteWhere { Wadsongs.id eq id }
}

// ---------- CONSOLE MENU (OPTIONS DISPLAY) ----------

fun displayMenu() {
    println()
    println("==== Wadsongs Database Menu ====")
    println("1) Create (Insert new song)")
    println("2) Read (Display all songs)")
    println("3) Read (Find songs by artist)")
    println("4) Read (Find song by ID)")
    println("5) Update (Fix artist spelling: 'The Beetles' -> 'The Beatles')")
    println("6) Delete (Delete song by ID)")
    println("0) Quit")
    print("Choose an option: ")
}

// Simple safe input helpers (avoid crashing on invalid numeric input)
fun readInt(prompt: String): Int {
    while (true) {
        print(prompt)
        val value = readln().trim()
        val parsed = value.toIntOrNull()
        if (parsed != null) return parsed
        println("Invalid number. Please enter a valid integer.")
    }
}

fun readFloat(prompt: String): Float {
    while (true) {
        print(prompt)
        val value = readln().trim()
        val parsed = value.toFloatOrNull()
        if (parsed != null) return parsed
        println("Invalid number. Please enter a valid decimal number.")
    }
}

// ---------- MAIN (LOOP + ROUTING TO CRUD) ----------

fun main() {
    // PHASE 2: Database connection (JDBC via Exposed)
    Database.connect(
        url = "jdbc:sqlite:wadsongs.db",
        driver = "org.sqlite.JDBC"
    )

    // PHASE 4: Schema creation
    transaction {
        SchemaUtils.create(Wadsongs)
    }

    var running = true
    while (running) {
        displayMenu()
        when (readln().trim()) {
            "1" -> {
                val title = run { print("Title: "); readln().trim() }
                val artist = run { print("Artist: "); readln().trim() }
                val year = readInt("Year: ")
                val downloads = readInt("Downloads: ")
                val price = readFloat("Price: ")
                val quantity = readInt("Quantity: ")

                transaction {
                    val newId = insertSong(title, artist, year, downloads, price, quantity)
                    println("Inserted song with ID: $newId")
                }
            }

            "2" -> {
                transaction { printAllSongs() }
            }

            "3" -> {
                print("Enter artist name (exact match): ")
                val chosenArtist = readln().trim()
                transaction { printSongsByArtist(chosenArtist) }
            }

            "4" -> {
                val id = readInt("Enter song ID: ")
                transaction { printSongById(id) }
            }

            "5" -> {
                transaction {
                    val updated = fixArtistSpelling()
                    println("Rows updated: $updated")
                }
            }

            "6" -> {
                val id = readInt("Enter song ID to delete: ")
                transaction {
                    val deleted = deleteSongById(id)
                    if (deleted == 0) println("No row deleted (ID not found).")
                    else println("Deleted rows: $deleted")
                }
            }

            "0" -> {
                running = false
                println("Goodbye.")
            }

            else -> {
                println("Invalid option. Please choose one of the listed options.")
            }
        }
    }
}

