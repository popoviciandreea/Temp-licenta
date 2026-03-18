package com.example.licenta_1.Classes;

public class OtherExpense {
    private String id;
    private String userId;
    private int clothesExpense;
    private int travellingExpense;
    private int funExpense;
    private String date;

    public OtherExpense() {
    }

    public OtherExpense(String id, String userId, int clothesExpense, int travellingExpense, int funExpense, String date) {
        this.id = id;
        this.userId = userId;
        this.clothesExpense = clothesExpense;
        this.travellingExpense = travellingExpense;
        this.funExpense = funExpense;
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

    public int getClothesExpense() {
        return clothesExpense;
    }

    public void setClothesExpense(int clothesExpense) {
        this.clothesExpense = clothesExpense;
    }

    public int getTravellingExpense() {
        return travellingExpense;
    }

    public void setTravellingExpense(int travellingExpense) {
        this.travellingExpense = travellingExpense;
    }

    public int getFunExpense() {
        return funExpense;
    }

    public void setFunExpense(int funExpense) {
        this.funExpense = funExpense;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
