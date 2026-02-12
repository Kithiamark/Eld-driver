package com.example.elddriver.camera

import android.content.Context
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File

class CameraCapture(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner
) {

    private var imageCapture: ImageCapture? = null

    fun start() {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            provider.bindToLifecycle(
                lifecycleOwner,
                androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA,
                imageCapture
            )
        }, ContextCompat.getMainExecutor(context))
    }

    fun capture(onSaved: (File) -> Unit) {
        val file = File(
            context.filesDir,
            "eld_${System.currentTimeMillis()}.jpg"
        )

        val output = ImageCapture.OutputFileOptions.Builder(file).build()

        imageCapture?.takePicture(
            output,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(
                    result: ImageCapture.OutputFileResults
                ) {
                    Log.d("CAMERA", "Photo saved: ${file.absolutePath}")
                    onSaved(file)
                }

                override fun onError(e: ImageCaptureException) {
                    Log.e("CAMERA", "Capture failed", e)
                }
            }
        )
    }
}
