package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

public class MainActivity extends AppCompatActivity {

    public void formChangeLoginButtonPress(View v)
    {
        LinearLayout layRegLog = findViewById(R.id.layoutDugmici);
        layRegLog.setVisibility(View.INVISIBLE);
        LinearLayout layTextForm = findViewById(R.id.layoutLoginPolja);
        layTextForm.setVisibility(View.VISIBLE);
        LinearLayout loginDugmeForma = findViewById(R.id.loginDugmeForma);
        loginDugmeForma.setVisibility(View.VISIBLE);

    }

    public void formChangeRegisterButtonPress(View v)
    {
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


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
}