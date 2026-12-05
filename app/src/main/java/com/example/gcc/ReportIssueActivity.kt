
package com.example.gcc

import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import org.json.JSONObject
import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class ReportIssueActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var editTitle: EditText
    private lateinit var editDescription: EditText
    private lateinit var editLocation: EditText

    private lateinit var spinnerDepartment: Spinner
    private lateinit var spinnerCategory: Spinner

    private lateinit var imageComplaint: ImageView
    private lateinit var btnSubmit: Button

    private var selectedImageUri: Uri? = null

    // Cloudinary configuration
    private val cloudName = "emwrfjv2"
    private val uploadPreset = "gcc_complaint_photos"

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                imageComplaint.setImageURI(uri)
                imageComplaint.visibility = android.view.View.VISIBLE
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_issue)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        editTitle = findViewById(R.id.editComplaintTitle)
        editDescription = findViewById(R.id.editDescription)
        editLocation = findViewById(R.id.editLocation)

        spinnerDepartment = findViewById(R.id.spinnerDepartment)
        spinnerCategory = findViewById(R.id.spinnerCategory)

        imageComplaint = findViewById(R.id.imageComplaint)

        val btnUploadPhoto =
            findViewById<Button>(R.id.btnUploadPhoto)

        val btnGetLocation =
            findViewById<Button>(R.id.btnGetLocation)

        btnSubmit =
            findViewById(R.id.btnSubmitComplaint)

        // Departments
        val departments = listOf(
            "Select Department",
            "PWD",
            "Electricity Department",
            "Water Department",
            "Fire Department",
            "Garbage Management",
            "Road & Transport"
        )

        val departmentAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            departments
        )

        departmentAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerDepartment.adapter = departmentAdapter

        // Complaint categories
        val categories = listOf(
            "Select Category",
            "Potholes",
            "Garbage Collection",
            "Water Leakage",
            "Drainage Problems",
            "Street Light Failure",
            "Illegal Dumping",
            "Broken Roads",
            "Traffic Signal Issues",
            "Public Park Maintenance",
            "Sewage Overflow",
            "Animal Issues",
            "Public Safety Concerns",
            "Other Municipal Complaints"
        )

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerCategory.adapter = categoryAdapter

        // Select complaint photograph
        btnUploadPhoto.setOnClickListener {
            imagePicker.launch("image/*")
        }

        // Location button
        btnGetLocation.setOnClickListener {
            Toast.makeText(
                this,
                "GPS location feature will be connected next.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Submit complaint
        btnSubmit.setOnClickListener {

            val title = editTitle.text.toString().trim()
            val description = editDescription.text.toString().trim()
            val location = editLocation.text.toString().trim()

            if (title.isEmpty()) {
                editTitle.error = "Enter complaint title"
                return@setOnClickListener
            }

            if (spinnerDepartment.selectedItemPosition == 0) {
                Toast.makeText(
                    this,
                    "Please select a department",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (spinnerCategory.selectedItemPosition == 0) {
                Toast.makeText(
                    this,
                    "Please select a complaint category",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                editDescription.error = "Enter issue description"
                return@setOnClickListener
            }

            if (location.isEmpty()) {
                editLocation.error = "Enter issue location"
                return@setOnClickListener
            }

            val currentUser = auth.currentUser

            if (currentUser == null) {
                Toast.makeText(
                    this,
                    "Please login before submitting a complaint.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false
            btnSubmit.text = "SUBMITTING..."

            val imageUri = selectedImageUri

            if (imageUri != null) {

                btnSubmit.text = "UPLOADING PHOTO..."

                uploadImageToCloudinary(
                    imageUri,
                    onSuccess = { imageUrl, publicId ->

                        saveComplaint(
                            currentUser.uid,
                            title,
                            description,
                            location,
                            imageUrl,
                            publicId
                        )
                    },
                    onFailure = { error ->

                        restoreSubmitButton()

                        Toast.makeText(
                            this,
                            "Photo upload failed: $error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )

            } else {

                saveComplaint(
                    currentUser.uid,
                    title,
                    description,
                    location,
                    null,
                    null
                )
            }
        }
    }

    // Upload image to Cloudinary
    private fun uploadImageToCloudinary(
        uri: Uri,
        onSuccess: (String, String) -> Unit,
        onFailure: (String) -> Unit
    ) {

        Thread {

            var connection: HttpURLConnection? = null

            try {

                val boundary = "Boundary-${UUID.randomUUID()}"

                val uploadUrl =
                    URL("https://api.cloudinary.com/v1_1/$cloudName/image/upload")

                connection =
                    uploadUrl.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 60000

                connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )

                val output = DataOutputStream(connection.outputStream)

                fun writeField(name: String, value: String) {
                    output.writeBytes("--$boundary\r\n")
                    output.writeBytes(
                        "Content-Disposition: form-data; name=\"$name\"\r\n\r\n"
                    )
                    output.write(value.toByteArray(Charsets.UTF_8))
                    output.writeBytes("\r\n")
                }

                writeField("upload_preset", uploadPreset)

                output.writeBytes("--$boundary\r\n")
                output.writeBytes(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"complaint.jpg\"\r\n"
                )

                val mimeType =
                    contentResolver.getType(uri) ?: "image/jpeg"

                output.writeBytes("Content-Type: $mimeType\r\n\r\n")

                val input = contentResolver.openInputStream(uri)
                    ?: throw Exception("Cannot open selected image")

                input.use { imageInput ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int

                    while (imageInput.read(buffer).also {
                            bytesRead = it
                        } != -1) {
                        output.write(buffer, 0, bytesRead)
                    }
                }

                output.writeBytes("\r\n--$boundary--\r\n")
                output.flush()
                output.close()

                val responseCode = connection.responseCode

                val responseStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val response = BufferedReader(
                    InputStreamReader(responseStream)
                ).use {
                    it.readText()
                }

                if (responseCode !in 200..299) {
                    throw Exception(
                        JSONObject(response).optString(
                            "error",
                            "Cloudinary upload error"
                        )
                    )
                }

                val json = JSONObject(response)

                val imageUrl = json.getString("secure_url")
                val publicId = json.getString("public_id")

                runOnUiThread {
                    onSuccess(imageUrl, publicId)
                }

            } catch (e: Exception) {

                runOnUiThread {
                    onFailure(e.message ?: "Unknown upload error")
                }

            } finally {
                connection?.disconnect()
            }

        }.start()
    }

    // Save complaint details in Firestore
    private fun saveComplaint(
        uid: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
        publicId: String?
    ) {

        runOnUiThread {
            btnSubmit.text = "SAVING COMPLAINT..."
        }

        val complaintData = hashMapOf<String, Any>(
            "uid" to uid,
            "title" to title,
            "department" to spinnerDepartment.selectedItem.toString(),
            "category" to spinnerCategory.selectedItem.toString(),
            "description" to description,
            "location" to location,
            "status" to "Pending",
            "createdAt" to FieldValue.serverTimestamp()
        )

        if (imageUrl != null) {
            complaintData["imageUrl"] = imageUrl
        }

        if (publicId != null) {
            complaintData["imagePublicId"] = publicId
        }

        db.collection("complaints")
            .add(complaintData)
            .addOnSuccessListener { documentReference ->

                Toast.makeText(
                    this,
                    "Complaint submitted successfully! ID: ${documentReference.id}",
                    Toast.LENGTH_LONG
                ).show()

                clearForm()
                restoreSubmitButton()
            }
            .addOnFailureListener { exception ->

                restoreSubmitButton()

                Toast.makeText(
                    this,
                    "Submission failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun clearForm() {

        editTitle.text.clear()
        editDescription.text.clear()
        editLocation.text.clear()

        spinnerDepartment.setSelection(0)
        spinnerCategory.setSelection(0)

        imageComplaint.setImageDrawable(null)
        imageComplaint.visibility = android.view.View.GONE

        selectedImageUri = null
    }

    private fun restoreSubmitButton() {
        btnSubmit.isEnabled = true
        btnSubmit.text = "SUBMIT COMPLAINT"
    }
}
