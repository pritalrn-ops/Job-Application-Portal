package com.example.jobportal

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.jobportal.databinding.FragmentProfileBinding

/**
 * Demonstrates:
 *  - Android Fragment (Cycle-1)
 *  - SharedPreferences: save and retrieve profile data (Cycle-2)
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val PREFS_NAME = "JobPortalPrefs"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load saved data from SharedPreferences
        loadProfile()

        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
            Toast.makeText(requireContext(), "Profile saved!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfile() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("name",     binding.etProfileName.text.toString().trim())
            putString("role",     binding.etProfileRole.text.toString().trim())
            putString("email",    binding.etProfileEmail.text.toString().trim())
            putString("phone",    binding.etProfilePhone.text.toString().trim())
            putString("location", binding.etProfileLocation.text.toString().trim())
            apply()
        }
    }

    private fun loadProfile() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        binding.etProfileName.setText(prefs.getString("name", ""))
        binding.etProfileRole.setText(prefs.getString("role", ""))
        binding.etProfileEmail.setText(prefs.getString("email", ""))
        binding.etProfilePhone.setText(prefs.getString("phone", ""))
        binding.etProfileLocation.setText(prefs.getString("location", ""))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
