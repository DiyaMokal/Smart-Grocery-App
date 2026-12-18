package com.example.smartgrocery;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.buttonBrowseProducts)
                .setOnClickListener(v -> {
                    if (getActivity() instanceof MultiScreenActivity) {
                        ((MultiScreenActivity) getActivity())
                                .showProducts();
                    }
                });
    }
}
