package app.lade.db

import androidx.room.Database
import androidx.room.RoomDatabase
import app.lade.categorystore.CategoryDao
import app.lade.categorystore.CategoryEntity
import app.lade.chatstore.ChatDictDao
import app.lade.chatstore.ChatDictEntity
import app.lade.chatstore.ChatMessageDao
import app.lade.chatstore.ChatMessageEntity
import app.lade.agendastore.internal.dao.EntryDao
import app.lade.agendastore.internal.entities.EntryEntity
import app.lade.agendastore.internal.dao.GoalDao
import app.lade.agendastore.internal.entities.GoalEntity
import app.lade.agendastore.internal.dao.LogDao
import app.lade.agendastore.internal.entities.LogEntity

@Database(
	entities = [
		CategoryEntity::class,
		ChatDictEntity::class,
		ChatMessageEntity::class,
		EntryEntity::class,
		GoalEntity::class,
		LogEntity::class,
	],
	version = 16,
	exportSchema = false,
)
abstract class LadeDatabase : RoomDatabase() {
	abstract fun categoryDao(): CategoryDao
	abstract fun chatDictDao(): ChatDictDao
	abstract fun chatMessageDao(): ChatMessageDao
	abstract fun entryDao(): EntryDao
	abstract fun goalDao(): GoalDao
	abstract fun logDao(): LogDao

	companion object {
		const val NAME = "lade.db"
	}
}