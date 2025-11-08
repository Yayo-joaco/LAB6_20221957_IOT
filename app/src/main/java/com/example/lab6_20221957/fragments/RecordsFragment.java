package com.example.lab6_20221957.fragments;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.activities.FuelRecordFormActivity;
import com.example.lab6_20221957.adapters.FuelRecordAdapter;
import com.example.lab6_20221957.models.FuelRecord;
import com.example.lab6_20221957.models.Vehicle;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class RecordsFragment extends Fragment {

    private RecyclerView recyclerView;
    private FuelRecordAdapter adapter;
    private View emptyState;
    private FloatingActionButton fabAdd;
    private Spinner spinnerVehicleFilter;
    private MaterialButton btnDateFilter;

    private FirebaseFirestore db;
    private String userId;
    private List<Vehicle> vehicles;
    private String selectedVehicleId = null;
    private Date startDate = null;
    private Date endDate = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_records, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        vehicles = new ArrayList<>();

        initViews(view);
        setupRecyclerView();
        setupListeners();
        loadVehicles();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyState = view.findViewById(R.id.emptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
        spinnerVehicleFilter = view.findViewById(R.id.spinnerVehicleFilter);
        btnDateFilter = view.findViewById(R.id.btnDateFilter);
    }

    private void setupRecyclerView() {
        adapter = new FuelRecordAdapter(new FuelRecordAdapter.OnRecordClickListener() {
            @Override
            public void onEditClick(FuelRecord record) {
                Intent intent = new Intent(getContext(), FuelRecordFormActivity.class);
                intent.putExtra("record_id", record.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(FuelRecord record) {
                showDeleteConfirmation(record);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), FuelRecordFormActivity.class);
            startActivity(intent);
        });

        btnDateFilter.setOnClickListener(v -> showDateRangeDialog());
    }

    private void loadVehicles() {
        db.collection("vehicles")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    vehicles.clear();
                    vehicles.add(new Vehicle() {{
                        setId(null);
                        setNickname("Todos los vehículos");
                    }});

                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        Vehicle vehicle = doc.toObject(Vehicle.class);
                        if (vehicle != null) {
                            vehicles.add(vehicle);
                        }
                    }

                    setupVehicleSpinner();
                    loadRecords();
                });
    }

    private void setupVehicleSpinner() {
        ArrayAdapter<Vehicle> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                vehicles
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehicleFilter.setAdapter(adapter);

        spinnerVehicleFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                Vehicle selected = vehicles.get(position);
                selectedVehicleId = selected.getId();
                loadRecords();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void showDateRangeDialog() {
        Calendar calendar = Calendar.getInstance();

        // Seleccionar fecha de inicio
        DatePickerDialog startDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar start = Calendar.getInstance();
                    start.set(year, month, dayOfMonth, 0, 0, 0);
                    startDate = start.getTime();

                    // Seleccionar fecha de fin
                    DatePickerDialog endDialog = new DatePickerDialog(
                            requireContext(),
                            (view2, year2, month2, dayOfMonth2) -> {
                                Calendar end = Calendar.getInstance();
                                end.set(year2, month2, dayOfMonth2, 23, 59, 59);
                                endDate = end.getTime();
                                loadRecords();
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    );
                    endDialog.setTitle("Fecha fin");
                    endDialog.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        startDialog.setTitle("Fecha inicio");
        startDialog.show();
    }

    private void loadRecords() {
        // Query base: solo filtrar por userId
        db.collection("fuel_records")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        return;
                    }

                    List<FuelRecord> records = new ArrayList<>();
                    if (value != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value) {
                            FuelRecord record = doc.toObject(FuelRecord.class);
                            if (record != null) {
                                // Filtrar por vehículo si se seleccionó uno específico
                                if (selectedVehicleId != null && !record.getVehicleId().equals(selectedVehicleId)) {
                                    continue; // Saltar este registro
                                }

                                // Filtrar por fecha si se seleccionó
                                if (startDate != null && endDate != null) {
                                    if (record.getDate().before(startDate) || record.getDate().after(endDate)) {
                                        continue; // Saltar este registro
                                    }
                                }

                                records.add(record);
                            }
                        }
                    }

                    // Ordenar por fecha manualmente (más reciente primero)
                    records.sort((r1, r2) -> r2.getDate().compareTo(r1.getDate()));

                    adapter.setRecords(records);
                    updateEmptyState(records.isEmpty());
                });
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmation(FuelRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete_record)
                .setPositiveButton(R.string.yes, (dialog, which) -> deleteRecord(record))
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void deleteRecord(FuelRecord record) {
        db.collection("fuel_records").document(record.getId()).delete();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecords();
    }
}

