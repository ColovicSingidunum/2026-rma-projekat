package com.selfstorage.rma.ui.account;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.ProfileResponse;
import com.selfstorage.rma.databinding.FragmentAccountBinding;
import com.selfstorage.rma.ui.Refreshable;
import com.selfstorage.rma.ui.auth.AuthActivity;
import com.selfstorage.rma.ui.auth.AuthViewModel;
import com.selfstorage.rma.util.Resource;
import com.selfstorage.rma.util.SessionManager;

/**
 * Ekran naloga koji prikazuje profil koji se može menjati za prijavljenog korisnika, ili poziv na prijavu za gosta.
 */
public class AccountFragment extends Fragment implements Refreshable {

    private FragmentAccountBinding binding;
    private AuthViewModel viewModel;

    private final ActivityResultLauncher<Intent> authLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    refresh();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnAccountLogin.setOnClickListener(v ->
                authLauncher.launch(new Intent(requireContext(), AuthActivity.class)));
        binding.btnAccountChangePassword.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ChangePasswordActivity.class)));
        binding.btnAccountLogout.setOnClickListener(v -> {
            SessionManager.getInstance(requireContext()).clear();
            refresh();
        });
        binding.btnSaveProfile.setOnClickListener(v -> save());
        binding.inputTelefon.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                save();
                return true;
            }
            return false;
        });

        refresh();
    }

    @Override
    public void refresh() {
        if (binding == null) {
            return;
        }
        boolean loggedIn = SessionManager.getInstance(requireContext()).isLoggedIn();
        binding.groupProfile.setVisibility(loggedIn ? View.VISIBLE : View.GONE);
        binding.groupGuest.setVisibility(loggedIn ? View.GONE : View.VISIBLE);
        if (loggedIn) {
            loadProfile();
        }
    }

    private void loadProfile() {
        setLoading(true);
        viewModel.getProfile().observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                setLoading(true);
            } else if (res.status == Resource.Status.SUCCESS && res.data != null) {
                setLoading(false);
                populate(res.data);
            } else {
                setLoading(false);
                Toast.makeText(requireContext(), R.string.error_loading_profile, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void populate(ProfileResponse p) {
        binding.inputEmail.setText(p.email);
        binding.inputIme.setText(p.ime);
        binding.inputPrezime.setText(p.prezime);
        binding.inputTelefon.setText(p.telefon);
    }

    private void save() {
        String ime = text(binding.inputIme);
        String prezime = text(binding.inputPrezime);
        String telefon = text(binding.inputTelefon);
        binding.tilIme.setError(null);
        binding.tilPrezime.setError(null);
        binding.tilTelefon.setError(null);

        boolean valid = true;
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
        viewModel.updateProfile(ime, prezime, telefon).observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.LOADING) {
                setLoading(true);
            } else if (res.status == Resource.Status.SUCCESS && res.data != null) {
                setLoading(false);
                populate(res.data);
                Toast.makeText(requireContext(), R.string.profile_updated, Toast.LENGTH_SHORT).show();
            } else {
                setLoading(false);
                Toast.makeText(requireContext(), res.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String text(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSaveProfile.setEnabled(!loading);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
