package com.example.lab6_20221957.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.models.Vehicle;
import com.example.lab6_20221957.utils.DateUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    private List<Vehicle> vehicles;
    private OnVehicleClickListener listener;

    public interface OnVehicleClickListener {
        void onEditClick(Vehicle vehicle);
        void onDeleteClick(Vehicle vehicle);
        void onGenerateQRClick(Vehicle vehicle);
    }

    public VehicleAdapter(OnVehicleClickListener listener) {
        this.vehicles = new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vehicle, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle vehicle = vehicles.get(position);
        holder.bind(vehicle);
    }

    @Override
    public int getItemCount() {
        return vehicles.size();
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
        notifyDataSetChanged();
    }

    class VehicleViewHolder extends RecyclerView.ViewHolder {
        TextView tvNickname, tvPlate, tvBrandModel, tvYear, tvLastReview;
        ImageView ivMenu;
        MaterialButton btnGenerateQR;

        public VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNickname = itemView.findViewById(R.id.tvNickname);
            tvPlate = itemView.findViewById(R.id.tvPlate);
            tvBrandModel = itemView.findViewById(R.id.tvBrandModel);
            tvYear = itemView.findViewById(R.id.tvYear);
            tvLastReview = itemView.findViewById(R.id.tvLastReview);
            ivMenu = itemView.findViewById(R.id.ivMenu);
            btnGenerateQR = itemView.findViewById(R.id.btnGenerateQR);
        }

        public void bind(Vehicle vehicle) {
            tvNickname.setText(vehicle.getNickname());
            tvPlate.setText(vehicle.getLicensePlate());
            tvBrandModel.setText(vehicle.getBrandModel());
            tvYear.setText(String.format("Año %d", vehicle.getYear()));
            
            if (vehicle.getLastTechnicalReview() != null) {
                tvLastReview.setText(String.format("Última revisión: %s", 
                    DateUtils.formatDate(vehicle.getLastTechnicalReview())));
            }

            ivMenu.setOnClickListener(v -> showPopupMenu(v, vehicle));
            btnGenerateQR.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGenerateQRClick(vehicle);
                }
            });
        }

        private void showPopupMenu(View view, Vehicle vehicle) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.vehicle_menu);
            
            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_edit) {
                    if (listener != null) listener.onEditClick(vehicle);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    if (listener != null) listener.onDeleteClick(vehicle);
                    return true;
                }
                return false;
            });
            
            popupMenu.show();
        }
    }
}

