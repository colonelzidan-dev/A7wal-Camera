package com.a7wal.camera.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class DocumentDao_Impl(
  __db: RoomDatabase,
) : DocumentDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfDocumentEntity: EntityInsertAdapter<DocumentEntity>

  private val __deleteAdapterOfDocumentEntity: EntityDeleteOrUpdateAdapter<DocumentEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfDocumentEntity = object : EntityInsertAdapter<DocumentEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `documents` (`id`,`personId`,`personName`,`referenceCode`,`verificationCode`,`title`,`notes`,`imagePath`,`sha256`,`normalizedSearchText`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DocumentEntity) {
        statement.bindLong(1, entity.id)
        val _tmpPersonId: Long? = entity.personId
        if (_tmpPersonId == null) {
          statement.bindNull(2)
        } else {
          statement.bindLong(2, _tmpPersonId)
        }
        statement.bindText(3, entity.personName)
        statement.bindText(4, entity.referenceCode)
        statement.bindText(5, entity.verificationCode)
        statement.bindText(6, entity.title)
        statement.bindText(7, entity.notes)
        statement.bindText(8, entity.imagePath)
        statement.bindText(9, entity.sha256)
        statement.bindText(10, entity.normalizedSearchText)
        statement.bindLong(11, entity.createdAt)
      }
    }
    this.__deleteAdapterOfDocumentEntity = object : EntityDeleteOrUpdateAdapter<DocumentEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `documents` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: DocumentEntity) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insert(document: DocumentEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfDocumentEntity.insertAndReturnId(_connection, document)
    _result
  }

  public override suspend fun delete(document: DocumentEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __deleteAdapterOfDocumentEntity.handle(_connection, document)
  }

  public override fun observeAll(): Flow<List<DocumentEntity>> {
    val _sql: String = "SELECT * FROM documents ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("documents")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPersonId: Int = getColumnIndexOrThrow(_stmt, "personId")
        val _columnIndexOfPersonName: Int = getColumnIndexOrThrow(_stmt, "personName")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfVerificationCode: Int = getColumnIndexOrThrow(_stmt, "verificationCode")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfSha256: Int = getColumnIndexOrThrow(_stmt, "sha256")
        val _columnIndexOfNormalizedSearchText: Int = getColumnIndexOrThrow(_stmt,
            "normalizedSearchText")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<DocumentEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DocumentEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPersonId: Long?
          if (_stmt.isNull(_columnIndexOfPersonId)) {
            _tmpPersonId = null
          } else {
            _tmpPersonId = _stmt.getLong(_columnIndexOfPersonId)
          }
          val _tmpPersonName: String
          _tmpPersonName = _stmt.getText(_columnIndexOfPersonName)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpVerificationCode: String
          _tmpVerificationCode = _stmt.getText(_columnIndexOfVerificationCode)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpSha256: String
          _tmpSha256 = _stmt.getText(_columnIndexOfSha256)
          val _tmpNormalizedSearchText: String
          _tmpNormalizedSearchText = _stmt.getText(_columnIndexOfNormalizedSearchText)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              DocumentEntity(_tmpId,_tmpPersonId,_tmpPersonName,_tmpReferenceCode,_tmpVerificationCode,_tmpTitle,_tmpNotes,_tmpImagePath,_tmpSha256,_tmpNormalizedSearchText,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun search(normalizedQuery: String, rawQuery: String):
      Flow<List<DocumentEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM documents
        |        WHERE normalizedSearchText LIKE '%' || ? || '%'
        |           OR verificationCode LIKE '%' || ? || '%'
        |           OR referenceCode LIKE '%' || ? || '%'
        |        ORDER BY createdAt DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("documents")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, normalizedQuery)
        _argIndex = 2
        _stmt.bindText(_argIndex, rawQuery)
        _argIndex = 3
        _stmt.bindText(_argIndex, rawQuery)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPersonId: Int = getColumnIndexOrThrow(_stmt, "personId")
        val _columnIndexOfPersonName: Int = getColumnIndexOrThrow(_stmt, "personName")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfVerificationCode: Int = getColumnIndexOrThrow(_stmt, "verificationCode")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfSha256: Int = getColumnIndexOrThrow(_stmt, "sha256")
        val _columnIndexOfNormalizedSearchText: Int = getColumnIndexOrThrow(_stmt,
            "normalizedSearchText")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<DocumentEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DocumentEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPersonId: Long?
          if (_stmt.isNull(_columnIndexOfPersonId)) {
            _tmpPersonId = null
          } else {
            _tmpPersonId = _stmt.getLong(_columnIndexOfPersonId)
          }
          val _tmpPersonName: String
          _tmpPersonName = _stmt.getText(_columnIndexOfPersonName)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpVerificationCode: String
          _tmpVerificationCode = _stmt.getText(_columnIndexOfVerificationCode)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpSha256: String
          _tmpSha256 = _stmt.getText(_columnIndexOfSha256)
          val _tmpNormalizedSearchText: String
          _tmpNormalizedSearchText = _stmt.getText(_columnIndexOfNormalizedSearchText)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              DocumentEntity(_tmpId,_tmpPersonId,_tmpPersonName,_tmpReferenceCode,_tmpVerificationCode,_tmpTitle,_tmpNotes,_tmpImagePath,_tmpSha256,_tmpNormalizedSearchText,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: Long): DocumentEntity? {
    val _sql: String = "SELECT * FROM documents WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPersonId: Int = getColumnIndexOrThrow(_stmt, "personId")
        val _columnIndexOfPersonName: Int = getColumnIndexOrThrow(_stmt, "personName")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfVerificationCode: Int = getColumnIndexOrThrow(_stmt, "verificationCode")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfSha256: Int = getColumnIndexOrThrow(_stmt, "sha256")
        val _columnIndexOfNormalizedSearchText: Int = getColumnIndexOrThrow(_stmt,
            "normalizedSearchText")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: DocumentEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPersonId: Long?
          if (_stmt.isNull(_columnIndexOfPersonId)) {
            _tmpPersonId = null
          } else {
            _tmpPersonId = _stmt.getLong(_columnIndexOfPersonId)
          }
          val _tmpPersonName: String
          _tmpPersonName = _stmt.getText(_columnIndexOfPersonName)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpVerificationCode: String
          _tmpVerificationCode = _stmt.getText(_columnIndexOfVerificationCode)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpSha256: String
          _tmpSha256 = _stmt.getText(_columnIndexOfSha256)
          val _tmpNormalizedSearchText: String
          _tmpNormalizedSearchText = _stmt.getText(_columnIndexOfNormalizedSearchText)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              DocumentEntity(_tmpId,_tmpPersonId,_tmpPersonName,_tmpReferenceCode,_tmpVerificationCode,_tmpTitle,_tmpNotes,_tmpImagePath,_tmpSha256,_tmpNormalizedSearchText,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun findByVerificationOrReferenceCode(code: String): DocumentEntity? {
    val _sql: String = """
        |
        |        SELECT * FROM documents
        |        WHERE UPPER(verificationCode) = UPPER(?)
        |           OR UPPER(referenceCode) = UPPER(?)
        |        ORDER BY createdAt DESC
        |        LIMIT 1
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, code)
        _argIndex = 2
        _stmt.bindText(_argIndex, code)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPersonId: Int = getColumnIndexOrThrow(_stmt, "personId")
        val _columnIndexOfPersonName: Int = getColumnIndexOrThrow(_stmt, "personName")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfVerificationCode: Int = getColumnIndexOrThrow(_stmt, "verificationCode")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfNotes: Int = getColumnIndexOrThrow(_stmt, "notes")
        val _columnIndexOfImagePath: Int = getColumnIndexOrThrow(_stmt, "imagePath")
        val _columnIndexOfSha256: Int = getColumnIndexOrThrow(_stmt, "sha256")
        val _columnIndexOfNormalizedSearchText: Int = getColumnIndexOrThrow(_stmt,
            "normalizedSearchText")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: DocumentEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPersonId: Long?
          if (_stmt.isNull(_columnIndexOfPersonId)) {
            _tmpPersonId = null
          } else {
            _tmpPersonId = _stmt.getLong(_columnIndexOfPersonId)
          }
          val _tmpPersonName: String
          _tmpPersonName = _stmt.getText(_columnIndexOfPersonName)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpVerificationCode: String
          _tmpVerificationCode = _stmt.getText(_columnIndexOfVerificationCode)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpNotes: String
          _tmpNotes = _stmt.getText(_columnIndexOfNotes)
          val _tmpImagePath: String
          _tmpImagePath = _stmt.getText(_columnIndexOfImagePath)
          val _tmpSha256: String
          _tmpSha256 = _stmt.getText(_columnIndexOfSha256)
          val _tmpNormalizedSearchText: String
          _tmpNormalizedSearchText = _stmt.getText(_columnIndexOfNormalizedSearchText)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              DocumentEntity(_tmpId,_tmpPersonId,_tmpPersonName,_tmpReferenceCode,_tmpVerificationCode,_tmpTitle,_tmpNotes,_tmpImagePath,_tmpSha256,_tmpNormalizedSearchText,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun existsByVerificationCode(code: String): Boolean {
    val _sql: String = "SELECT EXISTS(SELECT 1 FROM documents WHERE verificationCode = ?)"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, code)
        val _result: Boolean
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp != 0
        } else {
          _result = false
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
