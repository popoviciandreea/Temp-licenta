package com.example.licenta_1.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.licenta_1.Classes.SavingPlan;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseServiceSavingPlan {

    public static final String SAVING_PLAN_TABLE_NAME = "savingPlans";

    private DatabaseReference database;

    private static FirebaseServiceSavingPlan firebaseServiceSavingPlan;

    private FirebaseServiceSavingPlan() {
        database = FirebaseDatabase.getInstance().getReference(SAVING_PLAN_TABLE_NAME);
    }

    public static FirebaseServiceSavingPlan getInstance() {
        if (firebaseServiceSavingPlan == null) {
            synchronized (FirebaseServiceSavingPlan.class) {
                if (firebaseServiceSavingPlan == null) {
                    firebaseServiceSavingPlan = new FirebaseServiceSavingPlan();
                }
            }
        }
        return firebaseServiceSavingPlan;
    }

    public void upsertSavingPlan(SavingPlan savingPlan) {
        if (savingPlan == null) {
            return;
        }
        if (savingPlan.getUserId() == null || savingPlan.getUserId().trim().isEmpty()) {
            String id = database.push().getKey();
            savingPlan.setUserId(id);
        }
        database.child(savingPlan.getUserId()).setValue(savingPlan);
    }

    public void attachDataChangeSavingPlanEventListener(final Callback<List<SavingPlan>> callback) {
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<SavingPlan> savingPlans = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    SavingPlan savingPlan = data.getValue(SavingPlan.class);
                    if (savingPlan != null) {
                        savingPlans.add(savingPlan);
                    }
                }
                callback.runResultOnUiThread(savingPlans);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.i("FirebaseService", "Data is not available");
            }
        });
    }
}
