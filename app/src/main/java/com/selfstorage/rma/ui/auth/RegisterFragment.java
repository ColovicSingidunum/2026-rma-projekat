package com.selfstorage.rma.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.selfstorage.rma.R;
import com.selfstorage.rma.databinding.FragmentRegisterBinding;
import com.selfstorage.rma.util.Resource;

/**
 * Forma za registraciju za kreiranje novog naloga.
 */
public class RegisterFragment extends Fragment {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private FragmentRegisterBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        binding.btnToLogin.setOnClickListener(v -> ((AuthActivity) requireActivity()).showLogin());
        binding.btnRegister.setOnClickListener(v -> doRegister());
        binding.inputTelefon.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                doRegister();
                return true;
            }
            return false;
        });
    }

    private void doRegister() {
        String email = binding.inputEmail.getText().toString().trim();
        String password = binding.inputPassword.getText().toString().trim();
        String ime = binding.inputIme.getText().toString().trim();
        String prezime = binding.inputPrezime.getText().toString().trim();
        String telefon = binding.inputTelefon.getText().toString().trim();

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilIme.setError(null);
        binding.tilPrezime.setError(null);
        binding.tilTelefon.setError(null);

        boolean valid = true;
        if (email.isEmpty()) {
            binding.tilEmail.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }
        if (password.isEmpty()) {
            binding.tilPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            binding.tilPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }
        if (ime.isEmpty()) {
            binding.tilIme.setError(getString(R.string.error_ime_required));
            valid = false;
        }
        if (prezime.isEmpty()) {
            binding.tilPrezime.setError(getString(R.string.error_prezime_required));
            valid = false;
        }
        if (telefon.isEmpty()) {
            binding.tilTelefon.setError(getString(R.string.error_telefon_required));
            valid = false;
        }
        if (!valid) {
            return;
        }

        setLoading(true);
        viewModel.register(email, password, ime, prezime, telefon).observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                setLoading(true);
            } else if (res.status == Resource.Status.SUCCESS) {
                setLoading(false);
                ((AuthActivity) requireActivity()).onAuthSuccess();
            } else {
                setLoading(false);
                Toast.makeText(requireContext(), res.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!loading);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
