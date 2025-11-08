package com.example.lab6_20221957.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.models.FuelRecord;
import com.example.lab6_20221957.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class FuelRecordAdapter extends RecyclerView.Adapter<FuelRecordAdapter.RecordViewHolder> {

    private List<FuelRecord> records;
    private OnRecordClickListener listener;

    public interface OnRecordClickListener {
        void onEditClick(FuelRecord record);
        void onDeleteClick(FuelRecord record);
    }

    public FuelRecordAdapter(OnRecordClickListener listener) {
        this.records = new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fuel_record, parent, false);
        return new RecordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        FuelRecord record = records.get(position);
        holder.bind(record);
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public void setRecords(List<FuelRecord> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    class RecordViewHolder extends RecyclerView.ViewHolder {
        TextView tvVehicleName, tvRecordId, tvFuelType, tvDate, tvLiters, tvMileage, tvPrice;
        ImageView ivMenu;

        public RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVehicleName = itemView.findViewById(R.id.tvVehicleName);
            tvRecordId = itemView.findViewById(R.id.tvRecordId);
            tvFuelType = itemView.findViewById(R.id.tvFuelType);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvLiters = itemView.findViewById(R.id.tvLiters);
            tvMileage = itemView.findViewById(R.id.tvMileage);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            ivMenu = itemView.findViewById(R.id.ivMenu);
        }

        public void bind(FuelRecord record) {
            tvVehicleName.setText(record.getVehicleName());
            tvRecordId.setText("ID: " + record.getId());
            tvFuelType.setText(record.getFuelType());
            tvDate.setText(DateUtils.formatDate(record.getDate()));
            tvLiters.setText(String.format("⛽ %.2f L", record.getLiters()));
            tvMileage.setText(String.format("🚗 %,d km", record.getMileage()));
            tvPrice.setText(String.format("💰 S/ %.2f", record.getTotalPrice()));

            // Color del badge según tipo de combustible
            int color = getFuelTypeColor(record.getFuelType());
            tvFuelType.setBackgroundColor(color);

            ivMenu.setOnClickListener(v -> showPopupMenu(v, record));
        }

        private int getFuelTypeColor(String fuelType) {
            switch (fuelType) {
                case "Gasolina":
                    return Color.parseColor("#FF9800");
                case "GLP":
                    return Color.parseColor("#4CAF50");
                case "GNV":
                    return Color.parseColor("#2196F3");
                default:
                    return Color.parseColor("#9E9E9E");
            }
        }

        private void showPopupMenu(View view, FuelRecord record) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.inflate(R.menu.record_menu);

            popupMenu.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_edit) {
                    if (listener != null) listener.onEditClick(record);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    if (listener != null) listener.onDeleteClick(record);
                    return true;
                }
                return false;
            });

            popupMenu.show();
        }
    }
}

