package com.example.licenta_1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class MortgageCalculatorActivity extends AppCompatActivity {

    private TextView mortgageSumTxt;
    private TextView interestRateTxt;
    private TextView mortgageYearsTxt;
    private TextView mortgageOutputTxt;

    private Button calculateBtn;
    private Button goBackMortgageBtn;

    private ImageView approvingIcon;

    private FirebaseAuth firebaseAuth;
    private FirebaseServiceIncome firebaseServiceIncome;

    private List<Situation> situations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage_calculator);
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseServiceIncome = FirebaseServiceIncome.getInstance();
        initComponents();
    }

    private void initComponents() {
        mortgageSumTxt=findViewById(R.id.mortgageSumTxt);
        interestRateTxt=findViewById(R.id.interestRateTxt);
        mortgageYearsTxt=findViewById(R.id.mortgageYearsTxt);
        mortgageOutputTxt=findViewById(R.id.mortgageOutputTxt);

        calculateBtn=findViewById(R.id.calculateBtn);
        goBackMortgageBtn=findViewById(R.id.goBackMortgageBtn);

        approvingIcon=findViewById(R.id.approvingIcon);

        calculateBtn.setOnClickListener(calculateMortgageEventListener());
        goBackMortgageBtn.setOnClickListener(cancelActivityEventListener());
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

    private View.OnClickListener calculateMortgageEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validate()) {
                  firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
                } else {
                    Toast.makeText(getApplicationContext(),"Error. You either missed completing all fields or introduced wrong data. Hint: Interest rate can't be bigger than 10%.",Toast.LENGTH_LONG).show();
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

                    float mortgageSum = Float.parseFloat(mortgageSumTxt.getText().toString());
                    float interestRate = Float.parseFloat(interestRateTxt.getText().toString())/12;
                    float mortgageYears = Float.parseFloat(mortgageYearsTxt.getText().toString()) * 12;

                    double monthlyRate = (mortgageSum * ((interestRate * Math.pow((1 + interestRate), mortgageYears)) / (Math.pow((1 + interestRate), mortgageYears) - 1)))/100;

                    monthlyRate = Integer.valueOf((int) monthlyRate);
                    mortgageOutputTxt.setText("The monthly rate that you have to pay is " + monthlyRate + " RON.");

                    float avgSavings = 0;
                    for (Situation situation : situations){
                        if(situation.getUserId().equals(firebaseAuth.getUid())){
                            avgSavings = avgSavings + situation.getSavings();
                        }

                        if(avgSavings != 0){

                            avgSavings = avgSavings/12;

                            if(avgSavings < monthlyRate){
                                mortgageOutputTxt.setBackgroundColor(getBaseContext().getResources().getColor(android.R.color.holo_red_light));
                                approvingIcon.setBackground(getBaseContext().getResources().getDrawable(R.drawable.thumbsdown_icon));
                            } else {
                                mortgageOutputTxt.setBackgroundColor(getBaseContext().getResources().getColor(android.R.color.holo_green_light));
                                approvingIcon.setBackground(getBaseContext().getResources().getDrawable(R.drawable.thumbsup_icon));
                            }} else {
                            Toast.makeText(getApplicationContext(),R.string.no_data_inserted_mortgage_error, Toast.LENGTH_LONG).show();
                        }
                    }} else if(result == null){
                    Toast.makeText(getApplicationContext(),R.string.no_data_inserted_mortgage_error, Toast.LENGTH_LONG).show();
                }
            }
        };
    }

    private boolean validate() {
        if (mortgageSumTxt.getText() == null || mortgageSumTxt.getText().toString().trim().isEmpty()) {
            return false; }
        if (interestRateTxt.getText() == null || interestRateTxt.getText().toString().trim().isEmpty() || Integer.valueOf(interestRateTxt.getText().toString())>10) {
            return false; }
        if (mortgageYearsTxt.getText() == null || mortgageYearsTxt.getText().toString().trim().isEmpty() || Integer.valueOf(mortgageYearsTxt.getText().toString())>30) {
            return false; }
        return true;
    }
}