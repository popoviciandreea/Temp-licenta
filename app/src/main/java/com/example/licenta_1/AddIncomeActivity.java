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

import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class AddIncomeActivity extends AppCompatActivity {

    private TextView addIncomeTxt;
    private CalendarView addIncomeCalendar;
    private Button addIncomeConfirmBtn;
    private Button cancelIncomeBtn;

    private List<Situation> situations = new ArrayList<>();

    private int selectedSituationIndex = -1;

    private FirebaseServiceIncome firebaseServiceIncome;
    private FirebaseAuth firebaseAuth;

    private String date;
    private String month;
    private String year;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        firebaseServiceIncome = FirebaseServiceIncome.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        initComponents();
    }

    private void initComponents() {
        addIncomeTxt=findViewById(R.id.addIncomeTxt);
        addIncomeCalendar=findViewById(R.id.addIncomeCalendar);
        addIncomeConfirmBtn=findViewById(R.id.addIncomeConfirmBtn);
        cancelIncomeBtn=findViewById(R.id.cancelPlanBtn);

        addIncomeCalendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView calendarView, int i, int i1, int i2) {
                date = i + "/" + i1 + "/" + i2;
                month = String.valueOf(i1);
                year = String.valueOf(i);
            }
        });

        cancelIncomeBtn.setOnClickListener(cancelActivityEventListener());
        addIncomeConfirmBtn.setOnClickListener(addIncomeEventListener());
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

    private View.OnClickListener addIncomeEventListener(){
        return new View.OnClickListener() {

            @Override
            public void onClick(View view) {
              if (validate()){
                  firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
              } else {
                  Toast.makeText(getApplicationContext(),
                          R.string.add_income_error,
                          Toast.LENGTH_LONG).show();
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

                    int isPresent=0;

                    for (Situation situation : situations){

                        String[] situationMonth;

                        situationMonth = situation.getDate().split("/",3);

                        if(firebaseAuth.getUid().equals(situation.getUserId()) && situationMonth[1].equals(month) && situationMonth[0].equals(year)){
                            isPresent =1;
                            Toast.makeText(getApplicationContext(),R.string.data_registered_error,Toast.LENGTH_LONG).show();
                        }
                    }

                    if(isPresent == 0){
                        int income = Integer.parseInt(addIncomeTxt.getText().toString());
                        String id = selectedSituationIndex >= 0 ? situations.get(selectedSituationIndex).getId() : null;
                        Situation situation = new Situation(id,firebaseAuth.getUid(),income,0,0,0,date);
                        firebaseServiceIncome.upsertSituation(situation);
                        Toast.makeText(getApplicationContext(),
                                R.string.add_income_validation,
                                Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                        startActivity(intent);
                    }
                } else if (result == null) {
                    int income = Integer.parseInt(addIncomeTxt.getText().toString());
                    String id = selectedSituationIndex >= 0 ? situations.get(selectedSituationIndex).getId() : null;
                    Situation situation = new Situation(id,firebaseAuth.getUid(),income,0,0,0,date);
                    firebaseServiceIncome.upsertSituation(situation);
                    Toast.makeText(getApplicationContext(),
                            R.string.add_income_validation,
                            Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                    startActivity(intent);
                }
            }
        };
    }

    private boolean validate(){
        if(addIncomeTxt.getText() == null || addIncomeTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        return true;
    }

}