package com.vcam.app.ui.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.vcam.app.databinding.FragmentControllerBinding

class ControllerFragment : Fragment() {

    private var _binding: FragmentControllerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentControllerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnReplace.setOnClickListener {
            Toast.makeText(context, "Camera replaced", Toast.LENGTH_SHORT).show()
            // Logic to start virtual camera injection
        }

        binding.btnRestore.setOnClickListener {
            Toast.makeText(context, "Original camera restored", Toast.LENGTH_SHORT).show()
            // Logic to stop virtual camera injection
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
