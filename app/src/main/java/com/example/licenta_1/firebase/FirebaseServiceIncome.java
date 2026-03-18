package com.example.licenta_1.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.licenta_1.Classes.Situation;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseServiceIncome {
    public static final String SITUATION_TABLE_NAME = "situations";

    private DatabaseReference database;

    private static FirebaseServiceIncome firebaseServiceIncome;

    private FirebaseServiceIncome(){
        database = FirebaseDatabase.getInstance().getReference(SITUATION_TABLE_NAME);
    }

    public static FirebaseServiceIncome getInstance() {
        if (firebaseServiceIncome == null) {
            synchronized (FirebaseService.class) {
                if (firebaseServiceIncome == null) {
                    firebaseServiceIncome = new FirebaseServiceIncome();
                }
            }
        }
        return firebaseServiceIncome;
    }

    public void upsertSituation(Situation situation) {
        if (situation == null) {
            return;
        }
        if (situation.getId() == null || situation.getId().trim().isEmpty()) {
            String id = database.push().getKey();
            situation.setId(id);
        }
        database.child(situation.getId()).setValue(situation);
    }

    public void attachDataChangeSituationEventListener(final Callback<List<Situation>> callback) {
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Situation> situations = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Situation situation = data.getValue(Situation.class);
                    if (situation != null) {
                        situations.add(situation);
                    }
                }
                callback.runResultOnUiThread(situations);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.i("FirebaseService", "Data is not available");
            }
        });
    }
}
