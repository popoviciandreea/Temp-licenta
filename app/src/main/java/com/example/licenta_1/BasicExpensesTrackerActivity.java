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

import com.example.licenta_1.Classes.BasicExpense;
import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceBasicExpense;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class BasicExpensesTrackerActivity extends AppCompatActivity {

    private TextView foodExpenseTxt;
    private TextView waterExpenseTxt;
    private TextView cableExpenseTxt;
    private TextView electricityExpenseTxt;
    private TextView mortgageExpenseTxt;
    private TextView phoneExpenseTxt;
    private TextView transportExpenseTxt;
    private TextView heatingExpenseTxt;

    private CalendarView basicExpenseCalendar;

    private Button addBasicExpenseConfirmBtn;
    private Button cancelBasicExpBtn;

    private List<Situation> situations = new ArrayList<>();
    private List<BasicExpense> basicExpenses = new ArrayList<>();

    private int selectedBasicExpenseIndex = -1;
    private FirebaseServiceBasicExpense firebaseServiceBasicExpense;
    private FirebaseServiceIncome firebaseServiceIncome;
    private FirebaseAuth firebaseAuth;

    private String date;
    private String month;
    private String year;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basic_expenses_tracker);

        firebaseServiceBasicExpense = FirebaseServiceBasicExpense.getInstance();
        firebaseServiceIncome = FirebaseServiceIncome.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        initComponents();
    }

    private void initComponents() {
        foodExpenseTxt=findViewById(R.id.foodExpenseTxt);
        waterExpenseTxt=findViewById(R.id.waterExpenseTxt);
        cableExpenseTxt=findViewById(R.id.cableExpenseTxt);
        electricityExpenseTxt=findViewById(R.id.electricityExpenseTxt);
        mortgageExpenseTxt=findViewById(R.id.mortgageExpenseTxt);
        phoneExpenseTxt=findViewById(R.id.phoneExpenseTxt);
        transportExpenseTxt=findViewById(R.id.transportExpenseTxt);
        heatingExpenseTxt=findViewById(R.id.heatingExpenseTxt);

        basicExpenseCalendar=findViewById(R.id.basicExpenseCalendar);

        basicExpenseCalendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView calendarView, int i, int i1, int i2) {
                date = i + "/" + i1 + "/" + i2;
                month = String.valueOf(i1);
                year = String.valueOf(i);
            }
        });

        addBasicExpenseConfirmBtn=findViewById(R.id.addBasicExpenseConfirmBtn);
        cancelBasicExpBtn=findViewById(R.id.cancelBasicExpBtn);

        cancelBasicExpBtn.setOnClickListener(cancelActivityEventListener());
        addBasicExpenseConfirmBtn.setOnClickListener(addBasicExpEventListener());

    }

    private View.OnClickListener addBasicExpEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validate()){
                    firebaseServiceBasicExpense.attachDataChangeBasicExpenseEventListener(dataChangeBasicExpenseCallback());
                } else {
                    Toast.makeText(getApplicationContext(),
                            R.string.add_basic_exp_error,
                            Toast.LENGTH_LONG).show();
                }
            }
        };
    }

    private Callback<List<BasicExpense>> dataChangeBasicExpenseCallback() {
        return new Callback<List<BasicExpense>>() {
            @Override
            public void runResultOnUiThread(List<BasicExpense> result) {
                if (result != null) {
                    basicExpenses.clear();
                    basicExpenses.addAll(result);

                    int isPresent=0;

                    for (BasicExpense basicExpense : basicExpenses){

                        String[] basicExpenseMonth;

                        basicExpenseMonth = basicExpense.getDate().split("/",3);

                        if(firebaseAuth.getUid().equals(basicExpense.getUserId()) && basicExpenseMonth[1].equals(month) && basicExpenseMonth[0].equals(year)){
                            isPresent =1;
                            Toast.makeText(getApplicationContext(),R.string.data_registered_error,Toast.LENGTH_LONG).show();
                        }
                    }

                    if(isPresent == 0){
                        int foodExpense = Integer.parseInt(foodExpenseTxt.getText().toString());
                        int waterExpense= Integer.parseInt(waterExpenseTxt.getText().toString());
                        int cableExpense= Integer.parseInt(cableExpenseTxt.getText().toString());
                        int electricityExpense= Integer.parseInt(electricityExpenseTxt.getText().toString());
                        int mortgageExpense= Integer.parseInt(mortgageExpenseTxt.getText().toString());
                        int phoneExpense= Integer.parseInt(phoneExpenseTxt.getText().toString());
                        int transportExpense= Integer.parseInt(transportExpenseTxt.getText().toString());
                        int heatingExpense= Integer.parseInt(heatingExpenseTxt.getText().toString());

                        String id = selectedBasicExpenseIndex >= 0 ? basicExpenses.get(selectedBasicExpenseIndex).getId() : null;

                        BasicExpense basicExpense = new BasicExpense(id,firebaseAuth.getUid(),foodExpense,waterExpense,cableExpense,electricityExpense,mortgageExpense,
                                phoneExpense,transportExpense,heatingExpense,date);
                        firebaseServiceBasicExpense.upsertBasicExpense(basicExpense);
                        Toast.makeText(getApplicationContext(),
                                R.string.add_basic_exp_validation,
                                Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                        startActivity(intent);
                        firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
                    }
                } else if (result == null) {
                    int foodExpense = Integer.parseInt(foodExpenseTxt.getText().toString());
                    int waterExpense= Integer.parseInt(waterExpenseTxt.getText().toString());
                    int cableExpense= Integer.parseInt(cableExpenseTxt.getText().toString());
                    int electricityExpense= Integer.parseInt(electricityExpenseTxt.getText().toString());
                    int mortgageExpense= Integer.parseInt(mortgageExpenseTxt.getText().toString());
                    int phoneExpense= Integer.parseInt(phoneExpenseTxt.getText().toString());
                    int transportExpense= Integer.parseInt(transportExpenseTxt.getText().toString());
                    int heatingExpense= Integer.parseInt(heatingExpenseTxt.getText().toString());

                    String id = selectedBasicExpenseIndex >= 0 ? basicExpenses.get(selectedBasicExpenseIndex).getId() : null;

                    BasicExpense basicExpense = new BasicExpense(id,firebaseAuth.getUid(),foodExpense,waterExpense,cableExpense,electricityExpense,mortgageExpense,
                            phoneExpense,transportExpense,heatingExpense,date);
                    firebaseServiceBasicExpense.upsertBasicExpense(basicExpense);
                    Toast.makeText(getApplicationContext(),
                            R.string.add_basic_exp_validation,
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
                            int foodExpense = Integer.parseInt(foodExpenseTxt.getText().toString());
                            int waterExpense= Integer.parseInt(waterExpenseTxt.getText().toString());
                            int cableExpense= Integer.parseInt(cableExpenseTxt.getText().toString());
                            int electricityExpense= Integer.parseInt(electricityExpenseTxt.getText().toString());
                            int mortgageExpense= Integer.parseInt(mortgageExpenseTxt.getText().toString());
                            int phoneExpense= Integer.parseInt(phoneExpenseTxt.getText().toString());
                            int transportExpense= Integer.parseInt(transportExpenseTxt.getText().toString());
                            int heatingExpense= Integer.parseInt(heatingExpenseTxt.getText().toString());

                            int total = foodExpense + waterExpense + cableExpense + electricityExpense + mortgageExpense +
                                    phoneExpense + transportExpense + heatingExpense;
                            int savings = situation.getIncome() - total - situation.getOtherExpenses();

                            situation.setBasicExpenses(total);
                            situation.setSavings(savings);
                            firebaseServiceIncome.upsertSituation(situation);
                        } else {
                            Toast.makeText(getApplicationContext(),R.string.registered_income_error, Toast.LENGTH_LONG).show();
                        }
                    }
                } else if(result == null) {
                    Toast.makeText(getApplicationContext(),R.string.registered_income_error, Toast.LENGTH_LONG).show();
                }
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

    private boolean validate(){
        if(foodExpenseTxt.getText() == null || foodExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(waterExpenseTxt.getText() == null || waterExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(cableExpenseTxt.getText() == null || cableExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(electricityExpenseTxt.getText() == null || electricityExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(mortgageExpenseTxt.getText() == null || mortgageExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(phoneExpenseTxt.getText() == null ||  phoneExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(transportExpenseTxt.getText() == null || transportExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        if(heatingExpenseTxt.getText() == null || heatingExpenseTxt.getText().toString().trim().isEmpty()){
            return false;
        }
        return true;
    }

}