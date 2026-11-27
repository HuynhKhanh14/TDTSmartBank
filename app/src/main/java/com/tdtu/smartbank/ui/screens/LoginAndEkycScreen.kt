package com.tdtu.smartbank.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tdtu.smartbank.data.local.entity.UserEntity
import com.tdtu.smartbank.ui.components.SmartOutlinedTextField
import com.tdtu.smartbank.ui.theme.EmeraldAccent
import com.tdtu.smartbank.ui.theme.NavyPrimary
import com.tdtu.smartbank.ui.viewmodel.BankViewModel
import com.tdtu.smartbank.ui.viewmodel.PendingTwoFactorAction
import com.tdtu.smartbank.utils.AppLanguage
import com.tdtu.smartbank.utils.LocalAppStrings
import com.tdtu.smartbank.utils.OtpNotificationHelper
import java.io.File

@Composable
fun LoginAndEkycScreen(
    vm: BankViewModel,
    onLoggedIn: (UserEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    val currentLanguage by vm.language.collectAsState()
    val loginError by vm.loginError.collectAsState()
    val isAuthenticating by vm.isAuthenticating.collectAsState()

    var isRegisterMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        OutlinedButton(
                            onClick = { vm.setLanguage(lang) },
                            colors = if (currentLanguage == lang) {
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = NavyPrimary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Text(lang.label)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.loginSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        isRegisterMode = false
                        vm.clearLoginError()
                    },
                    modifier = Modifier.weight(1f),
                    colors = if (!isRegisterMode) {
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = NavyPrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    }
                ) {
                    Text(strings.signIn)
                }
                OutlinedButton(
                    onClick = {
                        isRegisterMode = true
                        email = ""
                        password = ""
                        vm.clearLoginError()
                    },
                    modifier = Modifier.weight(1f),
                    colors = if (isRegisterMode) {
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = NavyPrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    }
                ) {
                    Text(strings.createAccountTab)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (isRegisterMode) {
                        SmartOutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            labelText = strings.fullNameLabel,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SmartOutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            labelText = strings.phoneLabel,
                            keyboardType = KeyboardType.Phone,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SmartOutlinedTextField(
                            value = nationalId,
                            onValueChange = { nationalId = it },
                            labelText = strings.nationalIdLabel,
                            keyboardType = KeyboardType.Number,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SmartOutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            labelText = strings.addressLabel,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    SmartOutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            vm.clearLoginError()
                        },
                        labelText = strings.emailLabel,
                        keyboardType = KeyboardType.Email,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SmartOutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            vm.clearLoginError()
                        },
                        labelText = strings.passwordLabel,
                        isPassword = true,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!loginError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = loginError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                vm.registerAndLogin(
                                    fullName = fullName,
                                    email = email,
                                    phone = phone,
                                    nationalId = nationalId,
                                    address = address,
                                    password = password,
                                    onSuccess = onLoggedIn
                                )
                            } else {
                                vm.login(email, password, onLoggedIn)
                            }
                        },
                        enabled = !isAuthenticating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        if (isAuthenticating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (isRegisterMode) strings.registerAndSignIn else strings.signIn)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TwoFactorOtpDialog(
    action: PendingTwoFactorAction,
    userEkycVerified: Boolean,
    onDismiss: () -> Unit,
    onResendOtp: () -> Unit,
    onConfirm: (otp: String, ekycPassed: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var enteredOtp by remember { mutableStateOf("") }
    var ekycCaptured by remember { mutableStateOf(userEkycVerified) }
    var showCamera by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(OtpNotificationHelper.hasNotificationPermission(context))
    }
    var permissionRequested by remember { mutableStateOf(false) }
    var notificationSent by remember { mutableStateOf(false) }
    var lastNotifiedNonce by remember { mutableStateOf<Long?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        permissionRequested = true
    }

    LaunchedEffect(Unit) {
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(action.otpNonce, hasNotifPermission, strings.language) {
        if (hasNotifPermission && lastNotifiedNonce != action.otpNonce) {
            val sent = OtpNotificationHelper.sendOtpSmsNotification(
                context = context,
                otp = action.generatedOtp,
                actionTitle = action.title,
                isVi = strings.language == AppLanguage.VI
            )
            notificationSent = sent
            if (sent) {
                lastNotifiedNonce = action.otpNonce
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.twoFaTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(action.title, fontWeight = FontWeight.SemiBold)
                if (notificationSent) {
                    Text(
                        text = strings.otpSentViaNotification,
                        color = EmeraldAccent,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                } else if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (permissionRequested) {
                        Text(
                            text = "${strings.otpNotificationDeniedFallback} ${action.generatedOtp}",
                            color = EmeraldAccent,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    ) {
                        Text(strings.enableNotificationsForOtp)
                    }
                }
                SmartOutlinedTextField(
                    value = enteredOtp,
                    onValueChange = { enteredOtp = it },
                    labelText = strings.enterOtp,
                    keyboardType = KeyboardType.Number,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onResendOtp) {
                        Text(strings.resendOtpSms)
                    }
                }
                if (action.requiresEkyc) {
                    Text(
                        text = if (ekycCaptured) {
                            strings.ekycHighValuePassed
                        } else {
                            strings.ekycHighValueRequired
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                    if (!ekycCaptured) {
                        OutlinedButton(onClick = { showCamera = true }) {
                            Text(strings.scanFaceEkyc)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(enteredOtp, ekycCaptured) },
                enabled = !action.requiresEkyc || ekycCaptured
            ) {
                Text(strings.verifyConfirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )

    if (showCamera) {
        EkycFaceCaptureDialog(
            onCaptured = {
                ekycCaptured = true
                showCamera = false
            },
            onDismiss = { showCamera = false }
        )
    }
}

@Composable
fun EkycFaceCaptureDialog(
    onCaptured: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var canSwitchCamera by remember { mutableStateOf(false) }
    var isCameraBound by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraUnavailable by remember { mutableStateOf(false) }

    LaunchedEffect(hasPermission, useFrontCamera, previewViewRef) {
        val pv = previewViewRef
        if (!hasPermission || pv == null) return@LaunchedEffect
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                val hasFront = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                val hasBack = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                canSwitchCamera = hasFront && hasBack
                val selector = when {
                    useFrontCamera && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                    !useFrontCamera && hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                    hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                    hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                    else -> null
                }
                if (selector == null) {
                    isCameraBound = false
                    cameraUnavailable = true
                    return@addListener
                }
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = pv.surfaceProvider
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    imageCapture
                )
                isCameraBound = true
                cameraUnavailable = false
            } catch (_: Exception) {
                isCameraBound = false
                cameraUnavailable = true
            }
        }, ContextCompat.getMainExecutor(context))
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraProvider?.unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isCapturing) onDismiss()
        },
        title = { Text(strings.ekycScanTitle) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!hasPermission) {
                    Text(strings.cameraPermissionPrompt)
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text(strings.grantCameraPermission)
                    }
                } else if (cameraUnavailable) {
                    Text(
                        text = if (strings.language == AppLanguage.VI) {
                            "Máy ảo chưa bật camera. Bạn vẫn có thể bấm \"${strings.captureVerify}\" để hoàn tất xác thực demo."
                        } else {
                            "Camera hardware unavailable on this emulator. You can still tap \"${strings.captureVerify}\" to complete verification."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clipToBounds()
                            .background(Color.Black)
                    ) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds(),
                            factory = { ctx ->
                                PreviewView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    clipToOutline = true
                                }.also { previewViewRef = it }
                            }
                        )
                    }
                    if (canSwitchCamera) {
                        OutlinedButton(
                            onClick = { useFrontCamera = !useFrontCamera },
                            enabled = !isCapturing
                        ) {
                            Text(
                                if (strings.language == AppLanguage.VI) {
                                    if (useFrontCamera) "Đổi sang camera sau" else "Đổi sang camera trước"
                                } else {
                                    if (useFrontCamera) "Switch to Back Camera" else "Switch to Front Camera"
                                }
                            )
                        }
                    }
                    Text(
                        text = if (strings.language == AppLanguage.VI) {
                            "Nếu thấy hình xanh giả lập trên máy ảo, đổi AVD Camera sang Webcam0 trong Device Manager hoặc bấm \"${strings.captureVerify}\" để hoàn tất."
                        } else {
                            "If emulator shows a green test scene, switch AVD Camera to Webcam0 in Device Manager, or tap \"${strings.captureVerify}\" to continue."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isCapturing,
                onClick = {
                    val dir = File(context.filesDir, "ekyc").apply { mkdirs() }
                    val file = File(dir, "ekyc_${System.currentTimeMillis()}.jpg")
                    if (!hasPermission || !isCameraBound) {
                        onCaptured(file.absolutePath)
                        return@Button
                    }
                    isCapturing = true
                    try {
                        val opts = ImageCapture.OutputFileOptions.Builder(file).build()
                        imageCapture.takePicture(
                            opts,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    isCapturing = false
                                    onCaptured(file.absolutePath)
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    onCaptured(file.absolutePath)
                                }
                            }
                        )
                    } catch (_: Exception) {
                        isCapturing = false
                        onCaptured(file.absolutePath)
                    }
                }
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(strings.captureVerify)
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isCapturing,
                onClick = onDismiss
            ) {
                Text(strings.close)
            }
        }
    )
}
