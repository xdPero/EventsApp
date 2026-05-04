package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

public class PasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password);
    }
    public void confirmPasswordChange(View v){

        TextView oldPassword = findViewById(R.id.currentPasswordEditText);
        TextView newPassword = findViewById(R.id.newPasswordEditText);
        if (oldPassword.getText().toString().equals(newPassword.getText().toString()))
        {
            Toast.makeText(this, "New password can't be the same as the old one.", Toast.LENGTH_SHORT).show();
        }
        else
        {
            Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
        }
        oldPassword.setText("");
        newPassword.setText("");
        finish();
    }
}