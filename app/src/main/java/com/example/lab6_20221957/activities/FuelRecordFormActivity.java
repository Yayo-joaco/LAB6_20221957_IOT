package com.example.lab6_20221957.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.models.FuelRecord;
import com.example.lab6_20221957.models.Vehicle;
import com.example.lab6_20221957.utils.DateUtils;
import com.example.lab6_20221957.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class FuelRecordFormActivity extends AppCompatActivity {

    private TextInputEditText etRecordId, etDate, etLiters, etMileage, etPrice;
    private Spinner spinnerVehicle;
    private RadioGroup radioGroupFuelType;
    private MaterialButton btnSave, btnCancel, btnDelete;
    private View progressBar;

    private FirebaseFirestore db;
    private String userId;
    private FuelRecord editingRecord;
    private Date selectedDate;
    private List<Vehicle> vehicles;
    private String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fuel_record_form);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        vehicles = new ArrayList<>();

        // Generar ID aleatorio de 5 dígitos
        recordId = ValidationUtils.generateRandomId(5);

        initViews();
        setupListeners();
        loadVehicles();

        // Verificar si estamos editando
        if (getIntent().hasExtra("record_id")) {
            loadRecordData(getIntent().getStringExtra("record_id"));
        } else {
            etRecordId.setText(recordId);
            selectedDate = new Date();
            etDate.setText(DateUtils.formatDate(selectedDate));
        }
    }

    private void initViews() {
        etRecordId = findViewById(R.id.etRecordId);
        spinnerVehicle = findViewById(R.id.spinnerVehicle);
        etDate = findViewById(R.id.etDate);
        etLiters = findViewById(R.id.etLiters);
        etMileage = findViewById(R.id.etMileage);
        etPrice = findViewById(R.id.etPrice);
        radioGroupFuelType = findViewById(R.id.radioGroupFuelType);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnDelete = findViewById(R.id.btnDelete);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveRecord());
        btnCancel.setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
        etDate.setOnClickListener(v -> showDatePicker());
    }

    private void loadVehicles() {
        db.collection("vehicles")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    vehicles.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Vehicle vehicle = doc.toObject(Vehicle.class);
                        vehicles.add(vehicle);
                    }

                    if (vehicles.isEmpty()) {
                        showMessage("No tienes vehículos registrados");
                        finish();
                        return;
                    }

                    setupVehicleSpinner();
                });
    }

    private void setupVehicleSpinner() {
        ArrayAdapter<Vehicle> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                vehicles
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehicle.setAdapter(adapter);
    }

    private void loadRecordData(String recordId) {
        setLoading(true);
        db.collection("fuel_records").document(recordId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    setLoading(false);
                    if (documentSnapshot.exists()) {
                        editingRecord = documentSnapshot.toObject(FuelRecord.class);
                        if (editingRecord != null) {
                            populateFields();
                            btnDelete.setVisibility(View.VISIBLE);
                            ((android.widget.TextView) findViewById(R.id.tvTitle))
                                    .setText(R.string.edit_record);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al cargar registro");
                    finish();
                });
    }

    private void populateFields() {
        etRecordId.setText(editingRecord.getId());
        
        // Seleccionar vehículo en spinner
        for (int i = 0; i < vehicles.size(); i++) {
            if (vehicles.get(i).getId().equals(editingRecord.getVehicleId())) {
                spinnerVehicle.setSelection(i);
                break;
            }
        }

        selectedDate = editingRecord.getDate();
        etDate.setText(DateUtils.formatDate(selectedDate));
        etLiters.setText(String.valueOf(editingRecord.getLiters()));
        etMileage.setText(String.valueOf(editingRecord.getMileage()));
        etPrice.setText(String.valueOf(editingRecord.getTotalPrice()));

        // Seleccionar tipo de combustible
        switch (editingRecord.getFuelType()) {
            case "Gasolina":
                radioGroupFuelType.check(R.id.radioGasoline);
                break;
            case "GLP":
                radioGroupFuelType.check(R.id.radioGLP);
                break;
            case "GNV":
                radioGroupFuelType.check(R.id.radioGNV);
                break;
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
                    etDate.setText(DateUtils.formatDate(selectedDate));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void saveRecord() {
        if (spinnerVehicle.getSelectedItem() == null) {
            showMessage("Selecciona un vehículo");
            return;
        }

        Vehicle selectedVehicle = (Vehicle) spinnerVehicle.getSelectedItem();
        String litersStr = etLiters.getText().toString().trim();
        String mileageStr = etMileage.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        if (!validateInputs(litersStr, mileageStr, priceStr)) {
            return;
        }

        double liters = Double.parseDouble(litersStr);
        int mileage = Integer.parseInt(mileageStr);
        double price = Double.parseDouble(priceStr);

        // VALIDACIÓN CRÍTICA: Verificar que el kilometraje sea mayor al último registro
        validateMileageAndSave(selectedVehicle.getId(), mileage, liters, price, selectedVehicle);
    }

    private void validateMileageAndSave(String vehicleId, int mileage, double liters, double price, Vehicle vehicle) {
        setLoading(true);

        // Buscar registros del vehículo (sin orderBy para evitar problemas de índice)
        db.collection("fuel_records")
                .whereEqualTo("vehicleId", vehicleId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int lastMileage = 0;

                    // Buscar el kilometraje más alto manualmente
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                            FuelRecord record = doc.toObject(FuelRecord.class);
                            if (record != null) {
                                // Si estamos editando, ignorar el registro actual
                                if (editingRecord != null && record.getId().equals(editingRecord.getId())) {
                                    continue;
                                }
                                // Encontrar el kilometraje máximo
                                if (record.getMileage() > lastMileage) {
                                    lastMileage = record.getMileage();
                                }
                            }
                        }
                    }

                    // VALIDACIÓN: El kilometraje debe ser MAYOR al último registro
                    if (lastMileage > 0 && mileage <= lastMileage) {
                        setLoading(false);
                        etMileage.setError(String.format("%s (Último: %,d km)", 
                            getString(R.string.error_mileage_lower), lastMileage));
                        showMessage(String.format("El kilometraje debe ser mayor a %,d km", lastMileage));
                        return;
                    }

                    // Si es el primer registro (lastMileage == 0), permitir cualquier valor positivo
                    if (lastMileage == 0 && mileage <= 0) {
                        setLoading(false);
                        etMileage.setError("El kilometraje debe ser mayor a 0");
                        showMessage("Ingresa un kilometraje válido (mayor a 0)");
                        return;
                    }

                    saveFuelRecord(liters, mileage, price, vehicle);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al consultar registros: " + e.getMessage());
                });
    }

    private void saveFuelRecord(double liters, int mileage, double price, Vehicle vehicle) {
        String fuelType = getSelectedFuelType();
        String finalRecordId = editingRecord != null ? editingRecord.getId() : recordId;

        FuelRecord record = new FuelRecord(
                finalRecordId,
                userId,
                vehicle.getId(),
                vehicle.getNickname(),
                selectedDate,
                liters,
                mileage,
                price,
                fuelType
        );

        if (editingRecord != null) {
            record.setCreatedAt(editingRecord.getCreatedAt());
        }

        db.collection("fuel_records").document(finalRecordId)
                .set(record)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    showMessage(getString(R.string.success_record_saved));
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al guardar registro");
                });
    }

    private boolean validateInputs(String litersStr, String mileageStr, String priceStr) {
        if (litersStr.isEmpty()) {
            etLiters.setError(getString(R.string.error_empty_field));
            return false;
        }

        if (mileageStr.isEmpty()) {
            etMileage.setError(getString(R.string.error_empty_field));
            return false;
        }

        if (priceStr.isEmpty()) {
            etPrice.setError(getString(R.string.error_empty_field));
            return false;
        }

        if (selectedDate == null) {
            etDate.setError(getString(R.string.error_empty_field));
            return false;
        }

        return true;
    }

    private String getSelectedFuelType() {
        int selectedId = radioGroupFuelType.getCheckedRadioButtonId();
        if (selectedId == R.id.radioGasoline) {
            return "Gasolina";
        } else if (selectedId == R.id.radioGLP) {
            return "GLP";
        } else if (selectedId == R.id.radioGNV) {
            return "GNV";
        }
        return "Gasolina";
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_record)
                .setPositiveButton(R.string.yes, (dialog, which) -> deleteRecord())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void deleteRecord() {
        if (editingRecord == null) return;

        setLoading(true);
        db.collection("fuel_records").document(editingRecord.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    showMessage(getString(R.string.success_record_deleted));
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al eliminar registro");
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

