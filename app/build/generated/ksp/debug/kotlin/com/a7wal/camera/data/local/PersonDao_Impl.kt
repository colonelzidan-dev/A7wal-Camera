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
public class PersonDao_Impl(
  __db: RoomDatabase,
) : PersonDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPersonEntity: EntityInsertAdapter<PersonEntity>

  private val __deleteAdapterOfPersonEntity: EntityDeleteOrUpdateAdapter<PersonEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfPersonEntity = object : EntityInsertAdapter<PersonEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `people` (`id`,`fullName`,`nationalId`,`department`,`referenceCode`,`normalizedName`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PersonEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.fullName)
        statement.bindText(3, entity.nationalId)
        statement.bindText(4, entity.department)
        statement.bindText(5, entity.referenceCode)
        statement.bindText(6, entity.normalizedName)
        statement.bindLong(7, entity.createdAt)
      }
    }
    this.__deleteAdapterOfPersonEntity = object : EntityDeleteOrUpdateAdapter<PersonEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `people` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PersonEntity) {
        statement.bindLong(1, entity.id)
      }
    }
  }

  public override suspend fun insert(person: PersonEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfPersonEntity.insertAndReturnId(_connection, person)
    _result
  }

  public override suspend fun delete(person: PersonEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __deleteAdapterOfPersonEntity.handle(_connection, person)
  }

  public override fun observeAll(): Flow<List<PersonEntity>> {
    val _sql: String = "SELECT * FROM people ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("people")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfNationalId: Int = getColumnIndexOrThrow(_stmt, "nationalId")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfNormalizedName: Int = getColumnIndexOrThrow(_stmt, "normalizedName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<PersonEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpFullName: String
          _tmpFullName = _stmt.getText(_columnIndexOfFullName)
          val _tmpNationalId: String
          _tmpNationalId = _stmt.getText(_columnIndexOfNationalId)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpNormalizedName: String
          _tmpNormalizedName = _stmt.getText(_columnIndexOfNormalizedName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              PersonEntity(_tmpId,_tmpFullName,_tmpNationalId,_tmpDepartment,_tmpReferenceCode,_tmpNormalizedName,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun search(normalizedQuery: String, rawQuery: String): Flow<List<PersonEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM people
        |        WHERE normalizedName LIKE '%' || ? || '%'
        |           OR referenceCode LIKE '%' || ? || '%'
        |           OR nationalId LIKE '%' || ? || '%'
        |        ORDER BY createdAt DESC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("people")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, normalizedQuery)
        _argIndex = 2
        _stmt.bindText(_argIndex, rawQuery)
        _argIndex = 3
        _stmt.bindText(_argIndex, rawQuery)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfNationalId: Int = getColumnIndexOrThrow(_stmt, "nationalId")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfNormalizedName: Int = getColumnIndexOrThrow(_stmt, "normalizedName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<PersonEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PersonEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpFullName: String
          _tmpFullName = _stmt.getText(_columnIndexOfFullName)
          val _tmpNationalId: String
          _tmpNationalId = _stmt.getText(_columnIndexOfNationalId)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpNormalizedName: String
          _tmpNormalizedName = _stmt.getText(_columnIndexOfNormalizedName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              PersonEntity(_tmpId,_tmpFullName,_tmpNationalId,_tmpDepartment,_tmpReferenceCode,_tmpNormalizedName,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: Long): PersonEntity? {
    val _sql: String = "SELECT * FROM people WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfNationalId: Int = getColumnIndexOrThrow(_stmt, "nationalId")
        val _columnIndexOfDepartment: Int = getColumnIndexOrThrow(_stmt, "department")
        val _columnIndexOfReferenceCode: Int = getColumnIndexOrThrow(_stmt, "referenceCode")
        val _columnIndexOfNormalizedName: Int = getColumnIndexOrThrow(_stmt, "normalizedName")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: PersonEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpFullName: String
          _tmpFullName = _stmt.getText(_columnIndexOfFullName)
          val _tmpNationalId: String
          _tmpNationalId = _stmt.getText(_columnIndexOfNationalId)
          val _tmpDepartment: String
          _tmpDepartment = _stmt.getText(_columnIndexOfDepartment)
          val _tmpReferenceCode: String
          _tmpReferenceCode = _stmt.getText(_columnIndexOfReferenceCode)
          val _tmpNormalizedName: String
          _tmpNormalizedName = _stmt.getText(_columnIndexOfNormalizedName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              PersonEntity(_tmpId,_tmpFullName,_tmpNationalId,_tmpDepartment,_tmpReferenceCode,_tmpNormalizedName,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun existsByReferenceCode(code: String): Boolean {
    val _sql: String = "SELECT EXISTS(SELECT 1 FROM people WHERE referenceCode = ?)"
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
