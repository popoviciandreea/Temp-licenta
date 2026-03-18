package com.example.licenta_1;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.licenta_1.Classes.InvestmentPlan;
import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.example.licenta_1.firebase.FirebaseServiceInvestmentPlan;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class InvestmentPlanActivity extends AppCompatActivity {

    private TextView savingsOutputTxt;
    private TextView stocksOutputTxt;
    private TextView bondsOutputTxt;
    private TextView realEstateOutputTxt;
    private TextView profitOutputTxt;

    private Button stocksBtn;
    private Button bondsBtn;
    private Button realEstateBtn;
    private Button goBackInvestmentBtn;

    private List<Situation> situations = new ArrayList<>();
    private List<InvestmentPlan> investmentPlans = new ArrayList<>();

    private FirebaseServiceIncome firebaseServiceIncome;
    private FirebaseServiceInvestmentPlan firebaseServiceInvestmentPlan;
    private FirebaseAuth firebaseAuth;

    private Dialog dialog;
    private TextView addSumTxt;
    private TextView addReturnRateTxt;
    private Button investmentDialogOkBtn;
    private float investedSum;
    private float returnRate;

    private int isVisited ;
    private int savings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_investment_plan);
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseServiceIncome=FirebaseServiceIncome.getInstance();
        firebaseServiceInvestmentPlan=FirebaseServiceInvestmentPlan.getInstance();
        initComponents();
        firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
        firebaseServiceInvestmentPlan.attachDataChangeInvestmentPlanEventListener(dataChangeInvestmentPlanCallback());

        dialog = new Dialog(this);
    }

    private void initComponents() {
        savingsOutputTxt=findViewById(R.id.savingsOutputTxt);
        stocksOutputTxt=findViewById(R.id.stocksOutputTxt);
        bondsOutputTxt=findViewById(R.id.bondsOutputTxt);
        realEstateOutputTxt=findViewById(R.id.realEstateOutputTxt);
        profitOutputTxt=findViewById(R.id.profitOutputTxt);

        stocksBtn=findViewById(R.id.stocksBtn);
        bondsBtn=findViewById(R.id.bondsBtn);
        realEstateBtn=findViewById(R.id.realEstateBtn);
        goBackInvestmentBtn=findViewById(R.id.faqGoBackBtn);

        stocksBtn.setOnClickListener(addStockInvestmentEventListener());
        bondsBtn.setOnClickListener(addBondInvestmentEventListener());
        realEstateBtn.setOnClickListener(addRealEstateInvestmentEventListener());
        goBackInvestmentBtn.setOnClickListener(cancelActivityEventListener());
    }

    private Callback<List<Situation>> dataChangeSituationCallback() {
        return new Callback<List<Situation>>() {
            @Override
            public void runResultOnUiThread(List<Situation> result) {
                if (result != null) {
                    situations.clear();
                    situations.addAll(result);

                    for (Situation situation : situations){
                        if(firebaseAuth.getUid().equals(situation.getUserId())){
                            savingsOutputTxt.setText(String.valueOf(situation.getSavings()));
                            savings = situation.getSavings();
                        }
                    }
                }
            }
        };
    }

    private View.OnClickListener addStockInvestmentEventListener(){
        return  new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.setContentView(R.layout.layout_investments_dialog);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
                addSumTxt=dialog.findViewById(R.id.addSumTxt);
                addReturnRateTxt=dialog.findViewById(R.id.addReturnRateTxt);
                investmentDialogOkBtn = dialog.findViewById(R.id.investmentDialogOkBtn);

                investmentDialogOkBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(validate()) {
                        investedSum = Float.parseFloat(addSumTxt.getText().toString());
                        returnRate = Float.parseFloat(addReturnRateTxt.getText().toString());
                        firebaseServiceInvestmentPlan.attachDataChangeInvestmentPlanEventListener(dataChangeInvestmentStocksCallback());
                        if(isVisited == 0){
                            float sumInvested = investedSum * returnRate;
                            float profit = sumInvested;

                            InvestmentPlan investmentPlan = new InvestmentPlan(firebaseAuth.getUid(),sumInvested,0,0);
                            firebaseServiceInvestmentPlan.upsertInvestmentPlan(investmentPlan);
                        }
                        dialog.dismiss(); }
                    }
                });

            }
        };
    }

    private View.OnClickListener addBondInvestmentEventListener(){
        return  new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.setContentView(R.layout.layout_investments_dialog);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
                addSumTxt=dialog.findViewById(R.id.addSumTxt);
                addReturnRateTxt=dialog.findViewById(R.id.addReturnRateTxt);
                investmentDialogOkBtn = dialog.findViewById(R.id.investmentDialogOkBtn);

                investmentDialogOkBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                       if(validate()) {
                        investedSum = Float.parseFloat(addSumTxt.getText().toString());
                        returnRate = Float.parseFloat(addReturnRateTxt.getText().toString());
                        firebaseServiceInvestmentPlan.attachDataChangeInvestmentPlanEventListener(dataChangeInvestmentBondsCallback());
                        if(isVisited == 0){
                            float sumInvested = investedSum * returnRate;
                            float profit = sumInvested;

                            InvestmentPlan investmentPlan = new InvestmentPlan(firebaseAuth.getUid(),0,sumInvested,0);
                            firebaseServiceInvestmentPlan.upsertInvestmentPlan(investmentPlan);
                        }
                        dialog.dismiss(); }
                    }
                });

            }
        };
    }

    private View.OnClickListener addRealEstateInvestmentEventListener(){
        return  new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.setContentView(R.layout.layout_investments_dialog);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
                addSumTxt=dialog.findViewById(R.id.addSumTxt);
                addReturnRateTxt=dialog.findViewById(R.id.addReturnRateTxt);
                investmentDialogOkBtn = dialog.findViewById(R.id.investmentDialogOkBtn);

                investmentDialogOkBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                       if (validate()) {
                    investedSum = Float.parseFloat(addSumTxt.getText().toString());
                        returnRate = Float.parseFloat(addReturnRateTxt.getText().toString());
                        firebaseServiceInvestmentPlan.attachDataChangeInvestmentPlanEventListener(dataChangeInvestmentRealEstateCallback());
                        if(isVisited == 0){
                            float sumInvested = investedSum * returnRate;
                            float profit = sumInvested;

                            InvestmentPlan investmentPlan = new InvestmentPlan(firebaseAuth.getUid(),0,0,sumInvested);
                            firebaseServiceInvestmentPlan.upsertInvestmentPlan(investmentPlan);
                        }
                        dialog.dismiss(); }
                    }
                });

            }
        };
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

    private Callback<List<InvestmentPlan>> dataChangeInvestmentPlanCallback() {
        return new Callback<List<InvestmentPlan>>() {
            @Override
            public void runResultOnUiThread(List<InvestmentPlan> result) {

                if (result != null) {
                    investmentPlans.clear();
                    investmentPlans.addAll(result);

                    float profit=0;

                    for (InvestmentPlan investmentPlan : investmentPlans){
                        if(firebaseAuth.getUid().equals(investmentPlan.getUserId())){
                            if(investmentPlan.getStocksInvested() != 0){
                                stocksOutputTxt.setText("You have a total profit of " + investmentPlan.getStocksInvested() + " in stocks");
                                profit = profit +investmentPlan.getStocksInvested();
                            }
                            if(investmentPlan.getBondsInvested() != 0){
                                bondsOutputTxt.setText("You have a total profit of " + investmentPlan.getBondsInvested() + " in bonds");
                                profit = profit +investmentPlan.getBondsInvested();
                            }
                            if(investmentPlan.getRealEstateInvested() != 0){
                                realEstateOutputTxt.setText("You have a total profit of " + investmentPlan.getRealEstateInvested() + " in real estate");
                                profit = profit +investmentPlan.getRealEstateInvested();
                            }
                           if(profit != 0) {
                               profitOutputTxt.setText("Your total profit is " + profit);
                           }
                        }
                    }
                }
            }
        };
    }

    private Callback<List<InvestmentPlan>> dataChangeInvestmentStocksCallback() {
        return new Callback<List<InvestmentPlan>>() {
            @Override
            public void runResultOnUiThread(List<InvestmentPlan> result) {

                float sumInvested = 0;
                float profit =0;
                isVisited =0;

                if (result != null) {
                    investmentPlans.clear();
                    investmentPlans.addAll(result);

                    isVisited =1;

                    for (InvestmentPlan investmentPlan : investmentPlans){
                        if(firebaseAuth.getUid().equals(investmentPlan.getUserId())){
                            sumInvested = investedSum * returnRate;
                          //  profit = investmentPlan.getProfit() + sumInvested;
                            investmentPlan.setStocksInvested(sumInvested);
                           // investmentPlan.setProfit(profit);
                            firebaseServiceInvestmentPlan.upsertInvestmentPlan(investmentPlan);
                        }
                    }
                }
            }
        };
    }

    private Callback<List<InvestmentPlan>> dataChangeInvestmentBondsCallback() {
        return new Callback<List<InvestmentPlan>>() {
            @Override
            public void runResultOnUiThread(List<InvestmentPlan> result) {

                float sumInvested = 0;
                float profit =0;
                isVisited=0;

                if (result != null) {
                    investmentPlans.clear();
                    investmentPlans.addAll(result);

                    isVisited =1;

                    for (InvestmentPlan investmentPlan : investmentPlans){
                        if(firebaseAuth.getUid().equals(investmentPlan.getUserId())){
                            sumInvested = investedSum * returnRate;
                            //  profit = investmentPlan.getProfit() + sumInvested;
                            investmentPlan.setBondsInvested(sumInvested);
                            // investmentPlan.setProfit(profit);
                            firebaseServiceInvestmentPlan.upsertInvestmentPlan(investmentPlan);
                        }
                    }
                }
            }
        };
    }

    private Callback<List<InvestmentPlan>> dataChangeInvestmentRealEstateCallback() {
        return new Callback<List<InvestmentPlan>>() {
            @Override
            public void runResultOnUiThread(List<InvestmentPlan> result) {

                float sumInvested = 0;
                float profit =0;
                isVisited=0;

                if (result != null) {
                    investmentPlans.clear();
                    investmentPlans.addAll(result);

                    isVisited =1;

                    for (InvestmentPlan investmentPlan : investmentPlans){
                        if(firebaseAuth.getUid().equals(investmentPlan.getUserId())){
                            sumInvested = investedSum * returnRate;
                            //  profit = investmentPlan.getProfit() + sumInvested;
                            investmentPlan.setRealEstateInvested(sumInvested);
                            // investmentPlan.setProfit(profit);
                            firebaseServiceInvestmentPlan.upsertInvestmentPlan(investmentPlan);
                        }
                    }
                }
            }
        };
    }

    private boolean validate(){
        if(addSumTxt.getText() == null || addSumTxt.getText().toString().trim().isEmpty() || Integer.parseInt(addSumTxt.getText().toString()) > savings){
            Toast.makeText(getApplicationContext(), "Invalid Data.", Toast.LENGTH_LONG).show();
            return false;
        }
        if(addReturnRateTxt.getText() == null || addReturnRateTxt.getText().toString().trim().isEmpty()){
            Toast.makeText(getApplicationContext(), "Invalid Data.", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
}