package com.example.jobportal

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.jobportal.db.AppDatabase
import com.example.jobportal.db.ApplicationEntity
import com.example.jobportal.databinding.ActivityApplyJobBinding
import kotlinx.coroutines.launch

/**
 * Demonstrates (Cycle-1 Widgets):
 *  - EditText (name, email, phone)
 *  - DatePicker, TimePicker
 *  - RadioButton (experience level)
 *  - DynamicRadioButton (job mode options added in code)
 *  - CheckBox (skills)
 *  - ToggleButton (willing to relocate)
 *  - Toast on submit
 *  - AlertDialog on success
 *  - ProgressBar (indeterminate, shown during DB insert)
 * Demonstrates (Cycle-2):
 *  - Room DB: insert ApplicationEntity
 */
class ApplyJobActivity : AppCompatActivity() {

    private lateinit var binding: ActivityApplyJobBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApplyJobBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Apply for Job"

        val jobTitle   = intent.getStringExtra("JOB_TITLE")   ?: "this job"
        val jobCompany = intent.getStringExtra("JOB_COMPANY")  ?: ""
        val jobId      = intent.getIntExtra("JOB_ID", -1)

        binding.tvApplyingFor.text = "Applying for: $jobTitle at $jobCompany"

        // ── Dynamic RadioButton (Cycle-1) ──────────────────────────────────
        val jobModes = listOf("Work from Office", "Work from Home", "Hybrid")
        jobModes.forEachIndexed { index, mode ->
            val rb = RadioButton(this).apply {
                id = 1000 + index
                text = mode
            }
            binding.rgJobMode.addView(rb)
        }
        // Default select first
        (binding.rgJobMode.getChildAt(0) as? RadioButton)?.isChecked = true

        // ── Submit ──────────────────────────────────────────────────────────
        binding.btnSubmit.setOnClickListener {
            if (!validate()) return@setOnClickListener

            val fullName   = binding.etFullName.text.toString().trim()
            val email      = binding.etEmail.text.toString().trim()
            val phone      = binding.etPhone.text.toString().trim()

            // DatePicker values
            val day   = binding.datePicker.dayOfMonth
            val month = binding.datePicker.month + 1
            val year  = binding.datePicker.year
            val dateStr = "$day/$month/$year"

            // Experience RadioButton
            val expId = binding.rgExperience.checkedRadioButtonId
            val experience = when (expId) {
                R.id.rb_fresher -> "Fresher"
                R.id.rb_junior  -> "Junior"
                R.id.rb_senior  -> "Senior"
                else            -> "Senior"
            }

            // Dynamic RadioButton (job mode)
            val modeId = binding.rgJobMode.checkedRadioButtonId
            val jobMode = when {
                modeId >= 1000 -> jobModes[modeId - 1000]
                else           -> "Work from Office"
            }

            // CheckBox skills
            val skills = mutableListOf<String>()
            if (binding.cbKotlin.isChecked) skills.add("Kotlin")
            if (binding.cbJava.isChecked)   skills.add("Java")
            if (binding.cbXml.isChecked)    skills.add("XML")
            if (skills.isEmpty()) skills.add("None")

            // ToggleButton
            val willRelocate = binding.toggleRelocate.isChecked

            // Toast (Cycle-1)
            Toast.makeText(this, "Submitting application…", Toast.LENGTH_SHORT).show()

            // Room DB insert (Cycle-2)
            lifecycleScope.launch {
                val dao = AppDatabase.getInstance(this@ApplyJobActivity).applicationDao()
                dao.insert(
                    ApplicationEntity(
                        jobId             = jobId,
                        jobTitle          = jobTitle,
                        company           = jobCompany,
                        applicantName     = fullName,
                        email             = email,
                        phone             = phone,
                        experience        = experience,
                        jobMode           = jobMode,
                        skills            = skills.joinToString(", "),
                        willingToRelocate = willRelocate,
                        availableDate     = dateStr
                    )
                )
                runOnUiThread { showSuccessDialog() }
            }
        }
    }

    // ── Validation ─────────────────────────────────────────────────────────
    private fun validate(): Boolean {
        if (binding.etFullName.text.isNullOrBlank()) {
            binding.etFullName.error = "Required"
            return false
        }
        if (binding.etEmail.text.isNullOrBlank()) {
            binding.etEmail.error = "Required"
            return false
        }
        if (binding.etPhone.text.isNullOrBlank()) {
            binding.etPhone.error = "Required"
            return false
        }
        return true
    }

    // ── AlertDialog (Cycle-1) ──────────────────────────────────────────────
    private fun showSuccessDialog() {
        AlertDialog.Builder(this)
            .setTitle("🎉 Application Submitted!")
            .setMessage("Your application has been saved successfully.\nWe'll contact you soon.")
            .setPositiveButton("Go to Home") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("Stay") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
