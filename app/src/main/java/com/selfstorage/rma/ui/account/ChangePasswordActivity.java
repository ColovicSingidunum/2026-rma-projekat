package com.selfstorage.rma.ui.account;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.selfstorage.rma.R;
import com.selfstorage.rma.databinding.ActivityChangePasswordBinding;
import com.selfstorage.rma.ui.auth.AuthViewModel;
import com.selfstorage.rma.util.Resource;
import com.selfstorage.rma.util.SessionEvents;

/**
 * Ekran za promenu lozinke.
 */
public class ChangePasswordActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD = 6;

    private ActivityChangePasswordBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChangePasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.btnSavePassword.setOnClickListener(v -> submit());
        binding.inputNewPasswordConfirm.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });

        SessionEvents.getInstance().expired().observe(this, expired -> {
            if (Boolean.TRUE.equals(expired)) {
                finish();
            }
        });
    }

    private void submit() {
        String oldPassword = binding.inputOldPassword.getText().toString().trim();
        String newPassword = binding.inputNewPassword.getText().toString().trim();
        String confirm = binding.inputNewPasswordConfirm.getText().toString().trim();
        binding.tilOldPassword.setError(null);
        binding.tilNewPassword.setError(null);
        binding.tilNewPasswordConfirm.setError(null);

        boolean valid = true;
        if (oldPassword.isEmpty()) {
            binding.tilOldPassword.setError(getString(R.string.error_password_required));
            valid = false;
        }
        if (newPassword.length() < MIN_PASSWORD) {
            binding.tilNewPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }
        if (!confirm.equals(newPassword)) {
            binding.tilNewPasswordConfirm.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) {
            return;
        }

        setLoading(true);
        viewModel.changePassword(oldPassword, newPassword).observe(this, res -> {
            if (res.status == Resource.Status.LOADING) {
                setLoading(true);
            } else if (res.status == Resource.Status.SUCCESS) {
                setLoading(false);
                Toast.makeText(this, R.string.change_password_success, Toast.LENGTH_LONG).show();
                finish();
            } else {
                setLoading(false);
                Toast.makeText(this, res.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? android.view.View.VISIBLE : android.view.View.GONE);
        binding.btnSavePassword.setEnabled(!loading);
    }
}
