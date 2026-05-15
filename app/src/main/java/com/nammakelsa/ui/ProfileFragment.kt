package com.nammakelsa.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.firebase.auth.FirebaseAuth
import com.nammakelsa.R
import com.nammakelsa.databinding.FragmentProfileBinding
import com.nammakelsa.model.Worker
import com.nammakelsa.util.ImageUtils
import com.nammakelsa.viewmodel.WorkerViewModel

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkerViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                uploadImage(uri)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val uid = auth.uid ?: return
        viewModel.loadWorker(uid)

        viewModel.currentWorker.observe(viewLifecycleOwner) { worker ->
            worker?.let { populateUI(it) }
        }

        binding.swAvailable.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateAvailability(isChecked)
        }

        binding.btnSave.setOnClickListener {
            saveProfile()
        }

        binding.ivGallery1.setOnClickListener { pickImage() }
        binding.ivGallery2.setOnClickListener { pickImage() }
        binding.ivGallery3.setOnClickListener { pickImage() }
    }

    private fun populateUI(worker: Worker) {
        binding.etName.setText(worker.name)
        binding.etDailyRate.setText(worker.dailyRate.toString())
        binding.swAvailable.isChecked = worker.isAvailable
        
        // Set chip selection based on skill
        when (worker.skill) {
            "Painter" -> binding.chipPainter.isChecked = true
            "Plumber" -> binding.chipPlumber.isChecked = true
            "Tiler" -> binding.chipTiler.isChecked = true
            "Electrician" -> binding.chipElectrician.isChecked = true
            "Gardener" -> binding.chipGardener.isChecked = true
            "Carpenter" -> binding.chipCarpenter.isChecked = true
        }
    }

    private fun saveProfile() {
        val uid = auth.uid ?: return
        val name = binding.etName.text.toString()
        val dailyRate = binding.etDailyRate.text.toString().toIntOrNull() ?: 0
        val selectedChipId = binding.cgSkills.checkedChipId
        val skill = when (selectedChipId) {
            R.id.chipPainter -> "Painter"
            R.id.chipPlumber -> "Plumber"
            R.id.chipTiler -> "Tiler"
            R.id.chipElectrician -> "Electrician"
            R.id.chipGardener -> "Gardener"
            R.id.chipCarpenter -> "Carpenter"
            else -> ""
        }

        val updatedWorker = viewModel.currentWorker.value?.copy(
            name = name,
            dailyRate = dailyRate,
            skill = skill
        ) ?: Worker(uid = uid, name = name, dailyRate = dailyRate, skill = skill)

        viewModel.saveProfile(updatedWorker)
        Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        pickImageLauncher.launch(intent)
    }

    private fun uploadImage(uri: Uri) {
        val bytes = ImageUtils.compressImage(uri, requireContext())
        viewModel.uploadGalleryImage(bytes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
