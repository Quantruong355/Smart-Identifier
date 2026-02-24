package com.example.smartidentifier.screen

import android.Manifest
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.smartidentifier.DetectedObjectState
import com.example.smartidentifier.util.calculateScaleRect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.DetectedObject
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(modifier: Modifier = Modifier) {

    val cameraPermissionState = rememberPermissionState(
        Manifest.permission.CAMERA
    )

    if (cameraPermissionState.status.isGranted) {
        CameraPreview()
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Grant Camera Permission")
            Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                Text("OK")
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview() {

    var detectedObjects by remember { mutableStateOf(emptyList<DetectedObjectState>()) }
    var imageWidth by remember { mutableIntStateOf(1) }
    var imageHeight by remember { mutableIntStateOf(1) }

    val lifecycleOwner = LocalLifecycleOwner.current

    val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableClassification()
        .build()
    val objectDetector = ObjectDetection.getClient(options)

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    val analyzer = ImageAnalysis.Analyzer { imageProxy ->
                        imageWidth = imageProxy.width
                        imageHeight = imageProxy.height

                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )

                            // Bắt đầu nhận diện!
                            objectDetector.process(image)
                                .addOnSuccessListener { results ->
                                    detectedObjects = results.map {
                                        DetectedObjectState(
                                            boundingBox = it.boundingBox,
                                            label = it.labels.firstOrNull()?.text ?: "Unknown"
                                        )
                                    }
                                }
                                .addOnCompleteListener {
                                    // QUAN TRỌNG: Phải đóng frame này lại để Camera mới gửi frame tiếp theo được
                                    imageProxy.close()
                                }
                        }
                    }

                    imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(ctx),analyzer)

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (exc: Exception) {
                        Log.e("CameraPreview", "Lỗi rồi ông giáo ạ", exc)
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )
        ObjectDetectorOverlay(
            detectedObjects,
            imageWidth = imageWidth,
            imageHeight = imageHeight
        )
    }
}

@Composable
fun ObjectDetectorOverlay(
    detectedObjects: List<DetectedObjectState>,
    imageWidth: Int,
    imageHeight: Int,
) {
    val configuration = LocalConfiguration.current
    val screenWidth = with(LocalDensity.current) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(LocalDensity.current) { configuration.screenHeightDp.dp.toPx() }

    Canvas(modifier = Modifier.fillMaxSize()) {

        detectedObjects.forEach { obj ->
            val rect = calculateScaleRect(
                obj.boundingBox,
                imageWidth,
                imageHeight,
                screenWidth,
                screenHeight
            )

            drawRect(
                color = Color.Green,
                topLeft = Offset(rect.left, rect.top),
                size = Size(rect.width(), rect.height()),
                style = Stroke(width = 5f)
            )

            if(obj.label.isNotEmpty()){
                drawContext.canvas.nativeCanvas.drawText(
                    obj.label,
                    rect.left,
                    rect.top - 5f,
                    Paint().apply {
                        color = android.graphics.Color.GREEN
                        textSize = 40f
                    }
                )
            }

        }
    }
}