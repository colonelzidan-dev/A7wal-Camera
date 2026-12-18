package com.a7wal.camera.data.repository

import com.a7wal.camera.data.local.DocumentDao
import com.a7wal.camera.data.local.DocumentEntity
import com.a7wal.camera.data.local.PersonDao
import com.a7wal.camera.data.local.PersonEntity
import com.a7wal.camera.util.ArabicNormalizer
import com.a7wal.camera.util.CodeGenerator
import kotlinx.coroutines.flow.Flow
import java.io.File

class A7walRepository(
    private val personDao: PersonDao,
    private val documentDao: DocumentDao
) {
    fun observePeople(query: String): Flow<List<PersonEntity>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            personDao.observeAll()
        } else {
            personDao.search(
                normalizedQuery = ArabicNormalizer.normalize(trimmed),
                rawQuery = trimmed
            )
        }
    }

    suspend fun addPerson(
        fullName: String,
        nationalId: String,
        department: String
    ): PersonEntity {
        var code = CodeGenerator.generateReferenceCode()
        while (personDao.existsByReferenceCode(code)) {
            code = CodeGenerator.generateReferenceCode()
        }
        val entity = PersonEntity(
            fullName = fullName.trim(),
            nationalId = nationalId.trim(),
            department = department.trim(),
            referenceCode = code,
            normalizedName = ArabicNormalizer.normalize("$fullName $nationalId $department")
        )
        val id = personDao.insert(entity)
        return entity.copy(id = id)
    }

    suspend fun deletePerson(person: PersonEntity) {
        personDao.delete(person)
    }

    fun observeDocuments(query: String): Flow<List<DocumentEntity>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            documentDao.observeAll()
        } else {
            documentDao.search(
                normalizedQuery = ArabicNormalizer.normalize(trimmed),
                rawQuery = trimmed
            )
        }
    }

    suspend fun generateUniqueVerificationCode(): String {
        var code = CodeGenerator.generateVerificationCode()
        while (documentDao.existsByVerificationCode(code)) {
            code = CodeGenerator.generateVerificationCode()
        }
        return code
    }

    suspend fun saveDocument(
        person: PersonEntity?,
        customPersonName: String,
        customReferenceCode: String,
        verificationCode: String,
        title: String,
        notes: String,
        imagePath: String,
        sha256: String
    ): DocumentEntity {
        val finalName = (person?.fullName ?: customPersonName).ifBlank { "غير محدد" }
        val finalRef = (person?.referenceCode ?: customReferenceCode).ifBlank {
            CodeGenerator.generateReferenceCode()
        }
        val normalized = ArabicNormalizer.normalize(
            "$finalName $finalRef $verificationCode $title $notes"
        )
        val entity = DocumentEntity(
            personId = person?.id,
            personName = finalName,
            referenceCode = finalRef,
            verificationCode = verificationCode,
            title = title.ifBlank { "وثيقة مصورة" },
            notes = notes.trim(),
            imagePath = imagePath,
            sha256 = sha256,
            normalizedSearchText = normalized
        )
        val id = documentDao.insert(entity)
        return entity.copy(id = id)
    }

    suspend fun getDocumentById(id: Long): DocumentEntity? = documentDao.getById(id)

    suspend fun verifyByCode(code: String): DocumentEntity? {
        val normalizedCode = ArabicNormalizer.normalizeDigits(code.trim())
        if (normalizedCode.isEmpty()) return null
        return documentDao.findByVerificationOrReferenceCode(normalizedCode)
    }

    suspend fun deleteDocument(document: DocumentEntity) {
        documentDao.delete(document)
        runCatching { File(document.imagePath).delete() }
    }
}
