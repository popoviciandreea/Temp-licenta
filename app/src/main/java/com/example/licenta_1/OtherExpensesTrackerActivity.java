package com.example.licenta_1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.licenta_1.Classes.OtherExpense;
import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.example.licenta_1.firebase.FirebaseServiceOtherExpenses;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class OtherExpensesTrackerActivity extends AppCompatActivity {

    private TextView clothesExpensesTxt;
    private TextView travellingExpensesTxt;
    private TextView funExpensesTxt;

    private CalendarView otherExpenseCalendar;

    private Button addOtherExpensesConfirmBtn;
    private Button cancelOtherExpenseBtn;

    private List<OtherExpense> otherExpenses = new ArrayList<>();
    private List<Situation> situations = new ArrayList<>();


    private int selectedOtherExpenseIndex = -1;
    private FirebaseServiceOtherExpenses firebaseServiceOtherExpenses;
    private FirebaseServiceIncome firebaseServiceIncome;
    private FirebaseAuth firebaseAuth;

    private String date;
    private String month;
    private String year;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_expenses_tracker);

        firebaseServiceOtherExpenses = FirebaseServiceOtherExpenses .getInstance();
        firebaseServiceIncome = FirebaseServiceIncome.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        initComponents();
    }

    private void initComponents() {
        clothesExpensesTxt=findViewById(R.id.clothesExpensesTxt);
        travellingExpensesTxt=findViewById(R.id.travellingExpensesTxt);
        funExpensesTxt=findViewById(R.id.funExpensesTxt);
        otherExpenseCalendar=findViewById(R.id.otherExpenseCalendar);
        addOtherExpensesConfirmBtn=findViewById(R.id.addOtherExpensesConfirmBtn);
        cancelOtherExpenseBtn=findViewById(R.id.cancelOtherExpenseBtn);

        otherExpenseCalendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView calendarView, int i, int i1, int i2) {
                date = i + "/" + i1 + "/" + i2;
                month = String.valueOf(i1);
                year = String.valueOf(i);
            }
        });

        cancelOtherExpenseBtn.setOnClickListener(cancelActivityEventListener());
        addOtherExpensesConfirmBtn.setOnClickListener(addOtherExpEventListener());
    }

    private View.OnClickListener cancelActivityEventListener(){
        return new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                startActivity(intent);
            }
        };
    }

    private View.OnClickListener addOtherExpEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(validate()){
                    firebaseServiceOtherExpenses.attachDataChangeOtherExpenseEventListener(dataChangeOtherExpenseCallback());
                } else{
                    Toast.makeText(getApplicationContext(),
                            R.string.add_other_exp_error,
                            Toast.LENGTH_LONG).show();
                }
            }
        };
    }

    private Callback<List<OtherExpense>> dataChangeOtherExpenseCallback() {
        return new Callback<List<OtherExpense>>() {
            @Override
            public void runResultOnUiThread(List<OtherExpense> result) {
                if (result != null) {
                    otherExpenses.clear();
                    otherExpenses.addAll(result);

                    int isPresent=0;

                    for (OtherExpense otherExpense : otherExpenses){

                        String[] otherExpenseMonth;

                        otherExpenseMonth = otherExpense.getDate().split("/",3);

                        if(firebaseAuth.getUid().equals(otherExpense.getUserId()) && otherExpenseMonth[1].equals(month) && otherExpenseMonth[0].equals(year)){
                            isPresent =1;
                            Toast.makeText(getApplicationContext(),R.string.data_registered_error,Toast.LENGTH_LONG).show();
                        }
                    }

                    if(isPresent == 0){
                        int clothesExpenses = Integer.parseInt(clothesExpensesTxt.getText().toString());
                        int travellingExpenses= Integer.parseInt(travellingExpensesTxt.getText().toString());
                        int funExpenses= Integer.parseInt(funExpensesTxt.getText().toString());

                        String id = selectedOtherExpenseIndex >= 0 ? otherExpenses.get(selectedOtherExpenseIndex).getId() : null;
                        OtherExpense otherExpense = new OtherExpense(id,firebaseAuth.getUid(),clothesExpenses,travellingExpenses,funExpenses,date);
                        firebaseServiceOtherExpenses.upsertOtherExpense(otherExpense);
                        Toast.makeText(getApplicationContext(),
                                R.string.add_other_exp_validation,
                                Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                        startActivity(intent);
                        firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
                    }
                } else if (result == null) {
                    int clothesExpenses = Integer.parseInt(clothesExpensesTxt.getText().toString());
                    int travellingExpenses= Integer.parseInt(travellingExpensesTxt.getText().toString());
                    int funExpenses= Integer.parseInt(funExpensesTxt.getText().toString());

                    String id = selectedOtherExpenseIndex >= 0 ? otherExpenses.get(selectedOtherExpenseIndex).getId() : null;
                    OtherExpense otherExpense = new OtherExpense(id,firebaseAuth.getUid(),clothesExpenses,travellingExpenses,funExpenses,date);
                    firebaseServiceOtherExpenses.upsertOtherExpense(otherExpense);
                    Toast.makeText(getApplicationContext(),
                            R.string.add_other_exp_validation,
                            Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                    startActivity(intent);
                    firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
                }
            }
        };
    }

    private Callback<List<Situation>> dataChangeSituationCallback() {
        return new Callback<List<Situation>>() {
            @Override
            public void runResultOnUiThread(List<Situation> result) {
                if (result != null) {
                    situations.clear();
                    situations.addAll(result);

                    for (Situation situation : situations){

                        String[] situationMonth;

                        situationMonth = situation.getDate().split("/",3);

                        if(firebaseAuth.getUid().equals(situation.getUserId()) && situationMonth[1].equals(month)){
                            int clothesExpenses = Integer.parseInt(clothesExpensesTxt.getText().toString());
                            int travellingExpenses= Integer.parseInt(travellingExpensesTxt.getText().toString());
                            int funExpenses= Integer.parseInt(funExpensesTxt.getText().toString());

                            int total = clothesExpenses + travellingExpenses + funExpenses;
                            int savings = situation.getIncome() - total - situation.getBasicExpenses();

                            situation.setOtherExpenses(total);
                            situation.setSavings(savings);
                            firebaseServiceIncome.upsertSituation(situation);
                        }
                    }
                }
            }
        };
    }


    private boolean validate(){
        if(clothesExpensesTxt.getText() == null || clothesExpensesTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(travellingExpensesTxt.getText() == null || travellingExpensesTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(funExpensesTxt.getText() == null || funExpensesTxt.getText().toString().trim().isEmpty()){
            return false;}
        return true;
    }
}