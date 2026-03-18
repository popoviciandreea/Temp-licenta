package com.example.licenta_1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import com.example.licenta_1.Classes.Situation;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseServiceIncome;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class ChartActivity  extends AppCompatActivity implements AdapterView.OnItemSelectedListener {
    private PieChart pieChart;
    private Button goBackBtn;
    private Spinner monthSpinner;

    private FirebaseAuth firebaseAuth;
    private List<Situation> situations = new ArrayList<>();
    private FirebaseServiceIncome firebaseServiceIncome;

    private float income;
    private float basicExp;
    private float otherExp;
    private float savings;
    private String month;
    private String message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseServiceIncome=FirebaseServiceIncome.getInstance();
        initComponents();
    }

    private void initComponents() {
        pieChart = findViewById(R.id.activity_main_piechart);
        goBackBtn =  findViewById(R.id.faqGoBackBtn);
        monthSpinner = findViewById(R.id.monthSpinner);

        setSpinner();

        goBackBtn.setOnClickListener(cancelActivityEventListener());
    }

    private void setSpinner(){
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(ChartActivity.this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(adapter);
        monthSpinner.setOnItemSelectedListener(this);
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

    private Callback<List<Situation>> dataChangeSituationCallback() {
        return new Callback<List<Situation>>() {
            @Override
            public void runResultOnUiThread(List<Situation> result) {
                if (result != null) {
                    situations.clear();
                    situations.addAll(result);

                    if(month.equals("January")){
                        month = "0";
                    } else if(month.equals("February")){
                        month = "1";
                    } else if(month.equals("March")){
                        month = "2";
                    } else if(month.equals("April")){
                        month = "3";
                    } else if(month.equals("May")){
                        month = "4";
                    } else if(month.equals("June")){
                        month = "5";
                    } else if(month.equals("July")){
                        month = "6";
                    } else if(month.equals("August")){
                        month = "7";
                    } else if(month.equals("September")){
                        month = "8";
                    } else if(month.equals("October")){
                        month = "9";
                    } else if(month.equals("November")){
                        month = "10";
                    } else if(month.equals("December")){
                        month = "11";
                    }

                    for (Situation situation : situations){

                        String[] dateMonth;

                        dateMonth = situation.getDate().split("/",3);

                        if(firebaseAuth.getUid().equals(situation.getUserId()) && dateMonth[1].equals(month)){
                            income = situation.getIncome();
                            basicExp = situation.getBasicExpenses();
                            otherExp = situation.getOtherExpenses();
                            savings = situation.getSavings();

                            basicExp = (basicExp/(income/100))/100;
                            otherExp =  (otherExp/(income/100))/100;
                            savings = (savings/(income/100))/100;

                            if(month.equals("0")){
                               message = "January Situation";
                            } else if(month.equals("1")){
                                message = "February Situation";
                            } else if(month.equals("2")){
                                message = "March Situation";
                            } else if(month.equals("3")){
                                message = "April Situation";
                            } else if(month.equals("4")){
                                message = "May Situation";
                            } else if(month.equals("5")){
                                message = "June Situation";
                            } else if(month.equals("6")){
                                message = "July Situation";
                            } else if(month.equals("7")){
                                message = "August Situation";
                            } else if(month.equals("8")){
                                message = "September Situation";
                            } else if(month.equals("9")){
                                message = "October Situation";
                            } else if(month.equals("10")){
                                message = "November Situation";
                            } else if(month.equals("11")){
                                message = "December Situation";
                            }

                            setupPieChart();
                            loadPieChartData();
                        } else {
                           /* income = 0;
                            basicExp = 0;
                            otherExp = 0;
                            savings = 0;

                            basicExp = (basicExp/(income/100))/100;
                            otherExp =  (otherExp/(income/100))/100;
                            savings = (savings/(income/100))/100;

                            setupPieChart();
                            loadPieChartData();*/
                        }
                    }

                } else if(result == null){
                  /*  income = 0;
                    basicExp = 0;
                    otherExp = 0;
                    savings = 0;

                    basicExp = (basicExp/(income/100))/100;
                    otherExp =  (otherExp/(income/100))/100;
                    savings = (savings/(income/100))/100;

                    setupPieChart();
                    loadPieChartData(); */
                }
            }
        };
    }

    private void setupPieChart() {
        pieChart.setDrawHoleEnabled(true);
        pieChart.setUsePercentValues(true);
        pieChart.setEntryLabelTextSize(12);
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setCenterText(message);
        pieChart.setCenterTextSize(24);
        pieChart.getDescription().setEnabled(false);

        Legend l = pieChart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.VERTICAL);
        l.setDrawInside(false);
        l.setEnabled(true);
    }

    private void loadPieChartData() {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(basicExp, "Basic Expenses"));
        entries.add(new PieEntry(otherExp, "Other Expenses"));
        entries.add(new PieEntry(savings, "Savings"));


        ArrayList<Integer> colors = new ArrayList<>();
        for (int color: ColorTemplate.MATERIAL_COLORS) {
            colors.add(color);
        }

        for (int color: ColorTemplate.VORDIPLOM_COLORS) {
            colors.add(color);
        }

        PieDataSet dataSet = new PieDataSet(entries, "Expenses Category");
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setDrawValues(true);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(12f);
        data.setValueTextColor(Color.BLACK);

        pieChart.setData(data);
        pieChart.invalidate();

        pieChart.animateY(1400, Easing.EaseInOutQuad);
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        month = adapterView.getItemAtPosition(i).toString();
        firebaseServiceIncome.attachDataChangeSituationEventListener(dataChangeSituationCallback());
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }
}