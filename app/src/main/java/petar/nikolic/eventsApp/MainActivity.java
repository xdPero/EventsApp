package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    public void formChangeLoginButtonPress(View v) {
        LinearLayout layRegLog = findViewById(R.id.layoutDugmici);
        layRegLog.setVisibility(View.INVISIBLE);
        LinearLayout layTextForm = findViewById(R.id.layoutLoginPolja);
        layTextForm.setVisibility(View.VISIBLE);
        LinearLayout loginDugmeForma = findViewById(R.id.loginDugmeForma);
        loginDugmeForma.setVisibility(View.VISIBLE);

    }

    public void formChangeRegisterButtonPress(View v) {
        LinearLayout layRegLog = findViewById(R.id.layoutDugmici);
        layRegLog.setVisibility(View.INVISIBLE);
        LinearLayout usernameLay = findViewById(R.id.layoutRegisterPolja);
        usernameLay.setVisibility(View.VISIBLE);
        LinearLayout emailLay = findViewById(R.id.layoutEmailPoljaReg);
        emailLay.setVisibility(View.VISIBLE);
        LinearLayout passLay = findViewById(R.id.layoutPasswordPoljaReg);
        passLay.setVisibility(View.VISIBLE);
        LinearLayout registerPotvrda = findViewById(R.id.registerFormaPotvrda);
        registerPotvrda.setVisibility(View.VISIBLE);
    }

    public void loginConfirmation(View v) {
        EditText usernameInput = findViewById(R.id.usernameText);
        EditText passwordInput = findViewById(R.id.passText);

        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (username.equals("admin") && password.equals("admin")) {
            Intent intent = new Intent(MainActivity.this, EventsActivity.class);
            Bundle bundle = new Bundle();
            bundle.putString("username", username);
            intent.putExtras(bundle);
            startActivity(intent);
        }
    }

    public void registerConfirmation(View v) {
        EditText usernameInput = findViewById(R.id.usernameUnosReg);
        String username = usernameInput.getText().toString().trim();
        Intent intent = new Intent(MainActivity.this, EventsActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("username", username);
        intent.putExtras(bundle);
        startActivity(intent);

    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

}
