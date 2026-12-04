
package com.example.gcc

import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class ReportIssueActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var editTitle: EditText
    private lateinit var editDescription: EditText
    private lateinit var editLocation: EditText

    private lateinit var spinnerDepartment: Spinner
    private lateinit var spinnerCategory: Spinner

    private lateinit var imageComplaint: ImageView
    private var selectedImageUri: Uri? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                imageComplaint.setImageURI(uri)
                imageComplaint.visibility = ImageView.VISIBLE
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

        val btnSubmit =
            findViewById<Button>(R.id.btnSubmitComplaint)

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

        // Upload photograph
        btnUploadPhoto.setOnClickListener {
            imagePicker.launch("image/*")
        }

        // Location - GPS integration will be added next
        btnGetLocation.setOnClickListener {
            Toast.makeText(
                this,
                "GPS location feature will be connected next.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Submit validation
        btnSubmit.setOnClickListener {

            val title = editTitle.text.toString().trim()
            val description =
                editDescription.text.toString().trim()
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


            // Get logged-in user
            val currentUser = auth.currentUser

            if (currentUser == null) {
                Toast.makeText(
                    this,
                    "Please login before submitting a complaint.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

// Prepare complaint data
            val complaintData = hashMapOf(
                "uid" to currentUser.uid,
                "title" to title,
                "department" to spinnerDepartment.selectedItem.toString(),
                "category" to spinnerCategory.selectedItem.toString(),
                "description" to description,
                "location" to location,
                "status" to "Pending",
                "createdAt" to FieldValue.serverTimestamp()
            )

// Disable button while saving
            btnSubmit.isEnabled = false
            btnSubmit.text = "SUBMITTING..."

            db.collection("complaints")
                .add(complaintData)
                .addOnSuccessListener { documentReference ->

                    Toast.makeText(
                        this,
                        "Complaint submitted successfully! ID: ${documentReference.id}",
                        Toast.LENGTH_LONG
                    ).show()

                    // Clear form
                    editTitle.text.clear()
                    editDescription.text.clear()
                    editLocation.text.clear()
                    spinnerDepartment.setSelection(0)
                    spinnerCategory.setSelection(0)
                    imageComplaint.setImageDrawable(null)
                    imageComplaint.visibility = android.view.View.GONE
                    selectedImageUri = null

                    btnSubmit.isEnabled = true
                    btnSubmit.text = "SUBMIT COMPLAINT"
                }
                .addOnFailureListener { exception ->

                    btnSubmit.isEnabled = true
                    btnSubmit.text = "SUBMIT COMPLAINT"

                    Toast.makeText(
                        this,
                        "Submission failed: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}
