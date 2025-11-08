package com.example.lab6_20221957.models;

import java.util.Date;

public class FuelRecord {
    private String id;
    private String userId;
    private String vehicleId;
    private String vehicleName; // Para mostrar en listas
    private Date date;
    private double liters;
    private int mileage;
    private double totalPrice;
    private String fuelType; // Gasolina, GLP, GNV
    private long createdAt;

    public FuelRecord() {
        // Constructor vacío requerido para Firestore
    }

    public FuelRecord(String id, String userId, String vehicleId, String vehicleName,
                      Date date, double liters, int mileage, double totalPrice, String fuelType) {
        this.id = id;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.vehicleName = vehicleName;
        this.date = date;
        this.liters = liters;
        this.mileage = mileage;
        this.totalPrice = totalPrice;
        this.fuelType = fuelType;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public void setVehicleName(String vehicleName) {
        this.vehicleName = vehicleName;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public double getLiters() {
        return liters;
    }

    public void setLiters(double liters) {
        this.liters = liters;
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}

