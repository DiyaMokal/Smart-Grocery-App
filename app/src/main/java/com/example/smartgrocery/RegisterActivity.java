package com.example.smartgrocery;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;

    private Button buttonRegister;
    private TextView textLogin;

    private FirebaseAuth firebaseAuth;

    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        // Connect XML components
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword =
                findViewById(R.id.editTextConfirmPassword);

        buttonRegister = findViewById(R.id.buttonRegister);
        textLogin = findViewById(R.id.textLogin);

        // Initialize Firebase Authentication
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Create account
        buttonRegister.setOnClickListener(
                view -> registerUser()
        );

        // Go back to Login
        textLogin.setOnClickListener(view -> finish());
    }

    private void registerUser() {

        String name = editTextName
                .getText()
                .toString()
                .trim();

        String email = editTextEmail
                .getText()
                .toString()
                .trim();

        String password = editTextPassword
                .getText()
                .toString()
                .trim();

        String confirmPassword = editTextConfirmPassword
                .getText()
                .toString()
                .trim();


        // Check name
        if (TextUtils.isEmpty(name)) {

            editTextName.setError(
                    "Please enter your name"
            );

            editTextName.requestFocus();
            return;
        }


        // Check email
        if (TextUtils.isEmpty(email)) {

            editTextEmail.setError(
                    "Please enter your email"
            );

            editTextEmail.requestFocus();
            return;
        }


        // Check valid email
        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            editTextEmail.setError(
                    "Enter a valid email"
            );

            editTextEmail.requestFocus();
            return;
        }


        // Check password
        if (TextUtils.isEmpty(password)) {

            editTextPassword.setError(
                    "Please enter a password"
            );

            editTextPassword.requestFocus();
            return;
        }


        // Password length
        if (password.length() < 6) {

            editTextPassword.setError(
                    "Password must be at least 6 characters"
            );

            editTextPassword.requestFocus();
            return;
        }


        // Check confirm password
        if (TextUtils.isEmpty(confirmPassword)) {

            editTextConfirmPassword.setError(
                    "Please confirm your password"
            );

            editTextConfirmPassword.requestFocus();
            return;
        }


        // Compare passwords
        if (!password.equals(confirmPassword)) {

            editTextConfirmPassword.setError(
                    "Passwords do not match"
            );

            editTextConfirmPassword.requestFocus();
            return;
        }


        // Create Firebase account
        firebaseAuth
                .createUserWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        // Get the unique Firebase User ID
                        String userId = firebaseAuth
                                .getCurrentUser()
                                .getUid();

                        // Create user data
                        Map<String, Object> user = new HashMap<>();

                        user.put("name", name);
                        user.put("email", email);
                        user.put("userId", userId);
                        user.put("role", "user");
                        user.put(
                                "registeredAt",
                                FieldValue.serverTimestamp()
                        );

                        // Store data in Firestore
                        firestore
                                .collection("users")
                                .document(userId)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            RegisterActivity.this,
                                            "Registration Successful!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(
                                            RegisterActivity.this,
                                            "Account created, but data could not be saved: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });



                    } else {

                        String message =
                                "Registration Failed";

                        if (task.getException() != null) {

                            message += ": "
                                    + task.getException()
                                    .getMessage();
                        }

                        Toast.makeText(
                                RegisterActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}