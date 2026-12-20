package com.example.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

/** Tab 2: shows the tips of the last calculated BMI category. */
public class TipsFragment extends Fragment {

    private TextView tvTitle, tvBody;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tips, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvTitle = view.findViewById(R.id.tvTipsTitle);
        tvBody = view.findViewById(R.id.tvTipsBody);
        refreshTips();
    }

    // Called when the tab becomes visible again (fragments are hidden/shown)
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && getView() != null) {
            refreshTips();
        }
    }

    private void refreshTips() {
        int category = ((MainActivity) requireActivity()).getLastCategory();

        if (category < 0) {
            tvTitle.setText("");
            tvBody.setText(R.string.tips_none);
            return;
        }

        String categoryName = getResources().getStringArray(R.array.category_names)[category];
        tvTitle.setText(getString(R.string.tips_title, categoryName));
        tvTitle.setTextColor(ContextCompat.getColor(requireContext(), BmiUtils.CATEGORY_COLORS[category]));

        String[] tips = getResources().getStringArray(BmiUtils.TIP_ARRAYS[category]);
        StringBuilder builder = new StringBuilder();
        for (String tip : tips) {
            builder.append("\u2022 ").append(tip).append("\n\n");
        }
        tvBody.setText(builder.toString().trim());
    }
}
