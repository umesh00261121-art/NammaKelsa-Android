package com.nammakelsa.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.nammakelsa.databinding.FragmentMapBinding
import com.nammakelsa.viewmodel.WorkerViewModel

class MapFragment : Fragment(), OnMapReadyCallback {
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WorkerViewModel by viewModels()
    private var googleMap: GoogleMap? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.mapView.onCreate(savedInstanceState)
        binding.mapView.getMapAsync(this)

        viewModel.workers.observe(viewLifecycleOwner) { workers ->
            googleMap?.clear()
            workers.forEach { worker ->
                worker.location?.let { geoPoint ->
                    val latLng = LatLng(geoPoint.latitude, geoPoint.longitude)
                    googleMap?.addMarker(
                        MarkerOptions()
                            .position(latLng)
                            .title(worker.name)
                            .snippet(worker.skill)
                    )?.tag = worker.uid
                }
            }
        }
        viewModel.loadWorkers()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        // Default center (e.g., a town in India)
        val defaultLocation = LatLng(12.9716, 77.5946) // Bengaluru
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))

        googleMap?.setOnMarkerClickListener { marker ->
            val workerUid = marker.tag as? String
            workerUid?.let {
                val action = MapFragmentDirections.actionMapFragmentToWorkerDetailFragment(it)
                findNavController().navigate(action)
            }
            true
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.mapView.onDestroy()
        _binding = null
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.mapView.onLowMemory()
    }
}
