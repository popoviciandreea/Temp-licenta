package com.example.licenta_1.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.licenta_1.Classes.OtherExpense;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseServiceOtherExpenses {
    public static final String OTHER_EXPENSE_TABLE_NAME = "otherExpenses";

    private DatabaseReference database;

    private static FirebaseServiceOtherExpenses firebaseServiceOtherExpenses;

    private FirebaseServiceOtherExpenses(){
        database = FirebaseDatabase.getInstance().getReference(OTHER_EXPENSE_TABLE_NAME);
    }

    public static FirebaseServiceOtherExpenses getInstance() {
        if (firebaseServiceOtherExpenses == null) {
            synchronized (FirebaseService.class) {
                if (firebaseServiceOtherExpenses == null) {
                    firebaseServiceOtherExpenses = new FirebaseServiceOtherExpenses();
                }
            }
        }
        return firebaseServiceOtherExpenses;
    }

    public void upsertOtherExpense(OtherExpense otherExpense) {
        if (otherExpense == null) {
            return;
        }
        if (otherExpense.getId() == null || otherExpense.getId().trim().isEmpty()) {
            String id = database.push().getKey();
            otherExpense.setId(id);
        }
        database.child(otherExpense.getId()).setValue(otherExpense);
    }

    public void attachDataChangeOtherExpenseEventListener(final Callback<List<OtherExpense>> callback) {
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<OtherExpense> otherExpenses = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    OtherExpense otherExpense = data.getValue(OtherExpense.class);
                    if (otherExpense != null) {
                        otherExpenses.add(otherExpense);
                    }
                }
                callback.runResultOnUiThread(otherExpenses);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.i("FirebaseService", "Data is not available");
            }
        });
    }
}
