package com.example.lab6_20221957.models;

import java.util.Date;

public class Vehicle {
    private String id;
    private String userId;
    private String nickname;
    private String licensePlate;
    private String brandModel;
    private int year;
    private Date lastTechnicalReview;
    private long createdAt;

    public Vehicle() {
        // Constructor vacío requerido para Firestore
    }

    public Vehicle(String id, String userId, String nickname, String licensePlate, 
                   String brandModel, int year, Date lastTechnicalReview) {
        this.id = id;
        this.userId = userId;
        this.nickname = nickname;
        this.licensePlate = licensePlate;
        this.brandModel = brandModel;
        this.year = year;
        this.lastTechnicalReview = lastTechnicalReview;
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

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getBrandModel() {
        return brandModel;
    }

    public void setBrandModel(String brandModel) {
        this.brandModel = brandModel;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public Date getLastTechnicalReview() {
        return lastTechnicalReview;
    }

    public void setLastTechnicalReview(Date lastTechnicalReview) {
        this.lastTechnicalReview = lastTechnicalReview;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return nickname + " (" + licensePlate + ")";
    }
}

