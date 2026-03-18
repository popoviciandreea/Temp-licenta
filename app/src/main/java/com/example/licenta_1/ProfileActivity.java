package com.example.licenta_1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Patterns;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.licenta_1.Classes.SavingPlan;
import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.Classes.User;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseService;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.example.licenta_1.firebase.FirebaseServiceSavingPlan;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    private ImageButton addIncomeBtn;
    private ImageButton addBasicExpensesBtn;
    private ImageButton addOtherExpensesBtn;
    private ImageButton addSavingsPlanBtn;
    private ImageButton chartButton;
    private ImageButton investmentPlanButton;
    private ImageButton debtSituationButton;
    private Animation scaleUp;
    private Animation scaleDown;
    private TextView usenameProfileTxt;

    private List<User> users = new ArrayList<>();

    private FirebaseService firebaseService;
    private FirebaseAuth firebaseAuth;

    private TextView dateOutputProfileTxt;
    private TextView incomeOutputProfileTxt;
    private TextView basicExpOutputProfileTxt;
    private TextView otherExpOutputProfileTxt;
    private TextView savingsOutputProfileTxt;

    private List<Situation> situations = new ArrayList<>();

    private FirebaseServiceIncome firebaseServiceIncome;

    private TextView sumNeededOutputTxt;
    private TextView yearsNoOutputTxt;
    private TextView sumPerMonthOutputTxt;
    private TextView expensesOutputTxt;

    private List<SavingPlan> savingPlans = new ArrayList<>();
    private FirebaseServiceSavingPlan firebaseServiceSavingPlan;

    private String currency;
    private String spinnerCurrency;
    private Dialog dialog;
    private Spinner currencySpinner;
    private Button currencyDialogOkBtn;

    private Dialog usernameDialog;
    private TextView usernameInputTxt;
    private Button usernameOkBtn;
    private String newUsername;

    private Dialog emailDialog;
    private TextView emailInputTxt;
    private Button emailOkBtn;
    private String newEmail;

    private Dialog deleteDialog;
    private Button deleteAccOkBtn;
    private Button deleteAccCancelBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseService = FirebaseService.getInstance();
        firebaseServiceIncome=FirebaseServiceIncome.getInstance();
        firebaseServiceSavingPlan=FirebaseServiceSavingPlan.getInstance();
        initComponents();
        firebaseService.attachDataChangeUserEventListener(dataChangeCallback());
        firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
        firebaseServiceSavingPlan.attachDataChangeSavingPlanEventListener(dataChangeSavingPlanCallback());

        dialog = new Dialog(this);
        usernameDialog = new Dialog(this);
        emailDialog = new Dialog(this);
        deleteDialog = new Dialog(this);
    }

    private void initComponents() {
        addIncomeBtn=findViewById(R.id.addIncomeBtn);
        addBasicExpensesBtn=findViewById(R.id.addBasicExpensesBtn);
        addOtherExpensesBtn=findViewById(R.id.addOtherExpensesBtn);
        addSavingsPlanBtn=findViewById(R.id.addSavingsPlanBtn);
        usenameProfileTxt=findViewById(R.id.usenameProfileTxt);

        chartButton=findViewById(R.id.chartButton);
        investmentPlanButton=findViewById(R.id.investmentPlanButton);
        debtSituationButton = findViewById(R.id.debtSituationButton);

        scaleUp = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.scale_up);
        scaleDown = AnimationUtils.loadAnimation(getApplicationContext(),R.anim.scale_down);

        dateOutputProfileTxt=findViewById(R.id.dateOutputProfileTxt);
        incomeOutputProfileTxt=findViewById(R.id.incomeOutputProfileTxt);
        basicExpOutputProfileTxt=findViewById(R.id.basicExpOutputProfileTxt);
        otherExpOutputProfileTxt=findViewById(R.id.otherExpOutputProfileTxt);
        savingsOutputProfileTxt=findViewById(R.id.savingsOutputProfileTxt);

        sumNeededOutputTxt=findViewById(R.id.sumNeededOutputTxt);
        yearsNoOutputTxt=findViewById(R.id.yearsNoOutputTxt);
        sumPerMonthOutputTxt=findViewById(R.id.sumPerMonthOutputTxt);
        expensesOutputTxt=findViewById(R.id.expensesOutputTxt);

        addIncomeBtn.setOnTouchListener(openAddIncomeActivityEventListener());
        addBasicExpensesBtn.setOnTouchListener(openAddBasicExpActivityEventListener());
        addOtherExpensesBtn.setOnTouchListener(openAddOtherExpActivityEventListener());
        addSavingsPlanBtn.setOnTouchListener(openAddSavingsPlanActivityEventListener());
        chartButton.setOnTouchListener(openChartActivityEventListener());
        investmentPlanButton.setOnTouchListener(openInvestmentPlanActivityEventListener());
        debtSituationButton.setOnTouchListener(openMortgageCalculatorActivityEventListener());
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
                            dateOutputProfileTxt.setText(situation.getDate());
                            incomeOutputProfileTxt.setText(String.valueOf(situation.getIncome()) + " " + currency);
                            basicExpOutputProfileTxt.setText(String.valueOf(situation.getBasicExpenses())+ " " + currency);
                            otherExpOutputProfileTxt.setText(String.valueOf(situation.getOtherExpenses())+ " " + currency);
                            savingsOutputProfileTxt.setText(String.valueOf(situation.getSavings())+ " " + currency);
                        }
                    }
                }
            }
        };
    }

    private Callback<List<SavingPlan>> dataChangeSavingPlanCallback() {
        return new Callback<List<SavingPlan>>() {
            @Override
            public void runResultOnUiThread(List<SavingPlan> result) {
                if (result != null) {
                    savingPlans.clear();
                    savingPlans.addAll(result);

                    for (SavingPlan savingPlan : savingPlans){
                        if(firebaseAuth.getUid().equals(savingPlan.getUserId())){
                            sumNeededOutputTxt.setText(String.valueOf(savingPlan.getSavingSum()) + " " + currency);
                            yearsNoOutputTxt.setText(String.valueOf(savingPlan.getYears()));
                            sumPerMonthOutputTxt.setText(String.valueOf(savingPlan.getAvgPerMonth()) + " " + currency);

                            if(savingPlan.getReduceOtherExp()!=0 && savingPlan.getReduceBasicExp() == 0){
                                expensesOutputTxt.setText("Reduce other expenses by " + String.valueOf(savingPlan.getReduceOtherExp()));
                            } else if (savingPlan.getReduceOtherExp()!=0 && savingPlan.getReduceBasicExp() != 0){
                                expensesOutputTxt.setText("Reduce other expenses by " + String.valueOf(savingPlan.getReduceOtherExp()) + " and basic expenses by " + String.valueOf(savingPlan.getReduceBasicExp()));
                            }
                        }
                    }
                }
            }
        };
    }

    private Callback<List<User>> dataChangeCallback() {
        return new Callback<List<User>>() {
            @Override
            public void runResultOnUiThread(List<User> result) {
                if (result != null) {
                    users.clear();
                    users.addAll(result);

                    for (User user : users){
                        if(firebaseAuth.getUid().equals(user.getId())){
                            usenameProfileTxt.setText(user.getUsername());
                            currency = user.getCurrency();
                        }
                    }
                }
            }
        };
    }

    private Callback<List<User>> dataChangeCurrencyCallback() {
        return new Callback<List<User>>() {
            @Override
            public void runResultOnUiThread(List<User> result) {
                if (result != null) {
                    users.clear();
                    users.addAll(result);

                    for (User user : users){
                        if(firebaseAuth.getUid().equals(user.getId())){
                            user.setCurrency(spinnerCurrency);
                            currency = user.getCurrency();
                            firebaseService.upsertUser(user);
                        }
                    }
                }
            }
        };
    }

    private Callback<List<User>> dataChangeUsernameCallback() {
        return new Callback<List<User>>() {
            @Override
            public void runResultOnUiThread(List<User> result) {
                if (result != null) {
                    users.clear();
                    users.addAll(result);

                    int isVisited = 0;

                    for (User user : users){
                        if(user.getUsername().equals(newUsername)){
                            isVisited=1;
                        }
                    }

                    if(isVisited==0) {
                        for (User user : users) {
                            if (firebaseAuth.getUid().equals(user.getId())) {
                                user.setUsername(newUsername);
                                firebaseService.upsertUser(user);
                            }
                        }
                    } else {Toast.makeText(ProfileActivity.this,"Username already existent. Please chose another one.",Toast.LENGTH_LONG).show();}
                }
            }
        };
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()){
            case R.id.itemLogOut:
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                return true;
            case R.id.itemChangePassword:
                EditText resetMail = new EditText(ProfileActivity.this);
                AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(ProfileActivity.this);
                passwordResetDialog.setTitle("Do you want to reset your password?");
                passwordResetDialog.setMessage("Please enter your email to receive the reset link.");
                passwordResetDialog.setView(resetMail);

                passwordResetDialog.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String mail = resetMail.getText().toString();
                        if (resetMail.getText() == null || resetMail.getText().toString().trim().isEmpty()){
                            Toast.makeText(getApplicationContext(), "You must enter your email!", Toast.LENGTH_LONG).show();
                        } else {
                            firebaseAuth.sendPasswordResetEmail(mail).addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    Toast.makeText(getApplicationContext(), "Reset link has been sent.", Toast.LENGTH_LONG).show();
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull @NotNull Exception e) {
                                    Toast.makeText(getApplicationContext(), "Error, link failed to be sent." + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            }); }
                    }
                });

                passwordResetDialog.setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                    }
                });
                passwordResetDialog.create().show();
                return true;
            case R.id.itemFAQ:
                Intent faqIntent = new Intent(getApplicationContext(), FAQActivity.class);
                startActivity(faqIntent);
                return true;
            case R.id.itemChangeCurrency:
                dialog.setContentView(R.layout.layout_currency_dialog);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
                currencySpinner=dialog.findViewById(R.id.currencySpinner);
                setSpinner();
                currencyDialogOkBtn = dialog.findViewById(R.id.currencyDialogOkBtn);
                currencyDialogOkBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                      firebaseService.attachDataChangeUserEventListener(dataChangeCurrencyCallback());
                      firebaseServiceSavingPlan.attachDataChangeSavingPlanEventListener(dataChangeSavingPlanCallback());
                      firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
                      dialog.dismiss();
                    }
                });
                return true;
            case R.id.itemChangeUsername:
                usernameDialog.setContentView(R.layout.layout_change_username);
                usernameDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                usernameDialog.show();
                usernameInputTxt=usernameDialog.findViewById(R.id.emailInputTxt);
                usernameOkBtn=usernameDialog.findViewById(R.id.emailOkBtn);

                usernameOkBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if (validateUsername()) {
                            newUsername = usernameInputTxt.getText().toString();
                        firebaseService.attachDataChangeUserEventListener(dataChangeUsernameCallback());
                        usernameDialog.dismiss();
                    }
                    }
                });
                return true;
            case R.id.itemDeleteAccount:
                deleteDialog.setContentView(R.layout.layout_delete_account);
                deleteDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                deleteDialog.show();
                deleteAccOkBtn=deleteDialog.findViewById(R.id.deleteAccOkBtn);
                deleteAccCancelBtn=deleteDialog.findViewById(R.id.deleteAccCancelBtn);
                deleteAccOkBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

                        user.delete();
                        Intent intent1 = new Intent(getApplicationContext(),MainActivity.class);
                        startActivity(intent1);
                    }
                });
                deleteAccCancelBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        deleteDialog.dismiss();
                    }
                });
                return true;
            case R.id.itemChangeEmail:
                emailDialog.setContentView(R.layout.layout_change_email);
                emailDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                emailDialog.show();
               emailInputTxt=emailDialog.findViewById(R.id.emailInputTxt);
               emailOkBtn=emailDialog.findViewById(R.id.emailOkBtn);

               emailOkBtn.setOnClickListener(new View.OnClickListener() {
                   @Override
                   public void onClick(View view) {
                       if (validateEmail()) {
                           newEmail = emailInputTxt.getText().toString();
                           FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

                           user.updateEmail(newEmail).addOnCompleteListener(new OnCompleteListener<Void>() {
                               @Override
                               public void onComplete(@NonNull @NotNull Task<Void> task) {
                                   if (task.isSuccessful()) {
                                       Toast.makeText(ProfileActivity.this, "Email Updated.", Toast.LENGTH_LONG).show();
                                   } else {
                                       Toast.makeText(ProfileActivity.this, "Error. Email failed to be updated.", Toast.LENGTH_LONG).show();
                                   }
                               }
                           });
                           emailDialog.dismiss();
                       }
                   }
               });
                return true;
            default:

        }
        return super.onOptionsItemSelected(item);
    }

    private void setSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(ProfileActivity.this, R.array.currencies, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        currencySpinner.setAdapter(adapter);
        currencySpinner.setOnItemSelectedListener(this);
    }

    private View.OnTouchListener openAddIncomeActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    addIncomeBtn.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    addIncomeBtn.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), AddIncomeActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    private View.OnTouchListener openAddBasicExpActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    addBasicExpensesBtn.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    addBasicExpensesBtn.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), BasicExpensesTrackerActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    private View.OnTouchListener openAddOtherExpActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    addOtherExpensesBtn.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    addOtherExpensesBtn.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), OtherExpensesTrackerActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    private View.OnTouchListener openAddSavingsPlanActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    addSavingsPlanBtn.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    addSavingsPlanBtn.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), AddSavingsPlanActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    private View.OnTouchListener openInvestmentPlanActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    investmentPlanButton.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    investmentPlanButton.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), InvestmentPlanActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    private View.OnTouchListener openChartActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    chartButton.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    chartButton.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), ChartActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    private View.OnTouchListener openMortgageCalculatorActivityEventListener(){
        return new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if(motionEvent.getAction()==MotionEvent.ACTION_UP){
                    debtSituationButton.startAnimation(scaleUp);
                }
                else if(motionEvent.getAction()==MotionEvent.ACTION_DOWN){
                    debtSituationButton.startAnimation(scaleDown);
                    Intent intent = new Intent(getApplicationContext(), MortgageCalculatorActivity.class);
                    startActivity(intent);
                }
                return true;
            }
        };
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        spinnerCurrency = adapterView.getItemAtPosition(i).toString();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }

    private boolean validateUsername(){
        if (usernameInputTxt.getText() == null || usernameInputTxt.getText().toString().trim().isEmpty()) {
            Toast.makeText(getApplicationContext(),
                   "Invalid Username.",
                    Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    private boolean validateEmail(){
        if (emailInputTxt.getText() == null || emailInputTxt.getText().toString().trim().isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(emailInputTxt.getText().toString()).matches()) {
            Toast.makeText(getApplicationContext(),
                    "Invalid email.",
                    Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
}