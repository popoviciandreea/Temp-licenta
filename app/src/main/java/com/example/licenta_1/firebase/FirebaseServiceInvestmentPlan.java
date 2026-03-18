package com.example.licenta_1.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.licenta_1.Classes.InvestmentPlan;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseServiceInvestmentPlan {
    public static final String INVESTMENT_PLAN_TABLE_NAME = "investmentPlans";

    private DatabaseReference database;

    private static FirebaseServiceInvestmentPlan firebaseServiceInvestmentPlan;

    private FirebaseServiceInvestmentPlan(){
        database = FirebaseDatabase.getInstance().getReference(INVESTMENT_PLAN_TABLE_NAME);
    }

    public static FirebaseServiceInvestmentPlan getInstance() {
        if (firebaseServiceInvestmentPlan == null) {
            synchronized (FirebaseService.class) {
                if (firebaseServiceInvestmentPlan == null) {
                    firebaseServiceInvestmentPlan = new FirebaseServiceInvestmentPlan();
                }
            }
        }
        return firebaseServiceInvestmentPlan;
    }

    public void upsertInvestmentPlan(InvestmentPlan investmentPlan) {
        if (investmentPlan == null) {
            return;
        }
        if (investmentPlan.getUserId() == null || investmentPlan.getUserId().trim().isEmpty()) {
            String id = database.push().getKey();
            investmentPlan.setUserId(id);
        }
        database.child(investmentPlan.getUserId()).setValue(investmentPlan);
    }

    public void attachDataChangeInvestmentPlanEventListener(final Callback<List<InvestmentPlan>> callback) {
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<InvestmentPlan> investmentPlans = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    InvestmentPlan investmentPlan = data.getValue(InvestmentPlan.class);
                    if (investmentPlan != null) {
                        investmentPlans.add(investmentPlan);
                    }
                }
                callback.runResultOnUiThread(investmentPlans);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.i("FirebaseService", "Data is not available");
            }
        });
    }
}
