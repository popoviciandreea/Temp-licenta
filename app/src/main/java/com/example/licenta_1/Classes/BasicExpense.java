package com.example.licenta_1.Classes;

public class BasicExpense {

    private String id;
    private String userId;
    private int foodExpense;
    private int waterExpense;
    private int cableExpense;
    private int electricityExpense;
    private int mortgageExpense;
    private int phoneExpense;
    private int transportExpense;
    private int heatingExpense;
    private String date;

    public BasicExpense() {
    }

    public BasicExpense(String id, String userId, int foodExpense, int waterExpense, int cableExpense, int electricityExpense, int mortgageExpense, int phoneExpense, int transportExpense, int heatingExpense, String date) {
        this.id = id;
        this.userId = userId;
        this.foodExpense = foodExpense;
        this.waterExpense = waterExpense;
        this.cableExpense = cableExpense;
        this.electricityExpense = electricityExpense;
        this.mortgageExpense = mortgageExpense;
        this.phoneExpense = phoneExpense;
        this.transportExpense = transportExpense;
        this.heatingExpense = heatingExpense;
        this.date = date;
    }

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

    public int getFoodExpense() {
        return foodExpense;
    }

    public void setFoodExpense(int foodExpense) {
        this.foodExpense = foodExpense;
    }

    public int getWaterExpense() {
        return waterExpense;
    }

    public void setWaterExpense(int waterExpense) {
        this.waterExpense = waterExpense;
    }

    public int getCableExpense() {
        return cableExpense;
    }

    public void setCableExpense(int cableExpense) {
        this.cableExpense = cableExpense;
    }

    public int getElectricityExpense() {
        return electricityExpense;
    }

    public void setElectricityExpense(int electricityExpense) {
        this.electricityExpense = electricityExpense;
    }

    public int getMortgageExpense() {
        return mortgageExpense;
    }

    public void setMortgageExpense(int mortgageExpense) {
        this.mortgageExpense = mortgageExpense;
    }

    public int getPhoneExpense() {
        return phoneExpense;
    }

    public void setPhoneExpense(int phoneExpense) {
        this.phoneExpense = phoneExpense;
    }

    public int getTransportExpense() {
        return transportExpense;
    }

    public void setTransportExpense(int transportExpense) {
        this.transportExpense = transportExpense;
    }

    public int getHeatingExpense() {
        return heatingExpense;
    }

    public void setHeatingExpense(int heatingExpense) {
        this.heatingExpense = heatingExpense;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}

