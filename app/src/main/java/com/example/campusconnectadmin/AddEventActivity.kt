package com.example.campusconnectadmin

import android.Manifest
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.campusconnectadmin.model.FirebaseRepository
import java.io.ByteArrayOutputStream
import java.util.*

class AddEventActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var etLocation: EditText
    private lateinit var etDescription: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var imgBanner: ImageView
    private lateinit var uploadPlaceholder: View
    private lateinit var progressDialog: ProgressDialog
    private var imageUri: Uri? = null

    private var existingEventId: String? = null
    private var existingImageUrl: String? = null
    private val categories = arrayOf("Tech", "Culture", "Coding", "Festivals")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event)

        initViews()
        setupPickers()
        setupSpinner()
        checkEditMode()
    }

    private fun initViews() {
        etTitle = findViewById(R.id.etTitle)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        etLocation = findViewById(R.id.etLocation)
        etDescription = findViewById(R.id.etDescription)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        imgBanner = findViewById(R.id.imgBanner)
        uploadPlaceholder = findViewById(R.id.uploadPlaceholder)

        progressDialog = ProgressDialog(this).apply {
            setMessage("Publishing Event...")
            setCancelable(false)
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnCreateEvent).setOnClickListener { processAndSave() }
        findViewById<View>(R.id.cardUpload).setOnClickListener { checkPermissionAndPickImage() }
    }

    private fun checkEditMode() {
        existingEventId = intent.getStringExtra("EVENT_ID")
        if (!existingEventId.isNullOrEmpty()) {
            etTitle.setText(intent.getStringExtra("TITLE"))
            etDate.setText(intent.getStringExtra("DATE"))
            etTime.setText(intent.getStringExtra("TIME"))
            etLocation.setText(intent.getStringExtra("LOCATION"))
            etDescription.setText(intent.getStringExtra("DESC"))
            existingImageUrl = intent.getStringExtra("IMAGE")

            val cat = intent.getStringExtra("CATEGORY")
            val catIndex = categories.indexOfFirst { it.equals(cat, ignoreCase = true) }
            if (catIndex >= 0) spinnerCategory.setSelection(catIndex)

            if (!existingImageUrl.isNullOrEmpty()) {
                val img = existingImageUrl!!
                if (img.startsWith("http://") || img.startsWith("https://")) {
                    Glide.with(this)
                        .load(img)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(imgBanner)
                    imgBanner.visibility = View.VISIBLE
                    uploadPlaceholder.visibility = View.GONE
                } else {
                    try {
                        val imageBytes = Base64.decode(img, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        if (bitmap != null) {
                            imgBanner.setImageBitmap(bitmap)
                            imgBanner.visibility = View.VISIBLE
                            uploadPlaceholder.visibility = View.GONE
                        }
                    } catch (_: Exception) {
                        // Ignore malformed image data
                    }
                }
            }
        }
    }

    private fun setupPickers() {
        etDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                etDate.setText(String.format("%02d/%02d/%d", day, month + 1, year))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        etTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, hour, minute ->
                val amPm = if (hour < 12) "AM" else "PM"
                val displayHour = if (hour % 12 == 0) 12 else hour % 12
                etTime.setText(String.format("%02d:%02d %s", displayHour, minute, amPm))
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = adapter
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) pickImage() else Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show()
        }

    private fun checkPermissionAndPickImage() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickImage()
        } else {
            requestPermissionLauncher.launch(permission)
        }
    }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                imageUri = result.data?.data
                if (imageUri != null) {
                    imgBanner.setImageURI(imageUri)
                    imgBanner.visibility = View.VISIBLE
                    uploadPlaceholder.visibility = View.GONE
                }
            }
        }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    private fun processAndSave() {
        val title = etTitle.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val date = etDate.text.toString().trim()
        val time = etTime.text.toString().trim()
        val desc = etDescription.text.toString().trim()

        if (title.isEmpty() || location.isEmpty() || date.isEmpty() || time.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show()
            return
        }

        progressDialog.show()

        if (imageUri != null) {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, imageUri)
            val encodedImage = encodeImage(bitmap)
            saveToRealtimeDatabase(encodedImage)
        } else {
            saveToRealtimeDatabase(existingImageUrl ?: "")
        }
    }

    private fun encodeImage(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
        val bytes = outputStream.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun saveToRealtimeDatabase(imageData: String) {
        val ref = FirebaseRepository.getReference("Events")
        val eventId = existingEventId ?: ref.push().key ?: System.currentTimeMillis().toString()
        val location = etLocation.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        val updates = mutableMapOf<String, Any>(
            "id" to eventId,
            "eventId" to eventId,
            "title" to etTitle.text.toString().trim(),
            "date" to etDate.text.toString().trim(),
            "time" to etTime.text.toString().trim(),
            "location" to location,
            "venue" to location,
            "category" to category,
            "type" to category,
            "description" to etDescription.text.toString().trim(),
            "imageUrl" to imageData,
            "status" to "approved"
        )

        if (existingEventId == null) {
            updates["eventStatus"] = "UPCOMING"
            updates["capacity"] = 100
            updates["registeredCount"] = 0
            updates["isFeatured"] = false
            updates["organizerName"] = "RKU ACM Student Chapter"
            updates["organizerEmail"] = "contact@rku.ac.in"
        }

        ref.child(eventId).updateChildren(updates)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Event Published!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
