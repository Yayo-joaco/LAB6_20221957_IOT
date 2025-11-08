package com.example.lab6_20221957.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.models.Vehicle;
import com.example.lab6_20221957.utils.DateUtils;
import com.example.lab6_20221957.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

public class VehicleFormActivity extends AppCompatActivity {

    private TextInputEditText etNickname, etPlate, etBrandModel, etYear, etLastReview;
    private MaterialButton btnSave, btnCancel, btnDelete;
    private View progressBar;

    private FirebaseFirestore db;
    private String userId;
    private Vehicle editingVehicle;
    private Date selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_form);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        initViews();
        setupListeners();
        
        // Verificar si estamos editando
        if (getIntent().hasExtra("vehicle_id")) {
            loadVehicleData(getIntent().getStringExtra("vehicle_id"));
        }
    }

    private void initViews() {
        etNickname = findViewById(R.id.etNickname);
        etPlate = findViewById(R.id.etPlate);
        etBrandModel = findViewById(R.id.etBrandModel);
        etYear = findViewById(R.id.etYear);
        etLastReview = findViewById(R.id.etLastReview);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnDelete = findViewById(R.id.btnDelete);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveVehicle());
        btnCancel.setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
        
        etLastReview.setOnClickListener(v -> showDatePicker());
    }

    private void loadVehicleData(String vehicleId) {
        setLoading(true);
        db.collection("vehicles").document(vehicleId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    setLoading(false);
                    if (documentSnapshot.exists()) {
                        editingVehicle = documentSnapshot.toObject(Vehicle.class);
                        if (editingVehicle != null) {
                            populateFields();
                            btnDelete.setVisibility(View.VISIBLE);
                            ((android.widget.TextView) findViewById(R.id.tvTitle))
                                    .setText(R.string.edit_vehicle);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al cargar vehículo");
                    finish();
                });
    }

    private void populateFields() {
        etNickname.setText(editingVehicle.getNickname());
        etPlate.setText(editingVehicle.getLicensePlate());
        etBrandModel.setText(editingVehicle.getBrandModel());
        etYear.setText(String.valueOf(editingVehicle.getYear()));
        
        if (editingVehicle.getLastTechnicalReview() != null) {
            selectedDate = editingVehicle.getLastTechnicalReview();
            etLastReview.setText(DateUtils.formatDate(selectedDate));
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDate != null) {
            calendar.setTime(selectedDate);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    selectedDate = calendar.getTime();
                    etLastReview.setText(DateUtils.formatDate(selectedDate));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void saveVehicle() {
        String nickname = etNickname.getText().toString().trim();
        String plate = etPlate.getText().toString().trim().toUpperCase();
        String brandModel = etBrandModel.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();

        if (!validateInputs(nickname, plate, brandModel, yearStr)) {
            return;
        }

        int year = Integer.parseInt(yearStr);
        
        String vehicleId = editingVehicle != null ? editingVehicle.getId() : UUID.randomUUID().toString();
        
        Vehicle vehicle = new Vehicle(vehicleId, userId, nickname, plate, brandModel, year, selectedDate);
        if (editingVehicle != null) {
            vehicle.setCreatedAt(editingVehicle.getCreatedAt());
        }

        setLoading(true);
        
        db.collection("vehicles").document(vehicleId)
                .set(vehicle)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    showMessage(getString(R.string.success_vehicle_saved));
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al guardar vehículo");
                });
    }

    private boolean validateInputs(String nickname, String plate, String brandModel, String yearStr) {
        if (nickname.isEmpty()) {
            etNickname.setError(getString(R.string.error_empty_field));
            return false;
        }

        if (!ValidationUtils.isValidLicensePlate(plate)) {
            etPlate.setError(getString(R.string.error_invalid_plate));
            return false;
        }

        if (brandModel.isEmpty()) {
            etBrandModel.setError(getString(R.string.error_empty_field));
            return false;
        }

        if (yearStr.isEmpty()) {
            etYear.setError(getString(R.string.error_empty_field));
            return false;
        }

        int year = Integer.parseInt(yearStr);
        if (!ValidationUtils.isValidYear(year)) {
            etYear.setError(getString(R.string.error_invalid_year));
            return false;
        }

        if (selectedDate == null) {
            etLastReview.setError(getString(R.string.error_empty_field));
            return false;
        }

        return true;
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_vehicle)
                .setMessage(R.string.confirm_delete_vehicle_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> deleteVehicle())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void deleteVehicle() {
        if (editingVehicle == null) return;

        setLoading(true);

        // Eliminar registros de combustible asociados
        db.collection("fuel_records")
                .whereEqualTo("vehicleId", editingVehicle.getId())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        doc.getReference().delete();
                    }

                    // Eliminar vehículo
                    db.collection("vehicles").document(editingVehicle.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                setLoading(false);
                                showMessage(getString(R.string.success_vehicle_deleted));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                setLoading(false);
                                showMessage("Error al eliminar vehículo");
                            });
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        btnCancel.setEnabled(!loading);
        btnDelete.setEnabled(!loading);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}

