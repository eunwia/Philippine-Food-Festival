package com.example.session3a;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    EditText etFullName, etEmail, etPhone, etCity, etRegion;
    Spinner spTicketType, spCategory;
    Button btnSubmit, btnBack;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        etFullName   = findViewById(R.id.etFullName);
        etEmail      = findViewById(R.id.etEmail);
        etPhone      = findViewById(R.id.etPhone);
        etCity       = findViewById(R.id.etCity);
        etRegion     = findViewById(R.id.etRegion);
        spTicketType = findViewById(R.id.spTicketType);
        spCategory   = findViewById(R.id.spCategory);
        btnSubmit    = findViewById(R.id.btnSubmit);
        btnBack      = findViewById(R.id.btnBack);

        String[] ticketTypes = {"VIP", "General", "Vendor"};
        spTicketType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, ticketTypes));

        List<String> categories = db.getAllCategoryNames();
        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        btnSubmit.setOnClickListener(v -> submitRegistration());
        btnBack.setOnClickListener(v -> finish());
    }

    private void submitRegistration() {
        String fullName   = etFullName.getText().toString().trim();
        String email      = etEmail.getText().toString().trim();
        String phone      = etPhone.getText().toString().trim();
        String city       = etCity.getText().toString().trim();
        String region     = etRegion.getText().toString().trim();
        String ticketType = spTicketType.getSelectedItem() != null ? spTicketType.getSelectedItem().toString() : "";
        String catName    = spCategory.getSelectedItem() != null ? spCategory.getSelectedItem().toString() : "";

        boolean isValid = true;

        if (fullName.isEmpty()) {
            etFullName.setError("Full Name is required");
            isValid = false;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid Email format");
            isValid = false;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Phone is required");
            isValid = false;
        }

        if (city.isEmpty()) {
            etCity.setError("City is required");
            isValid = false;
        }

        if (region.isEmpty()) {
            etRegion.setError("Region is required");
            isValid = false;
        }

        if (ticketType.isEmpty()) {
            Toast.makeText(this, "Please select a Ticket Type", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (catName.isEmpty()) {
            Toast.makeText(this, "Please select a Category", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        Attendee attendee = new Attendee();
        attendee.setFullName(fullName);
        attendee.setEmail(email);
        attendee.setPhone(phone);
        attendee.setCity(city);
        attendee.setRegion(region);
        attendee.setTicketType(ticketType);
        attendee.setCategoryId(db.getCategoryIdByName(catName));

        if (db.insertAttendee(attendee)) {
            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}