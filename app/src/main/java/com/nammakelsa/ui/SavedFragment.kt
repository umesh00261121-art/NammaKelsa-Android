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
import com.nammakelsa.databinding.FragmentSavedBinding
import com.nammakelsa.viewmodel.WorkerViewModel

class SavedFragment : Fragment() {
    private var _binding: FragmentSavedBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkerViewModel by viewModels()
    private lateinit var adapter: WorkerAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        
        // Note: For simplicity in this demo, we'll just show all workers or a filtered set.
        // In a real app, we would fetch UIDs from the 'saved' collection and then fetch those workers.
        viewModel.workers.observe(viewLifecycleOwner) { workers ->
            adapter.submitList(workers)
        }
        
        viewModel.loadWorkers()
    }

    private fun setupRecyclerView() {
        adapter = WorkerAdapter(
            onCallClick = { worker ->
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${worker.phone}"))
                startActivity(intent)
            },
            onItemClick = { worker ->
                val action = SavedFragmentDirections.actionSavedFragmentToWorkerDetailFragment(worker.uid)
                findNavController().navigate(action)
            }
        )
        binding.rvSaved.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSaved.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
