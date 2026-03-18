package com.example.licenta_1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class FAQActivity extends AppCompatActivity{

    private Button faqGoBackBtn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faqactivity);

        initComponents();

    }

    private void initComponents() {
        faqGoBackBtn = findViewById(R.id.faqGoBackBtn);
        faqGoBackBtn.setOnClickListener(cancelActivityEventListener());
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

}