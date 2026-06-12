package com.selfstorage.rma.ui.auth;

import android.app.Activity;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.selfstorage.rma.R;

/**
 * Host aktivnost za ekrane prijave/registracije.
 */
public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.auth_container, new LoginFragment())
                    .commit();
        }
    }

    public void showRegister() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.auth_container, new RegisterFragment())
                .addToBackStack(null)
                .commit();
    }

    public void showLogin() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.auth_container, new LoginFragment())
                    .commit();
        }
    }

    public void onAuthSuccess() {
        setResult(Activity.RESULT_OK);
        finish();
    }
}
