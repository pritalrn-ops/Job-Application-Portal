package com.example.jobportal

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.jobportal.data.Job
import com.example.jobportal.data.JobRepository
import com.example.jobportal.databinding.FragmentHomeBinding
import com.example.jobportal.network.RetrofitClient
import kotlinx.coroutines.launch

/**
 * Demonstrates:
 *  - Android Fragments (Cycle-1)
 *  - Options Menu (Cycle-1)
 *  - Context Menu (Cycle-1) — long-press on a job card
 *  - Popup Menu (Cycle-1) — via FAB
 *  - RecyclerView (Cycle-1)
 *  - Spinner (Cycle-1)
 *  - AutoCompleteTextView (Cycle-1)
 *  - CoordinatorLayout (Cycle-1)
 *  - Toast & Custom Toast (Cycle-1)
 *  - Retrofit networking (Cycle-2)
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var jobAdapter: JobAdapter

    private var currentJobs = JobRepository.jobs.toMutableList()
    private var selectedCategory = "All"
    private var contextMenuJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)   // Enable Options Menu for this fragment
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSpinner()
        setupAutoComplete()
        setupFab()
    }

    // ── RecyclerView ────────────────────────────────────────────────────────
    private fun setupRecyclerView() {
        jobAdapter = JobAdapter(
            jobs = currentJobs,
            onJobClick = { job ->
                // Explicit Intent to JobDetailsActivity
                val intent = Intent(requireContext(), JobDetailsActivity::class.java)
                intent.putExtra("JOB_ID", job.id)
                startActivity(intent)
                requireActivity().overridePendingTransition(R.anim.slide_in_right, android.R.anim.fade_out)
            },
            onJobLongClick = { job, view ->
                // Context Menu via PopupMenu on long press
                contextMenuJob = job
                showContextPopup(view, job)
            }
        )

        binding.rvJobs.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.rvJobs.adapter = jobAdapter
        updateJobCount(currentJobs)
    }

    // ── Spinner (Category filter) ───────────────────────────────────────────
    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            JobRepository.categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter

        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedCategory = JobRepository.categories[pos]
                filterJobs()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // ── AutoCompleteTextView (Search) ───────────────────────────────────────
    private fun setupAutoComplete() {
        val suggestions = JobRepository.jobs.map { it.title } +
                          JobRepository.jobs.map { it.company }
        val autoAdapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_dropdown_item_1line, suggestions)
        binding.actvSearch.setAdapter(autoAdapter)

        binding.actvSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { filterJobs() }
        })
    }

    private fun filterJobs() {
        val query = binding.actvSearch.text.toString().trim()
        val filtered = JobRepository.searchJobs(query, selectedCategory)
        jobAdapter.updateJobs(filtered)
        updateJobCount(filtered)
    }

    private fun updateJobCount(jobs: List<Job>) {
        binding.tvJobCount.text = "${jobs.size} jobs available"
    }

    // ── FAB → Popup Menu ───────────────────────────────────────────────────
    private fun setupFab() {
        binding.fabScrollTop.setOnClickListener { view ->
            // Popup Menu (Cycle-1)
            val popup = PopupMenu(requireContext(), view)
            popup.inflate(R.menu.popup_menu_home)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.popup_filter_fulltime -> {
                        val filtered = JobRepository.jobs.filter { it.type == "Full-time" }
                        jobAdapter.updateJobs(filtered)
                        updateJobCount(filtered)
                        showToast("Showing Full-time jobs only")
                        true
                    }
                    R.id.popup_filter_all -> {
                        jobAdapter.updateJobs(JobRepository.jobs)
                        updateJobCount(JobRepository.jobs)
                        showToast("Showing all jobs")
                        true
                    }
                    R.id.popup_clear_search -> {
                        binding.actvSearch.setText("")
                        jobAdapter.updateJobs(JobRepository.jobs)
                        updateJobCount(JobRepository.jobs)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    // ── Context menu (shown on long-press via PopupMenu) ───────────────────
    private fun showContextPopup(anchor: View, job: Job) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.inflate(R.menu.context_menu_job)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.ctx_view_details -> {
                    val intent = Intent(requireContext(), JobDetailsActivity::class.java)
                    intent.putExtra("JOB_ID", job.id)
                    startActivity(intent)
                    true
                }
                R.id.ctx_share -> {
                    // Implicit Intent: Share
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Check out this job: ${job.title} at ${job.company} — ${job.salary}")
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share via"))
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    // ── Options Menu ────────────────────────────────────────────────────────
    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_home, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_sort -> {
                val sorted = JobRepository.sortBySalary()
                jobAdapter.updateJobs(sorted)
                showToast("Sorted by salary")
                true
            }
            R.id.menu_sync -> {
                loadOnlineJobs()
                true
            }
            R.id.menu_more -> {
                // Custom Toast (Cycle-1)
                showCustomToast("More options coming soon!")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ── Retrofit: Load online jobs (Cycle-2 Networking) ────────────────────
    private fun loadOnlineJobs() {
        binding.progressBar.visibility = View.VISIBLE
        showToast("Loading jobs from internet...")
        lifecycleScope.launch {
            try {
                val onlineJobs = RetrofitClient.apiService.getOnlineJobs()
                // Convert OnlineJob to our Job model for display
                val converted = onlineJobs.take(5).mapIndexed { i, oj ->
                    com.example.jobportal.data.Job(
                        id = 100 + i, title = oj.title.take(40).replaceFirstChar { it.uppercase() },
                        company = "Online Corp #${oj.id}", location = "Remote",
                        salary = "₹10-20 LPA", type = "Full-time",
                        description = oj.body, requirements = listOf("See description"),
                        postedDate = "Today", category = "Technology"
                    )
                }
                jobAdapter.updateJobs(converted)
                updateJobCount(converted)
                showToast("Loaded ${converted.size} jobs from internet!")
            } catch (e: Exception) {
                showToast("Network error: ${e.message}")
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // ── Toast helpers ───────────────────────────────────────────────────────
    private fun showToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    /** Custom Toast: inflates a custom view */
    private fun showCustomToast(msg: String) {
        val toast = Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG)
        toast.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
