
package com.example.smartgrocery;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class MultiScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multi_screen);

        Button btnHome = findViewById(R.id.btnHome);
        Button btnProducts = findViewById(R.id.btnProducts);
        Button btnProfile = findViewById(R.id.btnProfile);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        btnHome.setOnClickListener(v ->
                loadFragment(new HomeFragment()));

        btnProducts.setOnClickListener(v ->
                showProducts());

        btnProfile.setOnClickListener(v ->
                loadFragment(new ProfileFragment()));
    }

    public void showProducts() {
        loadFragment(new ProductsFragment());
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
