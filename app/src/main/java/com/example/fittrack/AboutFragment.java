package com.example.fittrack;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/** Tab 3: about the app, disclaimer, WHO link (browser) and emergency call (dialer). */
public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_about, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button btnWho = view.findViewById(R.id.btnWho);
        Button btnCall = view.findViewById(R.id.btnCall1122);

        // Implicit intent: open the browser
        btnWho.setOnClickListener(v ->
                openIntent(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.who_url)))));

        // Implicit intent: open the dialer with the number filled in
        btnCall.setOnClickListener(v ->
                openIntent(new Intent(Intent.ACTION_DIAL, Uri.parse(getString(R.string.emergency_uri)))));
    }

    private void openIntent(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_app, Toast.LENGTH_SHORT).show();
        }
    }
}
