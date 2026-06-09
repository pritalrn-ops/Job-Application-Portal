package com.example.jobportal

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.jobportal.data.JobRepository
import com.example.jobportal.databinding.ActivityJobDetailsBinding

/**
 * Demonstrates:
 *  - Options Menu with Share item (Cycle-1)
 *  - Implicit Intent: ACTION_SEND for sharing (Cycle-1)
 *  - Explicit Intent: navigate to ApplyJobActivity
 *  - Activity Lifecycle
 */
class JobDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJobDetailsBinding
    private var jobId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Job Details"

        jobId = intent.getIntExtra("JOB_ID", -1)
        val job = JobRepository.getJobById(jobId)

        if (job != null) {
            binding.tvTitle.text       = job.title
            binding.tvCompany.text     = job.company
            binding.tvLocation.text    = "📍 ${job.location}"
            binding.tvSalary.text      = "💰 ${job.salary}"
            binding.tvType.text        = "🕐 ${job.type}   |   📅 ${job.postedDate}"
            binding.tvDescription.text = job.description
            binding.tvRequirements.text = job.requirements.joinToString("\n") { "• $it" }

            // Explicit Intent to ApplyJobActivity
            binding.btnApply.setOnClickListener {
                val intent = Intent(this, ApplyJobActivity::class.java).apply {
                    putExtra("JOB_ID", job.id)
                    putExtra("JOB_TITLE", job.title)
                    putExtra("JOB_COMPANY", job.company)
                }
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, android.R.anim.fade_out)
            }
        } else { finish() }
    }

    // Options Menu ─────────────────────────────────────────────────────────
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_job_details, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_share -> {
                val job = JobRepository.getJobById(jobId)
                // Implicit Intent: Share text via any app (WhatsApp, Gmail, etc.)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Job Opportunity: ${job?.title}")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "🔥 Job Opening!\n${job?.title}\n${job?.company}\n📍 ${job?.location}\n💰 ${job?.salary}\n\nApply via Job Portal App"
                    )
                }
                startActivity(Intent.createChooser(shareIntent, "Share Job via"))
                true
            }
            android.R.id.home -> { onBackPressed(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
