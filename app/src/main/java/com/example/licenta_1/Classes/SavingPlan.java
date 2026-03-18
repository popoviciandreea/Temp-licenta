package com.example.licenta_1.Classes;

public class SavingPlan {

    private String userId;
    private int savingSum;
    private int years;
    private float avgPerMonth;
    private float reduceBasicExp;
    private float reduceOtherExp;

    public SavingPlan() {
    }

    public SavingPlan(String userId, int savingSum, int years, float avgPerMonth, float reduceBasicExp, float reduceOtherExp) {
        this.userId = userId;
        this.savingSum = savingSum;
        this.years = years;
        this.avgPerMonth = avgPerMonth;
        this.reduceBasicExp = reduceBasicExp;
        this.reduceOtherExp = reduceOtherExp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getSavingSum() {
        return savingSum;
    }

    public void setSavingSum(int savingSum) {
        this.savingSum = savingSum;
    }

    public int getYears() {
        return years;
    }

    public void setYears(int years) {
        this.years = years;
    }

    public float getAvgPerMonth() {
        return avgPerMonth;
    }

    public void setAvgPerMonth(int avgPerMonth) {
        this.avgPerMonth = avgPerMonth;
    }

    public float getReduceBasicExp() {
        return reduceBasicExp;
    }

    public void setReduceBasicExp(int reduceBasicExp) {
        this.reduceBasicExp = reduceBasicExp;
    }

    public float getReduceOtherExp() {
        return reduceOtherExp;
    }

    public void setReduceOtherExp(int reduceOtherExp) {
        this.reduceOtherExp = reduceOtherExp;
    }
}
