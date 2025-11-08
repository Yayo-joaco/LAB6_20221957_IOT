package com.example.lab6_20221957.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lab6_20221957.R;
import com.example.lab6_20221957.models.FuelRecord;
import com.example.lab6_20221957.utils.DateUtils;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummaryFragment extends Fragment {

    private BarChart barChart;
    private PieChart pieChart;
    private View emptyState;
    private View chartsContainer;

    private FirebaseFirestore db;
    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        initViews(view);
        loadData();
    }

    private void initViews(View view) {
        barChart = view.findViewById(R.id.barChart);
        pieChart = view.findViewById(R.id.pieChart);
        emptyState = view.findViewById(R.id.emptyState);
        chartsContainer = view.findViewById(R.id.chartsContainer);
    }

    private void loadData() {
        db.collection("fuel_records")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<FuelRecord> records = new ArrayList<>();
                    
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        FuelRecord record = doc.toObject(FuelRecord.class);
                        if (record != null) {
                            records.add(record);
                        }
                    }

                    if (records.isEmpty()) {
                        showEmptyState();
                    } else {
                        showCharts();
                        setupBarChart(records);
                        setupPieChart(records);
                    }
                });
    }

    private void showEmptyState() {
        emptyState.setVisibility(View.VISIBLE);
        chartsContainer.setVisibility(View.GONE);
    }

    private void showCharts() {
        emptyState.setVisibility(View.GONE);
        chartsContainer.setVisibility(View.VISIBLE);
    }

    private void setupBarChart(List<FuelRecord> records) {
        // Agrupar litros por mes
        Map<String, Float> monthlyLiters = new HashMap<>();
        
        for (FuelRecord record : records) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(record.getDate());
            
            String monthKey = DateUtils.formatMonthShort(record.getDate());
            float currentLiters = monthlyLiters.getOrDefault(monthKey, 0f);
            monthlyLiters.put(monthKey, currentLiters + (float) record.getLiters());
        }

        // Crear entradas para el gráfico
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        
        for (Map.Entry<String, Float> entry : monthlyLiters.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        // Configurar dataset
        BarDataSet dataSet = new BarDataSet(entries, "Litros");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.BLACK);
        
        // Formatear valores
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.1f L", value);
            }
        });

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.8f);

        // Configurar gráfico
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setFitBars(true);
        barChart.animateY(1000);

        // Configurar eje X
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setDrawGridLines(false);

        // Configurar eje Y
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getAxisRight().setEnabled(false);

        // Configurar leyenda
        Legend legend = barChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        legend.setTextSize(12f);

        barChart.invalidate();
    }

    private void setupPieChart(List<FuelRecord> records) {
        // Agrupar litros por tipo de combustible
        Map<String, Float> fuelTypeLiters = new HashMap<>();
        
        for (FuelRecord record : records) {
            String fuelType = record.getFuelType();
            float currentLiters = fuelTypeLiters.getOrDefault(fuelType, 0f);
            fuelTypeLiters.put(fuelType, currentLiters + (float) record.getLiters());
        }

        // Crear entradas para el gráfico
        List<PieEntry> entries = new ArrayList<>();
        
        for (Map.Entry<String, Float> entry : fuelTypeLiters.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        // Configurar dataset
        PieDataSet dataSet = new PieDataSet(entries, "Tipo de Combustible");
        
        // Colores personalizados por tipo
        List<Integer> colors = new ArrayList<>();
        for (PieEntry entry : entries) {
            switch (entry.getLabel()) {
                case "Gasolina":
                    colors.add(Color.parseColor("#FF9800"));
                    break;
                case "GLP":
                    colors.add(Color.parseColor("#4CAF50"));
                    break;
                case "GNV":
                    colors.add(Color.parseColor("#2196F3"));
                    break;
                default:
                    colors.add(Color.GRAY);
            }
        }
        dataSet.setColors(colors);
        
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);
        
        // Formatear valores
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.1f L", value);
            }
        });

        PieData data = new PieData(dataSet);

        // Configurar gráfico
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Consumo\npor Tipo");
        pieChart.setCenterTextSize(14f);
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.animateY(1000);

        // Configurar leyenda
        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(12f);

        pieChart.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
}

