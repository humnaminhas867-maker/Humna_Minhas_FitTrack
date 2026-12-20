package com.example.fittrack;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Host activity: holds the BottomNavigationView and the three fragments
 * (Calculator, Tips, About). It also stores the last calculated result
 * so that the Tips fragment can show tips for that category.
 */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TIPS = "open_tips";

    private static final String TAG_CALCULATOR = "calculator";
    private static final String TAG_TIPS = "tips";
    private static final String TAG_ABOUT = "about";
    private static final String KEY_CATEGORY = "last_category";
    private static final String KEY_NAME = "last_name";

    private BottomNavigationView bottomNav;
    private int lastCategory = -1;   // -1 = nothing calculated yet
    private String lastName;

    // Asks the user for the notification permission (Android 13+)
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this, R.string.permission_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lastName = getString(R.string.default_user);
        NotificationHelper.createChannel(this);

        bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_calculator) {
                showFragment(TAG_CALCULATOR);
            } else if (id == R.id.nav_tips) {
                showFragment(TAG_TIPS);
            } else if (id == R.id.nav_about) {
                showFragment(TAG_ABOUT);
            }
            return true;
        });

        // Show the first tab only on a fresh start (not after rotation)
        if (savedInstanceState == null) {
            showFragment(TAG_CALCULATOR);
        }

        askNotificationPermission();
    }

    /** Asks for POST_NOTIFICATIONS on Android 13 and above. */
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    /** Shows one fragment and hides the others, so form data is kept between tabs. */
    private void showFragment(String tag) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        for (Fragment f : fm.getFragments()) {
            ft.hide(f);
        }
        Fragment target = fm.findFragmentByTag(tag);
        if (target == null) {
            target = createFragment(tag);
            ft.add(R.id.fragment_container, target, tag);
        } else {
            ft.show(target);
        }
        ft.commit();
    }

    private Fragment createFragment(String tag) {
        switch (tag) {
            case TAG_TIPS:
                return new TipsFragment();
            case TAG_ABOUT:
                return new AboutFragment();
            default:
                return new CalculatorFragment();
        }
    }

    /** Called by CalculatorFragment after a successful calculation. */
    public void setLastResult(String name, int category) {
        lastName = name;
        lastCategory = category;
    }

    public int getLastCategory() {
        return lastCategory;
    }

    // ---------------- Options menu ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_reset) {
            confirmReset();
            return true;
        } else if (id == R.id.menu_water) {
            NotificationHelper.showWaterReminder(this, lastName);
            return true;
        } else if (id == R.id.menu_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** AlertDialog before the form is reset. */
    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_reset_title)
                .setMessage(R.string.dialog_reset_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> resetCalculator())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void resetCalculator() {
        bottomNav.setSelectedItemId(R.id.nav_calculator);
        FragmentManager fm = getSupportFragmentManager();
        fm.executePendingTransactions();
        Fragment f = fm.findFragmentByTag(TAG_CALCULATOR);
        if (f instanceof CalculatorFragment) {
            ((CalculatorFragment) f).resetForm();
        }
        Toast.makeText(this, R.string.form_cleared, Toast.LENGTH_SHORT).show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(getString(R.string.about_message,
                        getString(R.string.version_name),
                        getString(R.string.developer_name)))
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    // ---------------- Result screen asks for the Tips tab ----------------

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra(EXTRA_OPEN_TIPS, false)) {
            bottomNav.setSelectedItemId(R.id.nav_tips);
        }
    }

    // ---------------- Orientation: save and restore data ----------------

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CATEGORY, lastCategory);
        outState.putString(KEY_NAME, lastName);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        lastCategory = savedInstanceState.getInt(KEY_CATEGORY, -1);
        lastName = savedInstanceState.getString(KEY_NAME, getString(R.string.default_user));
    }
}
