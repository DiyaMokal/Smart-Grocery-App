package com.example.smartgrocery;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLogin;
    private TextView textForgotPassword;
    private TextView textSignUp;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Connect XML components
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        textForgotPassword = findViewById(R.id.textForgotPassword);
        textSignUp = findViewById(R.id.textSignUp);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Login button
        buttonLogin.setOnClickListener(view -> loginUser());

        // Forgot password
        textForgotPassword.setOnClickListener(
                view -> resetPassword()
        );

        // Sign up
        textSignUp.setOnClickListener(view -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
        });
    }

    private void loginUser() {

        String email = editTextEmail
                .getText()
                .toString()
                .trim();

        String password = editTextPassword
                .getText()
                .toString()
                .trim();

        // Validate email
        if (TextUtils.isEmpty(email)) {

            editTextEmail.setError(
                    "Please enter your email"
            );

            editTextEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            editTextEmail.setError(
                    "Enter a valid email"
            );

            editTextEmail.requestFocus();
            return;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {

            editTextPassword.setError(
                    "Please enter your password"
            );

            editTextPassword.requestFocus();
            return;
        }

        // Firebase Login
        firebaseAuth
                .signInWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        // Get logged-in user's UID
                        String userId = firebaseAuth
                                .getCurrentUser()
                                .getUid();

                        // Get user information from Firestore
                        firestore.collection("users")
                                .document(userId)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {

                                    if (documentSnapshot.exists()) {

                                        // Get role from Firestore
                                        String role =
                                                documentSnapshot.getString("role");

                                        // Admin
                                        if ("admin".equals(role)) {

                                            Intent intent =
                                                    new Intent(
                                                            MainActivity.this,
                                                            AdminDashboardActivity.class
                                                    );

                                            startActivity(intent);
                                            finish();

                                        }

                                        // Normal User
                                        else if ("user".equals(role)) {

                                            Intent intent =
                                                    new Intent(
                                                            MainActivity.this,
                                                            UserDashboardActivity.class
                                                    );

                                            startActivity(intent);
                                            finish();

                                        }

                                        // Role missing/incorrect
                                        else {

                                            Toast.makeText(
                                                    MainActivity.this,
                                                    "Invalid user role",
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }

                                    } else {

                                        Toast.makeText(
                                                MainActivity.this,
                                                "User profile not found",
                                                Toast.LENGTH_LONG
                                        ).show();
                                    }

                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "Error loading user profile",
                                            Toast.LENGTH_LONG
                                    ).show();
                                });

                    } else {

                        Toast.makeText(
                                MainActivity.this,
                                "Login failed: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }

                });
    }

    private void resetPassword() {

        String email = editTextEmail
                .getText()
                .toString()
                .trim();

        // Check email
        if (TextUtils.isEmpty(email)) {

            editTextEmail.setError(
                    "Enter your email first"
            );

            editTextEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            editTextEmail.setError(
                    "Enter a valid email"
            );

            editTextEmail.requestFocus();
            return;
        }

        // Send password reset email
        firebaseAuth
                .sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                MainActivity.this,
                                "Password reset email sent",
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        Toast.makeText(
                                MainActivity.this,
                                "Unable to send reset email",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}