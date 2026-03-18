package com.example.licenta_1;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import org.jetbrains.annotations.NotNull;

public class MainActivity extends AppCompatActivity {

    private TextView main_emailTxt;
    private TextView main_passwordTxt;
    private TextView passResetLink;
    private Button signUpMainBtn;
    private Button loginMainBtn;

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseAuth = FirebaseAuth.getInstance();
        initComponents();

        if(firebaseAuth.getCurrentUser() != null){
            Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
            startActivity(intent);
        }
    }

    private void initComponents() {
        main_emailTxt = findViewById(R.id.main_emailTxt);
        main_passwordTxt = findViewById(R.id.main_passwordTxt);
        signUpMainBtn = findViewById(R.id.signUpMainBtn);
        loginMainBtn = findViewById(R.id.loginMainBtn);
        passResetLink=findViewById(R.id.passResetLink);

        signUpMainBtn.setOnClickListener(createUserEventListener());
        loginMainBtn.setOnClickListener(verifyUserEventListener());
        passResetLink.setOnClickListener(passwordResetEventListener());
    }

    private View.OnClickListener passwordResetEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText resetMail = new EditText(view.getContext());
                AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(view.getContext());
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
            }
        };
    }

   private View.OnClickListener createUserEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), CreateUserActivity.class);
                startActivity(intent);
            }
        };
   }

   private View.OnClickListener verifyUserEventListener(){
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validate()){
                    String email = main_emailTxt.getText().toString();
                    String password = main_passwordTxt.getText().toString();

                    firebaseAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull @NotNull Task<AuthResult> task) {
                            if(task.isSuccessful()){
                                Toast.makeText(getApplicationContext(),
                                        R.string.user_login_validation,
                                        Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);
                                startActivity(intent);
                            } else {
                                Toast.makeText(getApplicationContext(),
                                        R.string.user_login_error,
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                }
            }
        };
   }

    private boolean validate(){
        if (main_emailTxt.getText() == null || main_emailTxt.getText().toString().trim().isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(main_emailTxt.getText().toString()).matches()) {
            Toast.makeText(getApplicationContext(),
                    R.string.email_error,
                    Toast.LENGTH_LONG).show();
            return false;
        }
        if (main_passwordTxt.getText() == null || main_passwordTxt.getText().toString().trim().isEmpty() || main_passwordTxt.length()<6) {
            Toast.makeText(getApplicationContext(),
                    R.string.password_error,
                    Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
}