package com.example.licenta_1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.licenta_1.Classes.User;
import com.example.licenta_1.firebase.Callback;
import com.example.licenta_1.firebase.FirebaseService;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CreateUserActivity extends AppCompatActivity {

    private TextView create_usernameTxt;
    private TextView create_emailTxt;
    private TextView create_passwordTxt;
    private Button cancelCreateBtn;
    private Button okCreateBtn;

    private List<User> users = new ArrayList<>();

    private FirebaseService firebaseService;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_user);

        firebaseAuth = FirebaseAuth.getInstance();
        initComponents();
        firebaseService = FirebaseService.getInstance();
        firebaseService.attachDataChangeUserEventListener(dataChangeCallback());

        if(firebaseAuth.getCurrentUser() != null){
            FirebaseAuth.getInstance().signOut();
        }
    }

    private void initComponents() {
        create_usernameTxt=findViewById(R.id.main_emailTxt);
        create_emailTxt=findViewById(R.id.create_emailTxt);
        create_passwordTxt=findViewById(R.id.main_passwordTxt);
        cancelCreateBtn=findViewById(R.id.cancelCreateBtn);
        okCreateBtn=findViewById(R.id.okCreateBtn);

        cancelCreateBtn.setOnClickListener(cancelActivityEventListener());
        okCreateBtn.setOnClickListener(saveUserEventListener());
    }

    private Callback<List<User>> dataChangeCallback() {
        return new Callback<List<User>>() {
            @Override
            public void runResultOnUiThread(List<User> result) {
                if (result != null) {
                    users.clear();
                    users.addAll(result);
                }
            }
        };
    }

   private View.OnClickListener cancelActivityEventListener(){
        return new View.OnClickListener() {

            @Override
            public void onClick(View view) {
              Intent intent = new Intent(getApplicationContext(), MainActivity.class);
              startActivity(intent);
            }
        };
    }

    private View.OnClickListener saveUserEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              if(validate()){

                String email = create_emailTxt.getText().toString();
                String password = create_passwordTxt.getText().toString();

                  firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                      @Override
                      public void onComplete(@NonNull @NotNull Task<AuthResult> task) {
                          if(task.isSuccessful()){
                              Toast.makeText(getApplicationContext(),
                                      R.string.user_creation_validation,
                                      Toast.LENGTH_LONG).show();

                              String id = firebaseAuth.getUid();
                              String username = create_usernameTxt.getText().toString();

                              User user = new User(id, username,"RON");
                              firebaseService.upsertUser(user);

                              Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                              startActivity(intent);
                          } else{
                              Toast.makeText(getApplicationContext(),
                                      R.string.user_error,
                                      Toast.LENGTH_LONG).show();
                          }
                      }
                  });
              }
            }
        };
    }

private boolean validate(){
    if (create_usernameTxt.getText() == null || create_usernameTxt.getText().toString().trim().isEmpty()) {
        Toast.makeText(getApplicationContext(),
                R.string.username_error,
                Toast.LENGTH_LONG).show();
        return false;
    }
    if (create_emailTxt.getText() == null || create_emailTxt.getText().toString().trim().isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(create_emailTxt.getText().toString()).matches()) {
        Toast.makeText(getApplicationContext(),
                R.string.email_error,
                Toast.LENGTH_LONG).show();
        return false;
    }
    if (create_passwordTxt.getText() == null || create_passwordTxt.getText().toString().trim().isEmpty() || create_passwordTxt.length()<6) {
        Toast.makeText(getApplicationContext(),
                R.string.password_error,
                Toast.LENGTH_LONG).show();
        return false;
    }
    return true;
}
}