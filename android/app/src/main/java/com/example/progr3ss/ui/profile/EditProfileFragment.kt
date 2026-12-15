package com.example.progr3ss.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.progr3ss.databinding.FragmentEditProfileBinding
import com.example.progr3ss.model.Profile
import com.example.progr3ss.utils.ImageUtils

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()

    private var selectedImage: Uri? = null
    private var usernameFilled = false

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImage = uri
                _binding?.ivEditAvatar?.setImageURI(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnChangePhoto.setOnClickListener { pickImage.launch("image/*") }
        binding.ivEditAvatar.setOnClickListener { pickImage.launch("image/*") }

        binding.btnCancelProfile.setOnClickListener { findNavController().popBackStack() }

        binding.btnSaveProfile.setOnClickListener {
            val bytes = selectedImage?.let {
                ImageUtils.readScaledJpeg(requireContext(), it)
            }
            if (selectedImage != null && bytes == null) {
                Toast.makeText(requireContext(), "Could not read the image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.save(binding.etEditUsername.text.toString(), bytes)
        }

        viewModel.profile.observe(viewLifecycleOwner) { bindProfile(it) }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.saving.observe(viewLifecycleOwner) { saving ->
            binding.btnSaveProfile.isEnabled = !saving
            binding.btnChangePhoto.isEnabled = !saving
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun bindProfile(p: Profile) {
        binding.tvEditEmail.text = p.email.orEmpty()

        // A mezőt csak egyszer töltjük ki, hogy ne írja felül a gépelést
        if (!usernameFilled) {
            binding.etEditUsername.setText(p.username.orEmpty())
            usernameFilled = true
        }

        // A frissen kiválasztott kép elsőbbséget élvez
        if (selectedImage == null) {
            ImageUtils.decodeBase64(p.profileImageBase64)?.let {
                binding.ivEditAvatar.setImageBitmap(it)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}