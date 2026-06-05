package com.amansonkar.smartplantdoctor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.button.MaterialButton
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanActivity : AppCompatActivity() {

    private lateinit var imagePreview: ImageView
    private lateinit var btnCamera: MaterialButton
    private lateinit var btnUpload: MaterialButton
    private lateinit var btnAnalyze: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var storageManager: StorageManager

    private var currentPhotoPath: String? = null
    private var selectedImageUri: Uri? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            currentPhotoPath?.let { path ->
                val file = File(path)
                val uri = Uri.fromFile(file)
                imagePreview.setImageURI(uri)
                selectedImageUri = uri
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            imagePreview.setImageURI(it)
            selectedImageUri = it
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan)

        imagePreview = findViewById(R.id.imagePreview)
        btnCamera = findViewById(R.id.btnCamera)
        btnUpload = findViewById(R.id.btnUpload)
        btnAnalyze = findViewById(R.id.btnAnalyze)
        progressBar = findViewById(R.id.progressBar)
        storageManager = StorageManager(this)

        btnCamera.setOnClickListener {
            checkCameraPermissionAndOpen()
        }

        btnUpload.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnAnalyze.setOnClickListener {
            if (selectedImageUri != null) {
                analyzeImage()
            } else {
                Toast.makeText(this, "Please select or take a photo first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val photoFile: File? = try {
            createImageFile()
        } catch (ex: Exception) {
            Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show()
            null
        }

        photoFile?.also {
            val photoURI: Uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                it
            )
            cameraLauncher.launch(photoURI)
        }
    }

    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        ).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun analyzeImage() {
        progressBar.visibility = View.VISIBLE
        btnAnalyze.isEnabled = false

        // Simulating analysis delay
        imagePreview.postDelayed({
            progressBar.visibility = View.GONE
            btnAnalyze.isEnabled = true

            val disease = "Leaf Blight"
            val confidence = "94.5%"
            val date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())

            // Save to history
            storageManager.addHistoryItem(HistoryItem(disease, date, confidence))

            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("disease", disease)
            intent.putExtra("confidence", confidence)
            intent.putExtra("image_uri", selectedImageUri.toString())
            startActivity(intent)
        }, 2000)
    }
}
