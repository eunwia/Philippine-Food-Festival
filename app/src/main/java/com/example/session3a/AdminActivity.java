package com.example.session3a;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    EditText etFullName, etEmail, etPhone, etCity, etRegion;
    Spinner spTicketType, spCategory;
    Button btnUpdate, btnPrevious, btnNext, btnLogout;
    TextView tvTitle;

    DatabaseHelper db;
    int currentIndex = 0;
    int totalAttendees = 0;
    Attendee currentAttendee;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = new DatabaseHelper(this);

        etFullName   = findViewById(R.id.etFullName);
        etEmail      = findViewById(R.id.etEmail);
        etPhone      = findViewById(R.id.etPhone);
        etCity       = findViewById(R.id.etCity);
        etRegion     = findViewById(R.id.etRegion);
        spTicketType = findViewById(R.id.spTicketType);
        spCategory   = findViewById(R.id.spCategory);
        btnUpdate    = findViewById(R.id.btnUpdate);
        btnPrevious  = findViewById(R.id.btnPrevious);
        btnNext      = findViewById(R.id.btnNext);
        btnLogout    = findViewById(R.id.btnLogout);
        tvTitle      = findViewById(R.id.tvTitleSub);

        String[] ticketTypes = {"VIP", "General", "Vendor"};
        spTicketType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, ticketTypes));

        List<String> categories = db.getAllCategoryNames();
        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        totalAttendees = db.getTotalAttendees();
        loadAttendee(currentIndex);

        btnNext.setOnClickListener(v -> {
            if (currentIndex < totalAttendees - 1) {
                currentIndex++;
                loadAttendee(currentIndex);
            } else {
                Toast.makeText(this, "Last record", Toast.LENGTH_SHORT).show();
            }
        });

        btnPrevious.setOnClickListener(v -> {
            if (currentIndex > 0) {
                currentIndex--;
                loadAttendee(currentIndex);
            } else {
                Toast.makeText(this, "First record", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpdate.setOnClickListener(v -> updateAttendee());
        btnLogout.setOnClickListener(v -> finish());
    }

    private void loadAttendee(int index) {
        totalAttendees = db.getTotalAttendees();
        if (totalAttendees == 0) {
            Toast.makeText(this, "No registrations yet", Toast.LENGTH_SHORT).show();
            return;
        }
        currentAttendee = db.getAttendeeByIndex(index);
        if (currentAttendee == null) return;

        tvTitle.setText("Attendee " + (index + 1) + " of " + totalAttendees);
        etFullName.setText(currentAttendee.getFullName());
        etEmail.setText(currentAttendee.getEmail());
        etPhone.setText(currentAttendee.getPhone());
        etCity.setText(currentAttendee.getCity());
        etRegion.setText(currentAttendee.getRegion());

        String[] tickets = {"VIP", "General", "Vendor"};
        for (int i = 0; i < tickets.length; i++) {
            if (tickets[i].equals(currentAttendee.getTicketType())) {
                spTicketType.setSelection(i);
                break;
            }
        }

        List<String> cats = db.getAllCategoryNames();
        for (int i = 0; i < cats.size(); i++) {
            if (cats.get(i).equals(currentAttendee.getCategoryName())) {
                spCategory.setSelection(i);
                break;
            }
        }
    }

    private void updateAttendee() {
        if (currentAttendee == null) return;

        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String region = etRegion.getText().toString().trim();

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

        if (!isValid) return;

        currentAttendee.setFullName(fullName);
        currentAttendee.setEmail(email);
        currentAttendee.setPhone(phone);
        currentAttendee.setCity(city);
        currentAttendee.setRegion(region);
        currentAttendee.setTicketType(spTicketType.getSelectedItem().toString());
        currentAttendee.setCategoryId(
                db.getCategoryIdByName(spCategory.getSelectedItem().toString()));

        if (db.updateAttendee(currentAttendee)) {
            Toast.makeText(this, "Updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }
}