package com.selfstorage.rma.ui.main;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.selfstorage.rma.R;
import com.selfstorage.rma.databinding.ActivityMainBinding;
import com.selfstorage.rma.ui.Refreshable;
import com.selfstorage.rma.ui.account.AccountFragment;
import com.selfstorage.rma.ui.catalog.UnitListFragment;
import com.selfstorage.rma.ui.myrentals.MyRentalsFragment;
import com.selfstorage.rma.util.NavEvents;
import com.selfstorage.rma.util.SessionEvents;

/**
 * Glavni ekran koji sadrži tabove donje navigacije: katalog, moja iznajmljivanja i nalog.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_CATALOG = "catalog";
    private static final String TAG_RENTALS = "rentals";
    private static final String TAG_ACCOUNT = "account";
    private static final String KEY_TAB = "selected_tab";

    private ActivityMainBinding binding;
    private Fragment catalogFragment;
    private Fragment rentalsFragment;
    private Fragment accountFragment;
    private Fragment active;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        FragmentManager fm = getSupportFragmentManager();
        int targetId;
        if (savedInstanceState == null) {
            catalogFragment = new UnitListFragment();
            rentalsFragment = new MyRentalsFragment();
            accountFragment = new AccountFragment();
            fm.beginTransaction()
                    .add(R.id.main_container, accountFragment, TAG_ACCOUNT)
                    .add(R.id.main_container, rentalsFragment, TAG_RENTALS)
                    .add(R.id.main_container, catalogFragment, TAG_CATALOG)
                    .commitNow();
            targetId = R.id.nav_catalog;
        } else {
            catalogFragment = fm.findFragmentByTag(TAG_CATALOG);
            rentalsFragment = fm.findFragmentByTag(TAG_RENTALS);
            accountFragment = fm.findFragmentByTag(TAG_ACCOUNT);
            targetId = savedInstanceState.getInt(KEY_TAB, R.id.nav_catalog);
        }

        active = fragmentFor(targetId);
        fm.beginTransaction()
                .hide(catalogFragment)
                .hide(rentalsFragment)
                .hide(accountFragment)
                .show(active)
                .commitNow();

        binding.bottomNav.setOnItemSelectedListener(item -> {
            showFragment(item.getItemId());
            return true;
        });
        binding.bottomNav.setSelectedItemId(targetId);

        SessionEvents.getInstance().expired().observe(this, expired -> {
            if (Boolean.TRUE.equals(expired)) {
                SessionEvents.getInstance().consume();
                Toast.makeText(this, R.string.session_expired, Toast.LENGTH_LONG).show();
                refreshAll();
            }
        });

        NavEvents.getInstance().showRentals().observe(this, show -> {
            if (Boolean.TRUE.equals(show)) {
                NavEvents.getInstance().consume();
                binding.bottomNav.setSelectedItemId(R.id.nav_rentals);
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.bottomNav.getSelectedItemId() != R.id.nav_catalog) {
                    binding.bottomNav.setSelectedItemId(R.id.nav_catalog);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });

        updateTitle(binding.bottomNav.getSelectedItemId());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, binding.bottomNav.getSelectedItemId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (active instanceof Refreshable) {
            ((Refreshable) active).refresh();
        }
    }

    private Fragment fragmentFor(int itemId) {
        if (itemId == R.id.nav_rentals) {
            return rentalsFragment;
        }
        if (itemId == R.id.nav_account) {
            return accountFragment;
        }
        return catalogFragment;
    }

    private void showFragment(int itemId) {
        Fragment target = fragmentFor(itemId);
        if (target == null || target == active) {
            updateTitle(itemId);
            return;
        }
        getSupportFragmentManager().beginTransaction()
                .hide(active)
                .show(target)
                .commit();
        active = target;
        updateTitle(itemId);
        if (target instanceof Refreshable) {
            ((Refreshable) target).refresh();
        }
    }

    private void updateTitle(int itemId) {
        if (itemId == R.id.nav_rentals) {
            binding.toolbar.setTitle(R.string.title_my_rentals);
        } else if (itemId == R.id.nav_account) {
            binding.toolbar.setTitle(R.string.title_account);
        } else {
            binding.toolbar.setTitle(R.string.title_catalog);
        }
    }

    private void refreshAll() {
        if (catalogFragment instanceof Refreshable) {
            ((Refreshable) catalogFragment).refresh();
        }
        if (rentalsFragment instanceof Refreshable) {
            ((Refreshable) rentalsFragment).refresh();
        }
        if (accountFragment instanceof Refreshable) {
            ((Refreshable) accountFragment).refresh();
        }
    }
}
