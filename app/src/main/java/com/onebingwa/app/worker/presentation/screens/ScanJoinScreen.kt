package com.onebingwa.app.worker.presentation.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.onebingwa.app.home.components.ChoosePreferredSim
import com.onebingwa.app.shell.theme.Ink
import com.onebingwa.app.sim.domain.PreferredSimPrompt
import com.onebingwa.app.worker.presentation.components.QrCameraPreview
import com.onebingwa.app.worker.presentation.QrImageDecoder
import com.onebingwa.app.worker.presentation.viewmodels.JoinGroupViewModel
import kotlinx.coroutines.delay

private val ViewfinderSize = 232.dp
private val BracketLength = 36.dp
private val BracketStroke = 2.dp
private val BracketCorner = 12.dp
private val TopChromeBottom = 16.dp + 36.dp

@Composable
fun ScanJoinScreen(
    onBack: () -> Unit,
    onJoined: () -> Unit,
    viewModel: JoinGroupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED,
        )
    }
    var decoding by remember { mutableStateOf(false) }
    var noQrHint by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> cameraGranted = granted }
    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        decoding = true
        QrImageDecoder.decode(context, uri) { value ->
            decoding = false
            if (value != null) viewModel.onQrScanned(value) else noQrHint = true
        }
    }

    LaunchedEffect(Unit) {
        if (!cameraGranted) permission.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(uiState.joined) {
        if (uiState.joined) onJoined()
    }

    LaunchedEffect(noQrHint) {
        if (!noQrHint) return@LaunchedEffect
        delay(2800)
        noQrHint = false
    }

    val busy = uiState.busy || decoding
    val preferredSimPrompt = uiState.preferredSimPrompt
    val scanning = preferredSimPrompt == null && uiState.error == null

    ScanJoinContent(
        busy = busy,
        status = uiState.status,
        error = uiState.error,
        cameraGranted = cameraGranted,
        noQrHint = noQrHint,
        preferredSimPrompt = preferredSimPrompt,
        showViewfinder = scanning,
        onBack = onBack,
        onRequestCamera = { permission.launch(Manifest.permission.CAMERA) },
        onScan = viewModel::onQrScanned,
        onPickImage = {
            if (!busy && scanning) pickImage.launch("image/*")
        },
        onClearError = viewModel::clearError,
        onConfirmPreferredSim = viewModel::confirmPreferredSim,
    )
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun ScanJoinContent(
    busy: Boolean,
    status: String?,
    error: String?,
    cameraGranted: Boolean,
    noQrHint: Boolean,
    preferredSimPrompt: PreferredSimPrompt?,
    showViewfinder: Boolean,
    onBack: () -> Unit,
    onRequestCamera: () -> Unit,
    onScan: (String) -> Unit,
    onPickImage: () -> Unit,
    onClearError: () -> Unit,
    onConfirmPreferredSim: (Int) -> Unit,
) {
    val inPreview = LocalInspectionMode.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink),
    ) {
        if (cameraGranted && !inPreview && preferredSimPrompt == null) {
            QrCameraPreview(
                enabled = !busy && error == null,
                onQr = { if (!busy && error == null) onScan(it) },
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (showViewfinder) {
            val captionGapHeight = ((maxHeight / 2) - (ViewfinderSize / 2) - TopChromeBottom)
                .coerceAtLeast(0.dp)
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = TopChromeBottom)
                    .height(captionGapHeight),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Scan Group QR",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
            }
            ViewfinderBrackets(
                Modifier
                    .align(Alignment.Center)
                    .size(ViewfinderSize),
            )
        }

        Box(
            Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.22f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }

        if (preferredSimPrompt != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                ChoosePreferredSim(
                    prompt = preferredSimPrompt,
                    onSelect = onConfirmPreferredSim,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                )
            }
        } else if (!cameraGranted && showViewfinder) {
            Text(
                "Allow camera",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = ViewfinderSize / 2 + 36.dp)
                    .clickable(onClick = onRequestCamera)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        if (busy && preferredSimPrompt == null) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 116.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = status ?: "Joining…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }

        val errorText = error
        if (errorText != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 116.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Scan again",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clickable(onClick = onClearError)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        } else if (noQrHint && preferredSimPrompt == null) {
            Text(
                "No QR code found",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 116.dp),
            )
        }

        if (preferredSimPrompt == null) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 40.dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(enabled = !busy && error == null, onClick = onPickImage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Image,
                    contentDescription = "Pick QR from files",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun ViewfinderBrackets(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val length = BracketLength.toPx()
        val stroke = BracketStroke.toPx()
        val radius = BracketCorner.toPx()
        val inset = stroke / 2f
        val left = inset
        val top = inset
        val right = size.width - inset
        val bottom = size.height - inset

        fun corner(hx: Float, hy: Float, hDir: Float, vDir: Float) {
            val path = Path().apply {
                moveTo(hx + hDir * length, hy)
                lineTo(hx + hDir * radius, hy)
                quadraticTo(hx, hy, hx, hy + vDir * radius)
                lineTo(hx, hy + vDir * length)
            }
            drawPath(
                path,
                Color.White,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        corner(left, top, 1f, 1f)
        corner(right, top, -1f, 1f)
        corner(left, bottom, 1f, -1f)
        corner(right, bottom, -1f, -1f)
    }
}
