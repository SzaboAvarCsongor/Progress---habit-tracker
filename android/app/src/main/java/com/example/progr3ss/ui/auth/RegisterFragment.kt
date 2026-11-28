package com.example.progr3ss.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.progr3ss.R
import com.example.progr3ss.databinding.FragmentRegisterBinding
import com.example.progr3ss.utils.SessionManager

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Gépelés közben is ellenőrizzük az egyezést
        binding.etPassword.doAfterTextChanged { checkPasswordsMatch() }
        binding.etConfirmPassword.doAfterTextChanged { checkPasswordsMatch() }

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirm = binding.etConfirmPassword.text.toString()

            when {
                username.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty() ->
                    toast("All fields are required")
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    toast("Invalid email address")
                password != confirm -> checkPasswordsMatch()
                else -> viewModel.register(username, email, password)
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.btnRegister.isEnabled = !loading
        }

        viewModel.registerResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { response ->
                SessionManager(requireContext().applicationContext)
                    .saveTokens(response.tokens.accessToken, response.tokens.refreshToken)
                toast("Welcome ${response.user?.profile?.username ?: ""}")
                findNavController().navigate(R.id.action_registerFragment_to_homeFragment)
            }.onFailure { error ->
                toast(error.message ?: "Registration failed")
            }
        }
    }

    // Piros keret + hibaszöveg, ha a két jelszó eltér
    private fun checkPasswordsMatch(): Boolean {
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirmPassword.text.toString()
        val mismatch = confirm.isNotEmpty() && password != confirm

        val bg = if (mismatch) R.drawable.bg_input_error else R.drawable.bg_input_normal
        binding.etPassword.setBackgroundResource(bg)
        binding.etConfirmPassword.setBackgroundResource(bg)
        binding.tvPasswordError.visibility = if (mismatch) View.VISIBLE else View.GONE
        return !mismatch
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}