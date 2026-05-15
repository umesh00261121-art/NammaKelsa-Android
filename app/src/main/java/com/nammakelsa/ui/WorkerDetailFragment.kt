package com.nammakelsa.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.nammakelsa.databinding.FragmentWorkerDetailBinding
import com.nammakelsa.model.Worker
import com.nammakelsa.viewmodel.WorkerViewModel

class WorkerDetailFragment : Fragment() {
    private var _binding: FragmentWorkerDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkerViewModel by viewModels()
    private val args: WorkerDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWorkerDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel.loadWorker(args.workerUid)
        
        viewModel.currentWorker.observe(viewLifecycleOwner) { worker ->
            worker?.let { setupUI(it) }
        }
    }

    private fun setupUI(worker: Worker) {
        binding.tvDetailName.text = worker.name
        binding.chipDetailSkill.text = worker.skill
        binding.tvDetailRate.text = "₹${worker.dailyRate}"
        binding.tvRating.text = "${worker.rating} ★"
        binding.tvJobs.text = worker.jobsCompleted.toString()
        binding.ivVerified.visibility = if (worker.isVerified) View.VISIBLE else View.GONE

        Glide.with(this)
            .load(worker.photoUrl)
            .into(binding.ivBigAvatar)

        val galleryAdapter = GalleryAdapter(worker.galleryUrls)
        binding.rvGallery.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvGallery.adapter = galleryAdapter

        binding.btnDetailCall.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${worker.phone}"))
            startActivity(intent)
        }

        binding.btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Check out ${worker.name}, a skilled ${worker.skill} on Namma-Kelsa!")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Profile"))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
