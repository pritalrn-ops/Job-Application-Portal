package com.example.jobportal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.jobportal.db.AppDatabase
import com.example.jobportal.db.ApplicationEntity
import com.example.jobportal.databinding.FragmentAppliedBinding
import com.example.jobportal.databinding.ItemAppliedJobBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Demonstrates:
 *  - Android Fragment (Cycle-1)
 *  - Room DB: fetch all applications (Cycle-2)
 *  - RecyclerView with a different adapter
 */
class AppliedFragment : Fragment() {

    private var _binding: FragmentAppliedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppliedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvApplied.layoutManager = LinearLayoutManager(requireContext())

        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(requireContext()).applicationDao()
            val applications = dao.getAll()

            if (applications.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvApplied.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvApplied.visibility = View.VISIBLE
                binding.rvApplied.adapter = AppliedJobAdapter(applications)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// ── Inner Adapter ─────────────────────────────────────────────────────────────
class AppliedJobAdapter(private val items: List<ApplicationEntity>) :
    RecyclerView.Adapter<AppliedJobAdapter.VH>() {

    inner class VH(val binding: ItemAppliedJobBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemAppliedJobBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val app = items[position]
        val b = holder.binding
        b.tvAppliedJobTitle.text = app.jobTitle
        b.tvAppliedCompany.text  = app.company
        b.tvAppliedName.text     = "👤 ${app.applicantName}  •  ${app.experience}"
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        b.tvAppliedDate.text = "Applied: ${sdf.format(Date(app.appliedAt))}"
    }

    override fun getItemCount() = items.size
}
