package com.example.lab6_20221957.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.models.FuelRecord;
import com.example.lab6_20221957.models.Vehicle;
import com.example.lab6_20221957.utils.DateUtils;
import com.example.lab6_20221957.utils.QRGenerator;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class QRDisplayActivity extends AppCompatActivity {

    private ImageView ivQRCode;
    private TextView tvVehicleName, tvPlate, tvMileage, tvLastReview;
    private MaterialButton btnClose;
    private View progressBar;

    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_display);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        initViews();
        setupListeners();

        String vehicleId = getIntent().getStringExtra("vehicle_id");
        if (vehicleId != null) {
            loadVehicleDataAndGenerateQR(vehicleId);
        } else {
            showMessage("Error: No se especificó el vehículo");
            finish();
        }
    }

    private void initViews() {
        ivQRCode = findViewById(R.id.ivQRCode);
        tvVehicleName = findViewById(R.id.tvVehicleName);
        tvPlate = findViewById(R.id.tvPlate);
        tvMileage = findViewById(R.id.tvMileage);
        tvLastReview = findViewById(R.id.tvLastReview);
        btnClose = findViewById(R.id.btnClose);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> finish());
    }

    private void loadVehicleDataAndGenerateQR(String vehicleId) {
        setLoading(true);

        // Cargar datos del vehículo
        db.collection("vehicles").document(vehicleId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Vehicle vehicle = documentSnapshot.toObject(Vehicle.class);
                        if (vehicle != null) {
                            // Cargar último kilometraje
                            loadLastMileageAndGenerateQR(vehicle);
                        }
                    } else {
                        setLoading(false);
                        showMessage("Vehículo no encontrado");
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al cargar datos del vehículo");
                    finish();
                });
    }

    private void loadLastMileageAndGenerateQR(Vehicle vehicle) {
        // Obtener registros de combustible para este vehículo (sin orderBy)
        db.collection("fuel_records")
                .whereEqualTo("vehicleId", vehicle.getId())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    setLoading(false);

                    int lastMileage = 0;
                    
                    // Buscar el kilometraje más alto manualmente
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                            FuelRecord record = doc.toObject(FuelRecord.class);
                            if (record != null && record.getMileage() > lastMileage) {
                                lastMileage = record.getMileage();
                            }
                        }
                    }

                    // Mostrar información del vehículo
                    displayVehicleInfo(vehicle, lastMileage);

                    // Generar código QR
                    generateQRCode(vehicle, lastMileage);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showMessage("Error al cargar kilometraje: " + e.getMessage());
                    finish();
                });
    }

    private void displayVehicleInfo(Vehicle vehicle, int lastMileage) {
        tvVehicleName.setText(vehicle.getNickname());
        tvPlate.setText(vehicle.getLicensePlate());
        tvMileage.setText(String.format("%,d km", lastMileage));
        
        if (vehicle.getLastTechnicalReview() != null) {
            tvLastReview.setText(DateUtils.formatDate(vehicle.getLastTechnicalReview()));
        } else {
            tvLastReview.setText("No registrada");
        }
    }

    private void generateQRCode(Vehicle vehicle, int lastMileage) {
        // Crear el contenido del código QR
        StringBuilder qrContent = new StringBuilder();
        qrContent.append("REVISIÓN TÉCNICA VEHICULAR\n");
        qrContent.append("==========================\n");
        qrContent.append("Placa: ").append(vehicle.getLicensePlate()).append("\n");
        qrContent.append("Vehículo: ").append(vehicle.getNickname()).append("\n");
        qrContent.append("Marca/Modelo: ").append(vehicle.getBrandModel()).append("\n");
        qrContent.append("Año: ").append(vehicle.getYear()).append("\n");
        qrContent.append("Kilometraje: ").append(String.format("%,d km", lastMileage)).append("\n");
        
        if (vehicle.getLastTechnicalReview() != null) {
            qrContent.append("Última revisión: ")
                    .append(DateUtils.formatDate(vehicle.getLastTechnicalReview())).append("\n");
        }
        
        qrContent.append("==========================\n");
        qrContent.append("Generado: ").append(DateUtils.formatDate(new java.util.Date()));

        // Generar el código QR
        Bitmap qrBitmap = QRGenerator.generateQRCode(qrContent.toString(), 512, 512);
        
        if (qrBitmap != null) {
            ivQRCode.setImageBitmap(qrBitmap);
        } else {
            showMessage("Error al generar código QR");
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnClose.setEnabled(!loading);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}

