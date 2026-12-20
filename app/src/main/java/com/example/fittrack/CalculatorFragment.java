package com.example.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Tab 1: the form. Validates input, calculates BMI and opens ResultActivity.
 * Note: EditText, RadioGroup and Spinner have ids, so Android restores their
 * values automatically when the screen is rotated.
 */
public class CalculatorFragment extends Fragment {

    private EditText etName, etAge, etHeight, etWeight;
    private RadioGroup rgGender;
    private Spinner spActivity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calculator, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etName = view.findViewById(R.id.etName);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        rgGender = view.findViewById(R.id.rgGender);
        spActivity = view.findViewById(R.id.spActivity);
        Button btnCalculate = view.findViewById(R.id.btnCalculate);
        Button btnReset = view.findViewById(R.id.btnReset);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> resetForm());
    }

    /** Validates the form; if everything is valid, calculates and opens the result screen. */
    private void calculate() {
        String name = etName.getText().toString().trim();
        boolean valid = true;

        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name_empty));
            valid = false;
        }

        int age;
        try {
            age = Integer.parseInt(etAge.getText().toString().trim());
        } catch (NumberFormatException e) {
            age = -1;
        }
        if (age < 5 || age > 100) {
            etAge.setError(getString(R.string.error_age));
            valid = false;
        }

        double height = parseNumber(etHeight.getText().toString().trim());
        if (Double.isNaN(height) || height < 50 || height > 250) {
            etHeight.setError(getString(R.string.error_height));
            valid = false;
        }

        double weight = parseNumber(etWeight.getText().toString().trim());
        if (Double.isNaN(weight) || weight < 10 || weight > 300) {
            etWeight.setError(getString(R.string.error_weight));
            valid = false;
        }

        int checkedId = rgGender.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(requireContext(), R.string.error_gender, Toast.LENGTH_SHORT).show();
            valid = false;
        }

        if (!valid) {
            return;   // no calculation happens
        }

        // ---- Calculations ----
        double heightM = height / 100.0;
        double bmi = weight / (heightM * heightM);
        double minWeight = 18.5 * heightM * heightM;
        double maxWeight = 24.9 * heightM * heightM;

        double waterMl = weight * 35;
        if (spActivity.getSelectedItemPosition() == 2) {   // High activity
            waterMl += 500;
        }
        double waterLitres = waterMl / 1000.0;

        int category = BmiUtils.getCategoryIndex(bmi);
        String gender = ((RadioButton) requireView().findViewById(checkedId)).getText().toString();
        String activity = spActivity.getSelectedItem().toString();

        // Tell the host activity, so the Tips tab can show the right tips
        ((MainActivity) requireActivity()).setLastResult(name, category);

        // ---- Explicit intent with extras ----
        Intent intent = new Intent(requireContext(), ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_NAME, name);
        intent.putExtra(ResultActivity.EXTRA_AGE, age);
        intent.putExtra(ResultActivity.EXTRA_GENDER, gender);
        intent.putExtra(ResultActivity.EXTRA_ACTIVITY, activity);
        intent.putExtra(ResultActivity.EXTRA_BMI, bmi);
        intent.putExtra(ResultActivity.EXTRA_CATEGORY, category);
        intent.putExtra(ResultActivity.EXTRA_MIN_WEIGHT, minWeight);
        intent.putExtra(ResultActivity.EXTRA_MAX_WEIGHT, maxWeight);
        intent.putExtra(ResultActivity.EXTRA_WATER, waterLitres);
        startActivity(intent);
    }

    /** Converts text to a number; returns NaN if the text is empty or not a number. */
    private double parseNumber(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    /** Clears every field of the form. Also called from the options menu. */
    public void resetForm() {
        etName.setText("");
        etAge.setText("");
        etHeight.setText("");
        etWeight.setText("");
        etName.setError(null);
        etAge.setError(null);
        etHeight.setError(null);
        etWeight.setError(null);
        rgGender.clearCheck();
        spActivity.setSelection(0);
        etName.requestFocus();
    }
}
