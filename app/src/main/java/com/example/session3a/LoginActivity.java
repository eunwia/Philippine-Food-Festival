package com.example.session3a;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin;

    private static final String ADMIN_USER = "Admin";
    private static final String ADMIN_PASS = "Admin123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            boolean isValid = true;
            if (user.isEmpty()) {
                etUsername.setError("Username is required");
                isValid = false;
            }
            if (pass.isEmpty()) {
                etPassword.setError("Password is required");
                isValid = false;
            }

            if (!isValid) return;

            if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
                startActivity(new Intent(this, AdminActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}