package com.example.licenta_1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.licenta_1.Classes.SavingPlan;
import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.example.licenta_1.firebase.FirebaseServiceSavingPlan;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class AddSavingsPlanActivity extends AppCompatActivity {

    private TextView savingSumTxt;
    private TextView numberOfYearsTxt;

    private Button planBasedOnSavingsBtn;
    private Button planBasedOnYearsBtn;
    private Button cancelPlanBtn;

    private FirebaseAuth firebaseAuth;
    private FirebaseServiceSavingPlan firebaseServiceSavingPlan;

    private List<Situation> situations = new ArrayList<>();
    private FirebaseServiceIncome firebaseServiceIncome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_savings_plan);

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseServiceSavingPlan = FirebaseServiceSavingPlan.getInstance();
        firebaseServiceIncome = FirebaseServiceIncome.getInstance();
        initComponents();
    }

    private void initComponents() {
        savingSumTxt=findViewById(R.id.savingSumTxt);
        numberOfYearsTxt=findViewById(R.id.numberOfYearsTxt);

        planBasedOnSavingsBtn=findViewById(R.id.planBasedOnSavingsBtn);
        planBasedOnYearsBtn=findViewById(R.id.planBasedOnYearsBtn);
        cancelPlanBtn=findViewById(R.id.cancelPlanBtn);

        cancelPlanBtn.setOnClickListener(cancelActivityEventListener());
        planBasedOnYearsBtn.setOnClickListener(addPlanYearsEventListener());
        planBasedOnSavingsBtn.setOnClickListener(addPlanSavingsEventListener());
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

    private View.OnClickListener addPlanYearsEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              if(validateBoth()){
                  firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());

              } else {
                  Toast.makeText(getApplicationContext(),
                          R.string.add_saving_plan_both_error,
                          Toast.LENGTH_LONG).show();
              }
            }
        };
    }

    private View.OnClickListener addPlanSavingsEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(validate()){
                    firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationSavingsCallback());

                } else {
                    Toast.makeText(getApplicationContext(),
                            R.string.add_saving_plan_error,
                            Toast.LENGTH_LONG).show();
                }
            }
        };
    }

    private Callback<List<Situation>> dataChangeSituationSavingsCallback() {
        return new Callback<List<Situation>>() {
            @Override
            public void runResultOnUiThread(List<Situation> result) {
                if (result != null) {
                    situations.clear();
                    situations.addAll(result);

                    float avgSavingSum=0;

                    for (Situation situation : situations){
                        if(firebaseAuth.getUid().equals(situation.getUserId())){

                            int saving = situation.getSavings();

                            avgSavingSum = avgSavingSum + saving; } }

                    int savingSum =  Integer.parseInt(savingSumTxt.getText().toString());

                    int numberOfYears = (int) (savingSum/avgSavingSum);

                    avgSavingSum = avgSavingSum/12;

                    if(numberOfYears <= 50){
                        SavingPlan savingPlan = new SavingPlan(firebaseAuth.getUid(),savingSum,numberOfYears,avgSavingSum,0,0);
                        firebaseServiceSavingPlan.upsertSavingPlan(savingPlan);
                        Toast.makeText(getApplicationContext(),
                                R.string.add_saving_plan_validation,
                                Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                        startActivity(intent);
                    } else {
                        Toast.makeText(getApplicationContext(),
                                R.string.add_saving_plan_error,
                                Toast.LENGTH_LONG).show();
                    }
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

                    float avgSavingSum=0;
                    float avgOtherExp =0;
                    float avgBasicExp=0;

                    for (Situation situation : situations){
                        if(firebaseAuth.getUid().equals(situation.getUserId())){

                            int saving = situation.getSavings();
                            int otherExpense = situation.getOtherExpenses();
                            int basciExpense = situation.getBasicExpenses();

                            avgOtherExp = avgOtherExp + otherExpense;
                            avgBasicExp = avgBasicExp + basciExpense;
                            avgSavingSum = avgSavingSum + saving; } }

                            int savingSum =  Integer.parseInt(savingSumTxt.getText().toString());
                            int numberOfYears = Integer.parseInt(numberOfYearsTxt.getText().toString());

                            float avgSumPerYear = savingSum/numberOfYears;

                            if(avgSavingSum < avgSumPerYear){
                                if(avgSavingSum + avgOtherExp >= avgSumPerYear){
                                    float difference = (avgSavingSum + avgOtherExp) - avgSumPerYear;
                                    float savedSum = (avgOtherExp - difference)/12;
                                    avgSavingSum = avgSavingSum/12 + savedSum;
                                    SavingPlan savingPlan = new SavingPlan(firebaseAuth.getUid(),savingSum,numberOfYears,avgSavingSum,0,savedSum);
                                    firebaseServiceSavingPlan.upsertSavingPlan(savingPlan);
                                    Toast.makeText(getApplicationContext(),
                                            R.string.add_saving_plan_validation,
                                            Toast.LENGTH_LONG).show();
                                    Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                                    startActivity(intent);
                                } else if(avgSavingSum + avgOtherExp + avgBasicExp>= avgSumPerYear){
                                    float savedSum = (avgSumPerYear - (avgSavingSum + avgOtherExp))/12;
                                    avgOtherExp =avgOtherExp/12;
                                    avgSavingSum = avgSavingSum/12 + avgOtherExp + savedSum;
                                    SavingPlan savingPlan = new SavingPlan(firebaseAuth.getUid(),savingSum,numberOfYears,avgSavingSum,savedSum,avgOtherExp);
                                    firebaseServiceSavingPlan.upsertSavingPlan(savingPlan);
                                    Toast.makeText(getApplicationContext(),
                                            R.string.add_saving_plan_validation,
                                            Toast.LENGTH_LONG).show();
                                    Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(getApplicationContext(),
                                            R.string.add_saving_plan_error,
                                            Toast.LENGTH_LONG).show();
                                }
                            } else {
                                avgSavingSum = avgSavingSum/12;
                                SavingPlan savingPlan = new SavingPlan(firebaseAuth.getUid(),savingSum,numberOfYears,avgSavingSum,0,0);
                                firebaseServiceSavingPlan.upsertSavingPlan(savingPlan);
                                Toast.makeText(getApplicationContext(),
                                        R.string.add_saving_plan_validation,
                                        Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                                startActivity(intent);
                            }
                }
            }
        };
    }

    private boolean validateBoth(){
        if(savingSumTxt.getText() == null || savingSumTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(numberOfYearsTxt.getText() == null || numberOfYearsTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        return true;
    }

    private boolean validate() {
        if (savingSumTxt.getText() == null || savingSumTxt.getText().toString().trim().isEmpty()) {
            return false; }
            return true;
        }
}