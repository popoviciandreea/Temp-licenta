package com.example.licenta_1.Classes;

public class InvestmentPlan {
    private String userId;
    private float stocksInvested;
    private float bondsInvested;
    private float realEstateInvested;


    public InvestmentPlan() {
    }

    public InvestmentPlan(String userId, float stocksInvested, float bondsInvested, float realEstateInvested) {
        this.userId = userId;
        this.stocksInvested = stocksInvested;
        this.bondsInvested = bondsInvested;
        this.realEstateInvested = realEstateInvested;

    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public float getStocksInvested() {
        return stocksInvested;
    }

    public void setStocksInvested(float stocksInvested) {
        this.stocksInvested = stocksInvested;
    }

    public float getBondsInvested() {
        return bondsInvested;
    }

    public void setBondsInvested(float bondsInvested) {
        this.bondsInvested = bondsInvested;
    }

    public float getRealEstateInvested() {
        return realEstateInvested;
    }

    public void setRealEstateInvested(float realEstateInvested) {
        this.realEstateInvested = realEstateInvested;
    }
}
