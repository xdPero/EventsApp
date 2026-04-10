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
        Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
        TextView oldPassword = findViewById(R.id.currentPasswordEditText);
        oldPassword.setText("");
        TextView newPassword = findViewById(R.id.newPasswordEditText);
        newPassword.setText("");
    }
}