package com.a7wal.camera.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.a7wal.camera.A7walApplication
import com.a7wal.camera.data.local.DocumentEntity
import com.a7wal.camera.data.local.PersonEntity
import com.a7wal.camera.util.CodeGenerator
import com.a7wal.camera.util.PdfExporter
import com.a7wal.camera.util.ShareHelper
import com.a7wal.camera.util.WatermarkProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface VerifyState {
    data object Idle : VerifyState
    data object Searching : VerifyState
    data class Verified(val document: DocumentEntity, val fileExists: Boolean) : VerifyState
    data class NotFound(val query: String) : VerifyState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as A7walApplication).repository

    private val _peopleQuery = MutableStateFlow("")
    val peopleQuery: StateFlow<String> = _peopleQuery.asStateFlow()

    val people: StateFlow<List<PersonEntity>> = _peopleQuery
        .flatMapLatest { repository.observePeople(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPerson = MutableStateFlow<PersonEntity?>(null)
    val selectedPerson: StateFlow<PersonEntity?> = _selectedPerson.asStateFlow()

    private val _archiveQuery = MutableStateFlow("")
    val archiveQuery: StateFlow<String> = _archiveQuery.asStateFlow()

    val documents: StateFlow<List<DocumentEntity>> = _archiveQuery
        .flatMapLatest { repository.observeDocuments(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _verifyState = MutableStateFlow<VerifyState>(VerifyState.Idle)
    val verifyState: StateFlow<VerifyState> = _verifyState.asStateFlow()

    private val _isProcessingCapture = MutableStateFlow(false)
    val isProcessingCapture: StateFlow<Boolean> = _isProcessingCapture.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun updatePeopleQuery(query: String) {
        _peopleQuery.value = query
    }

    fun selectPerson(person: PersonEntity?) {
        _selectedPerson.value = person
    }

    fun addPerson(fullName: String, nationalId: String, department: String) {
        if (fullName.isBlank()) return
        viewModelScope.launch {
            val created = repository.addPerson(fullName, nationalId, department)
            _selectedPerson.value = created
            _statusMessage.value = "تمت إضافة ${created.fullName} بالرمز ${created.referenceCode}"
        }
    }

    fun deletePerson(person: PersonEntity) {
        viewModelScope.launch {
            if (_selectedPerson.value?.id == person.id) {
                _selectedPerson.value = null
            }
            repository.deletePerson(person)
        }
    }

    fun updateArchiveQuery(query: String) {
        _archiveQuery.value = query
    }

    fun processAndSaveCapture(
        rawTempFile: File,
        title: String,
        notes: String,
        customPersonName: String,
        onSaved: (DocumentEntity) -> Unit
    ) {
        viewModelScope.launch {
            _isProcessingCapture.value = true
            try {
                val person = _selectedPerson.value
                val personName = (person?.fullName ?: customPersonName).ifBlank { "غير محدد" }
                val refCode = person?.referenceCode ?: CodeGenerator.generateReferenceCode()
                val verificationCode = repository.generateUniqueVerificationCode()

                val watermarkResult = withContext(Dispatchers.IO) {
                    WatermarkProcessor.applyRepeatingWatermark(
                        context = getApplication(),
                        sourceFile = rawTempFile,
                        personName = personName,
                        referenceCode = refCode,
                        verificationCode = verificationCode
                    )
                }
                rawTempFile.delete()

                val saved = repository.saveDocument(
                    person = person,
                    customPersonName = personName,
                    customReferenceCode = refCode,
                    verificationCode = verificationCode,
                    title = title,
                    notes = notes,
                    imagePath = watermarkResult.outputFile.absolutePath,
                    sha256 = watermarkResult.sha256
                )
                _statusMessage.value = "تم الحفظ بكود التحقق: ${saved.verificationCode}"
                onSaved(saved)
            } catch (e: Exception) {
                _statusMessage.value = "خطأ أثناء معالجة الصورة: ${e.message}"
            } finally {
                _isProcessingCapture.value = false
            }
        }
    }

    fun deleteDocument(document: DocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(document)
            _statusMessage.value = "تم حذف الوثيقة من الأرشيف"
        }
    }

    fun verifyCode(code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) {
            _verifyState.value = VerifyState.Idle
            return
        }
        viewModelScope.launch {
            _verifyState.value = VerifyState.Searching
            val doc = repository.verifyByCode(trimmed)
            _verifyState.value = if (doc != null) {
                VerifyState.Verified(doc, File(doc.imagePath).exists())
            } else {
                VerifyState.NotFound(trimmed)
            }
        }
    }

    fun exportAndSharePdf(document: DocumentEntity) {
        viewModelScope.launch {
            try {
                val pdfFile = withContext(Dispatchers.IO) {
                    PdfExporter.exportDocumentToPdf(getApplication(), document)
                }
                ShareHelper.shareFile(
                    context = getApplication(),
                    file = pdfFile,
                    mimeType = "application/pdf",
                    chooserTitle = "مشاركة ملف PDF"
                )
            } catch (e: Exception) {
                _statusMessage.value = "تعذر تصدير PDF: ${e.message}"
            }
        }
    }

    fun shareImage(document: DocumentEntity) {
        val imageFile = File(document.imagePath)
        if (!imageFile.exists()) {
            _statusMessage.value = "ملف الصورة غير موجود"
            return
        }
        ShareHelper.shareFile(
            context = getApplication(),
            file = imageFile,
            mimeType = "image/jpeg",
            chooserTitle = "مشاركة الوثيقة"
        )
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
