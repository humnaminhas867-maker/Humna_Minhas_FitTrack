package com.example.fittrack;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/** Shows the BMI result received through intent extras. Has a landscape layout. */
public class ResultActivity extends AppCompatActivity {

    // Keys used with putExtra() / getXxxExtra()
    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_AGE = "extra_age";
    public static final String EXTRA_GENDER = "extra_gender";
    public static final String EXTRA_ACTIVITY = "extra_activity";
    public static final String EXTRA_BMI = "extra_bmi";
    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_MIN_WEIGHT = "extra_min_weight";
    public static final String EXTRA_MAX_WEIGHT = "extra_max_weight";
    public static final String EXTRA_WATER = "extra_water";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(R.string.title_result);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // ---- Receive the data sent with putExtra() ----
        Intent intent = getIntent();
        final String name = intent.getStringExtra(EXTRA_NAME);
        double bmi = intent.getDoubleExtra(EXTRA_BMI, 0);
        int category = intent.getIntExtra(EXTRA_CATEGORY, 1);
        double minWeight = intent.getDoubleExtra(EXTRA_MIN_WEIGHT, 0);
        double maxWeight = intent.getDoubleExtra(EXTRA_MAX_WEIGHT, 0);
        double water = intent.getDoubleExtra(EXTRA_WATER, 0);

        final String categoryName = getResources().getStringArray(R.array.category_names)[category];
        int color = ContextCompat.getColor(this, BmiUtils.CATEGORY_COLORS[category]);

        // ---- Show the data ----
        TextView tvName = findViewById(R.id.tvResultName);
        TextView tvBmi = findViewById(R.id.tvBmiValue);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvRange = findViewById(R.id.tvRange);
        TextView tvWater = findViewById(R.id.tvWater);

        tvName.setText(getString(R.string.result_name, name));
        tvBmi.setText(getString(R.string.result_bmi, bmi));
        tvBmi.setTextColor(color);
        tvCategory.setText(getString(R.string.result_category, categoryName));
        tvCategory.setTextColor(color);
        tvRange.setText(getString(R.string.result_range, minWeight, maxWeight));
        tvWater.setText(getString(R.string.result_water, water));

        // ---- Buttons ----
        Button btnTips = findViewById(R.id.btnTips);
        Button btnShare = findViewById(R.id.btnShare);
        Button btnWater = findViewById(R.id.btnWaterReminder);
        Button btnRecalculate = findViewById(R.id.btnRecalculate);

        // Go back to MainActivity and open the Tips tab
        btnTips.setOnClickListener(v -> {
            Intent tipsIntent = new Intent(this, MainActivity.class);
            tipsIntent.putExtra(MainActivity.EXTRA_OPEN_TIPS, true);
            tipsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(tipsIntent);
        });

        // Implicit intent: share text
        btnShare.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, bmi, categoryName));
            try {
                startActivity(Intent.createChooser(share, getString(R.string.share_title)));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show();
            }
        });

        // Notification
        btnWater.setOnClickListener(v -> NotificationHelper.showWaterReminder(this, name));

        // Close this screen: the user returns to the form
        btnRecalculate.setOnClickListener(v -> finish());
    }

    // Back arrow in the action bar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
