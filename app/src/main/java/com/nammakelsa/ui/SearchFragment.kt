package com.nammakelsa.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammakelsa.databinding.FragmentSearchBinding
import com.nammakelsa.model.Worker
import com.nammakelsa.viewmodel.WorkerViewModel

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkerViewModel by viewModels()
    private lateinit var adapter: WorkerAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupFilters()
        
        viewModel.workers.observe(viewLifecycleOwner) { workers ->
            adapter.submitList(workers)
            binding.emptyState.visibility = if (workers.isEmpty()) View.VISIBLE else View.GONE
        }
        
        // Initial load is handled by the ChipGroup listener if a chip is checked,
        // otherwise we call it manually.
        if (binding.chipGroupSkills.checkedChipId == View.NO_ID) {
            viewModel.loadWorkers()
        }
    }

    private fun setupRecyclerView() {
        adapter = WorkerAdapter(
            onCallClick = { worker ->
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${worker.phone}"))
                startActivity(intent)
            },
            onItemClick = { worker ->
                val action = SearchFragmentDirections.actionSearchFragmentToWorkerDetailFragment(worker.uid)
                findNavController().navigate(action)
            }
        )
        binding.rvWorkers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvWorkers.adapter = adapter
    }

    private fun setupFilters() {
        binding.chipGroupSkills.setOnCheckedStateChangeListener { group, checkedIds ->
            val skill = when (checkedIds.firstOrNull()) {
                binding.chipPainter.id -> "Painter"
                binding.chipPlumber.id -> "Plumber"
                binding.chipTiler.id -> "Tiler"
                binding.chipElectrician.id -> "Electrician"
                binding.chipGardener.id -> "Gardener"
                binding.chipCarpenter.id -> "Carpenter"
                else -> "All"
            }
            viewModel.loadWorkers(skill)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
