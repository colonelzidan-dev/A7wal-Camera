package com.a7wal.camera.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _personDao: Lazy<PersonDao> = lazy {
    PersonDao_Impl(this)
  }

  private val _documentDao: Lazy<DocumentDao> = lazy {
    DocumentDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "05f8d67b8670b9687787b8fab03d1edd", "0ec126d7db77fcf5b09a651c6aa37680") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `people` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fullName` TEXT NOT NULL, `nationalId` TEXT NOT NULL, `department` TEXT NOT NULL, `referenceCode` TEXT NOT NULL, `normalizedName` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_people_referenceCode` ON `people` (`referenceCode`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `documents` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `personId` INTEGER, `personName` TEXT NOT NULL, `referenceCode` TEXT NOT NULL, `verificationCode` TEXT NOT NULL, `title` TEXT NOT NULL, `notes` TEXT NOT NULL, `imagePath` TEXT NOT NULL, `sha256` TEXT NOT NULL, `normalizedSearchText` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`personId`) REFERENCES `people`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_documents_personId` ON `documents` (`personId`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_documents_verificationCode` ON `documents` (`verificationCode`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_documents_referenceCode` ON `documents` (`referenceCode`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '05f8d67b8670b9687787b8fab03d1edd')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `people`")
        connection.execSQL("DROP TABLE IF EXISTS `documents`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsPeople: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPeople.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPeople.put("fullName", TableInfo.Column("fullName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPeople.put("nationalId", TableInfo.Column("nationalId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPeople.put("department", TableInfo.Column("department", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPeople.put("referenceCode", TableInfo.Column("referenceCode", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPeople.put("normalizedName", TableInfo.Column("normalizedName", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPeople.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPeople: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPeople: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPeople.add(TableInfo.Index("index_people_referenceCode", true,
            listOf("referenceCode"), listOf("ASC")))
        val _infoPeople: TableInfo = TableInfo("people", _columnsPeople, _foreignKeysPeople,
            _indicesPeople)
        val _existingPeople: TableInfo = read(connection, "people")
        if (!_infoPeople.equals(_existingPeople)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |people(com.a7wal.camera.data.local.PersonEntity).
              | Expected:
              |""".trimMargin() + _infoPeople + """
              |
              | Found:
              |""".trimMargin() + _existingPeople)
        }
        val _columnsDocuments: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDocuments.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("personId", TableInfo.Column("personId", "INTEGER", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("personName", TableInfo.Column("personName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("referenceCode", TableInfo.Column("referenceCode", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("verificationCode", TableInfo.Column("verificationCode", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("imagePath", TableInfo.Column("imagePath", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("sha256", TableInfo.Column("sha256", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("normalizedSearchText", TableInfo.Column("normalizedSearchText",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDocuments.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDocuments: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysDocuments.add(TableInfo.ForeignKey("people", "SET NULL", "NO ACTION",
            listOf("personId"), listOf("id")))
        val _indicesDocuments: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesDocuments.add(TableInfo.Index("index_documents_personId", false, listOf("personId"),
            listOf("ASC")))
        _indicesDocuments.add(TableInfo.Index("index_documents_verificationCode", true,
            listOf("verificationCode"), listOf("ASC")))
        _indicesDocuments.add(TableInfo.Index("index_documents_referenceCode", false,
            listOf("referenceCode"), listOf("ASC")))
        val _infoDocuments: TableInfo = TableInfo("documents", _columnsDocuments,
            _foreignKeysDocuments, _indicesDocuments)
        val _existingDocuments: TableInfo = read(connection, "documents")
        if (!_infoDocuments.equals(_existingDocuments)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |documents(com.a7wal.camera.data.local.DocumentEntity).
              | Expected:
              |""".trimMargin() + _infoDocuments + """
              |
              | Found:
              |""".trimMargin() + _existingDocuments)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "people", "documents")
  }

  public override fun clearAllTables() {
    super.performClear(true, "people", "documents")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(PersonDao::class, PersonDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(DocumentDao::class, DocumentDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun personDao(): PersonDao = _personDao.value

  public override fun documentDao(): DocumentDao = _documentDao.value
}
