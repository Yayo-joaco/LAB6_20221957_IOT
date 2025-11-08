package com.example.lab6_20221957.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.activities.QRDisplayActivity;
import com.example.lab6_20221957.activities.VehicleFormActivity;
import com.example.lab6_20221957.adapters.VehicleAdapter;
import com.example.lab6_20221957.models.Vehicle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class VehiclesFragment extends Fragment {

    private RecyclerView recyclerView;
    private VehicleAdapter adapter;
    private View emptyState;
    private FloatingActionButton fabAdd;

    private FirebaseFirestore db;
    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_vehicles, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        initViews(view);
        setupRecyclerView();
        setupListeners();
        loadVehicles();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        emptyState = view.findViewById(R.id.emptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        adapter = new VehicleAdapter(new VehicleAdapter.OnVehicleClickListener() {
            @Override
            public void onEditClick(Vehicle vehicle) {
                Intent intent = new Intent(getContext(), VehicleFormActivity.class);
                intent.putExtra("vehicle_id", vehicle.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Vehicle vehicle) {
                showDeleteConfirmation(vehicle);
            }

            @Override
            public void onGenerateQRClick(Vehicle vehicle) {
                Intent intent = new Intent(getContext(), QRDisplayActivity.class);
                intent.putExtra("vehicle_id", vehicle.getId());
                startActivity(intent);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), VehicleFormActivity.class);
            startActivity(intent);
        });
    }

    private void loadVehicles() {
        db.collection("vehicles")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        return;
                    }

                    List<Vehicle> vehicles = new ArrayList<>();
                    if (value != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value) {
                            Vehicle vehicle = doc.toObject(Vehicle.class);
                            if (vehicle != null) {
                                vehicles.add(vehicle);
                            }
                        }
                    }

                    adapter.setVehicles(vehicles);
                    updateEmptyState(vehicles.isEmpty());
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

    private void showDeleteConfirmation(Vehicle vehicle) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete_vehicle)
                .setMessage(R.string.confirm_delete_vehicle_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> deleteVehicle(vehicle))
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void deleteVehicle(Vehicle vehicle) {
        // Eliminar registros de combustible asociados
        db.collection("fuel_records")
                .whereEqualTo("vehicleId", vehicle.getId())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        doc.getReference().delete();
                    }

                    // Eliminar vehículo
                    db.collection("vehicles").document(vehicle.getId())
                            .delete();
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recargar datos cuando volvemos al fragmento
        loadVehicles();
    }
}

