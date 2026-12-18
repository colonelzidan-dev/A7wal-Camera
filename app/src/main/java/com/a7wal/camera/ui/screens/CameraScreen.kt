package com.a7wal.camera.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.a7wal.camera.data.local.DocumentEntity
import com.a7wal.camera.data.local.PersonEntity
import com.a7wal.camera.ui.MainViewModel
import java.io.File

@Composable
fun CameraScreen(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val people by viewModel.people.collectAsState()
    val selectedPerson by viewModel.selectedPerson.collectAsState()
    val isProcessing by viewModel.isProcessingCapture.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashEnabled by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    var pendingTempFile by remember { mutableStateOf<File?>(null) }
    var showPersonPicker by remember { mutableStateOf(false) }
    var lastSavedDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    if (!hasCameraPermission) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "مطلوب إذن الكاميرا لتصوير الوثائق وتطبيق العلامة المائية",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("منح إذن الكاميرا")
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val previewView = remember { PreviewView(context) }

        DisposableEffect(lensFacing, flashEnabled) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            val executor = ContextCompat.getMainExecutor(context)
            val listener = Runnable {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setFlashMode(
                        if (flashEnabled) ImageCapture.FLASH_MODE_ON
                        else ImageCapture.FLASH_MODE_OFF
                    )
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                runCatching {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                    imageCapture = capture
                }
            }
            cameraProviderFuture.addListener(listener, executor)
            onDispose {
                runCatching { cameraProviderFuture.get().unbindAll() }
            }
        }

        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Top controls bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AssistChip(
                onClick = { showPersonPicker = true },
                label = {
                    Text(
                        text = selectedPerson?.let { "${it.fullName} (${it.referenceCode})" }
                            ?: "اختر شخصاً للعلامة المائية",
                        maxLines = 1
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null)
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = Color.Black.copy(alpha = 0.65f),
                    labelColor = Color.White,
                    leadingIconContentColor = Color.White
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledIconButton(onClick = { flashEnabled = !flashEnabled }) {
                    Icon(
                        imageVector = if (flashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "الفلاش"
                    )
                }
                FilledIconButton(
                    onClick = {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    }
                ) {
                    Icon(Icons.Default.Cameraswitch, contentDescription = "تبديل الكاميرا")
                }
            }
        }

        // Bottom capture button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White)
            } else {
                Surface(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .clickable {
                            val capture = imageCapture ?: return@clickable
                            val tempFile = File(
                                context.cacheDir,
                                "RAW_${System.currentTimeMillis()}.jpg"
                            )
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
                            capture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        pendingTempFile = tempFile
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        tempFile.delete()
                                    }
                                }
                            )
                        },
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "التقاط",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
    }

    pendingTempFile?.let { tempFile ->
        CaptureMetadataDialog(
            selectedPerson = selectedPerson,
            onDismiss = {
                tempFile.delete()
                pendingTempFile = null
            },
            onConfirm = { title, notes, customName ->
                pendingTempFile = null
                viewModel.processAndSaveCapture(
                    rawTempFile = tempFile,
                    title = title,
                    notes = notes,
                    customPersonName = customName,
                    onSaved = { doc -> lastSavedDoc = doc }
                )
            }
        )
    }

    if (showPersonPicker) {
        PersonPickerDialog(
            people = people,
            onSelect = {
                viewModel.selectPerson(it)
                showPersonPicker = false
            },
            onClear = {
                viewModel.selectPerson(null)
                showPersonPicker = false
            },
            onDismiss = { showPersonPicker = false }
        )
    }

    lastSavedDoc?.let { doc ->
        SavedDocumentDialog(
            document = doc,
            onSharePdf = { viewModel.exportAndSharePdf(doc) },
            onShareImage = { viewModel.shareImage(doc) },
            onDismiss = { lastSavedDoc = null }
        )
    }
}

@Composable
private fun CaptureMetadataDialog(
    selectedPerson: PersonEntity?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, notes: String, customName: String) -> Unit
) {
    var title by remember { mutableStateOf("وثيقة مصورة") }
    var notes by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf(selectedPerson?.fullName ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("توثيق الصورة بالعلامة المائية") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (selectedPerson != null) {
                    Text(
                        text = "الشخص: ${selectedPerson.fullName}\nالرمز المرجعي: ${selectedPerson.referenceCode}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("اسم الشخص") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الوثيقة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات (اختياري)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title, notes, customName) }) {
                Text("حفظ وتطبيق العلامة المائية")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun PersonPickerDialog(
    people: List<PersonEntity>,
    onSelect: (PersonEntity) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر شخصاً") },
        text = {
            if (people.isEmpty()) {
                Text("لا يوجد أشخاص مسجلون بعد. يمكنك إضافتهم من تبويب الأشخاص.")
            } else {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(people, key = { it.id }) { person ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelect(person) },
                            tonalElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(person.fullName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = person.referenceCode,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClear) {
                Text("إلغاء التحديد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun SavedDocumentDialog(
    document: DocumentEntity,
    onSharePdf: () -> Unit,
    onShareImage: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تم التوثيق والحفظ بنجاح") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("العنوان: ${document.title}")
                Text("الشخص: ${document.personName}")
                Text("الرمز المرجعي: ${document.referenceCode}")
                Text(
                    text = "كود التحقق: ${document.verificationCode}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSharePdf, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة PDF")
                    }
                    OutlinedButton(onClick = onShareImage, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مشاركة صورة")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("تم")
            }
        }
    )
}
