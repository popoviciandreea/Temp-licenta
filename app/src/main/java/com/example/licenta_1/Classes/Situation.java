package com.example.licenta_1.Classes;

public class Situation {
    private String id;
    private String userId;
    private int income;
    private int basicExpenses;
    private int otherExpenses;
    private int savings;
    private String date;

    public Situation() {
    }

    public Situation(String id, String userId, int income, int basicExpenses,int otherExpenses, int savings, String date) {
        this.id=id;
        this.userId = userId;
        this.income = income;
        this.basicExpenses = basicExpenses;
        this.otherExpenses = otherExpenses;
        this.savings = savings;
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

    public int getIncome() {
        return income;
    }

    public void setIncome(int income) {
        this.income = income;
    }

    public int getBasicExpenses() {
        return basicExpenses;
    }

    public void setBasicExpenses(int basicExpenses) {
        this.basicExpenses = basicExpenses;
    }

    public int getSavings() {
        return savings;
    }

    public void setSavings(int savings) {
        this.savings = savings;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getOtherExpenses() {
        return otherExpenses;
    }

    public void setOtherExpenses(int otherExpenses) {
        this.otherExpenses = otherExpenses;
    }
}
