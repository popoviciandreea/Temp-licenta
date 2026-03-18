package com.example.licenta_1.firebase;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.licenta_1.Classes.BasicExpense;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseServiceBasicExpense {
    public static final String BASIC_EXPENSE_TABLE_NAME = "basicExpenses";

    private DatabaseReference database;

    private static FirebaseServiceBasicExpense firebaseServiceBasicExpense;

    private FirebaseServiceBasicExpense(){
        database = FirebaseDatabase.getInstance().getReference(BASIC_EXPENSE_TABLE_NAME);
    }

    public static FirebaseServiceBasicExpense getInstance() {
        if (firebaseServiceBasicExpense == null) {
            synchronized (FirebaseService.class) {
                if (firebaseServiceBasicExpense == null) {
                    firebaseServiceBasicExpense = new FirebaseServiceBasicExpense();
                }
            }
        }
        return firebaseServiceBasicExpense;
    }

    public void upsertBasicExpense(BasicExpense basicExpense) {
        if (basicExpense == null) {
            return;
        }
        if (basicExpense.getId() == null || basicExpense.getId().trim().isEmpty()) {
            String id = database.push().getKey();
            basicExpense.setId(id);
        }
        database.child(basicExpense.getId()).setValue(basicExpense);
    }

    public void attachDataChangeBasicExpenseEventListener(final Callback<List<BasicExpense>> callback) {
        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<BasicExpense> basicExpenses = new ArrayList<>();
                for (DataSnapshot data : snapshot.getChildren()) {
                    BasicExpense basicExpense = data.getValue(BasicExpense.class);
                    if (basicExpense != null) {
                        basicExpenses.add(basicExpense);
                    }
                }
                callback.runResultOnUiThread(basicExpenses);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.i("FirebaseService", "Data is not available");
            }
        });
    }
}
