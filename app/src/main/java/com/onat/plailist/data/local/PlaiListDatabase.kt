package com.onat.plailist.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.onat.plailist.model.GenerativePlaylistModel
import com.onat.plailist.model.PlaylistItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Local SQLite database (`plailist_v2.db`) storing `playlists` and `playlist_items`
 * with reactive `Flow` observation (Android counterpart to `CoreDataStack.swift`).
 */
class PlaiListDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "plailist_v2.db", null, 1),
    PlaylistDao {

    private val playlistsState = MutableStateFlow<List<PlaylistWithItems>>(emptyList())

    init {
        playlistsState.value = readAllSync()
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS playlists (
                playlistId TEXT PRIMARY KEY NOT NULL,
                title TEXT NOT NULL,
                prompt TEXT NOT NULL,
                insertDate INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS playlist_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ownerId TEXT NOT NULL,
                artist TEXT NOT NULL,
                song TEXT NOT NULL,
                album TEXT,
                badge TEXT,
                artworkUrl TEXT,
                trackOrder INTEGER NOT NULL,
                FOREIGN KEY(ownerId) REFERENCES playlists(playlistId) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_playlist_items_ownerId ON playlist_items(ownerId)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS playlist_items")
        db.execSQL("DROP TABLE IF EXISTS playlists")
        onCreate(db)
    }

    fun playlistDao(): PlaylistDao = this

    override fun observePlaylists(): Flow<List<PlaylistWithItems>> = playlistsState.asStateFlow()

    override suspend fun fetchPlaylists(): List<PlaylistWithItems> = withContext(Dispatchers.IO) {
        readAllSync()
    }

    override suspend fun savePlaylistWithItems(
        playlist: PlaylistEntity,
        items: List<PlaylistItemEntity>
    ) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("playlist_items", "ownerId = ?", arrayOf(playlist.playlistId))
            val playlistValues = ContentValues().apply {
                put("playlistId", playlist.playlistId)
                put("title", playlist.title)
                put("prompt", playlist.prompt)
                put("insertDate", playlist.insertDate)
            }
            db.insertWithOnConflict(
                "playlists",
                null,
                playlistValues,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            items.forEach { item ->
                val itemValues = ContentValues().apply {
                    put("ownerId", item.ownerId)
                    put("artist", item.artist)
                    put("song", item.song)
                    put("album", item.album)
                    put("badge", item.badge)
                    put("artworkUrl", item.artworkUrl)
                    put("trackOrder", item.trackOrder)
                }
                db.insert("playlist_items", null, itemValues)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        playlistsState.value = readAllSync()
    }

    override suspend fun deleteById(playlistId: String) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.delete("playlists", "playlistId = ?", arrayOf(playlistId))
        playlistsState.value = readAllSync()
    }

    private fun readAllSync(): List<PlaylistWithItems> {
        val db = readableDatabase
        val playlists = mutableListOf<PlaylistEntity>()
        db.query(
            "playlists",
            arrayOf("playlistId", "title", "prompt", "insertDate"),
            null,
            null,
            null,
            null,
            "insertDate DESC",
            "40"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                playlists.add(
                    PlaylistEntity(
                        playlistId = cursor.getString(0),
                        title = cursor.getString(1),
                        prompt = cursor.getString(2),
                        insertDate = cursor.getLong(3)
                    )
                )
            }
        }

        return playlists.map { playlist ->
            val items = mutableListOf<PlaylistItemEntity>()
            db.query(
                "playlist_items",
                arrayOf("id", "ownerId", "artist", "song", "album", "badge", "artworkUrl", "trackOrder"),
                "ownerId = ?",
                arrayOf(playlist.playlistId),
                null,
                null,
                "trackOrder ASC"
            ).use { c ->
                while (c.moveToNext()) {
                    items.add(
                        PlaylistItemEntity(
                            id = c.getLong(0),
                            ownerId = c.getString(1),
                            artist = c.getString(2),
                            song = c.getString(3),
                            album = if (c.isNull(4)) null else c.getString(4),
                            badge = if (c.isNull(5)) null else c.getString(5),
                            artworkUrl = if (c.isNull(6)) null else c.getString(6),
                            trackOrder = c.getInt(7)
                        )
                    )
                }
            }
            PlaylistWithItems(playlist = playlist, items = items)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: PlaiListDatabase? = null

        fun getInstance(context: Context): PlaiListDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PlaiListDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

fun PlaylistWithItems.toGenerativeModel(): GenerativePlaylistModel {
    val sortedItems = items.sortedBy { it.trackOrder }.map { entity ->
        PlaylistItem(
            artist = entity.artist,
            song = entity.song,
            album = entity.album,
            badge = entity.badge ?: "Saved",
            artworkUrl = entity.artworkUrl
        )
    }
    return GenerativePlaylistModel(
        id = playlist.playlistId,
        title = playlist.title,
        playlist = sortedItems,
        prompt = playlist.prompt
    )
}
