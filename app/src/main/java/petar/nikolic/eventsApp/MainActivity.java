package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;

    public void formChangeLoginButtonPress(View v) {
        LinearLayout layRegLog = findViewById(R.id.layoutDugmici);
        layRegLog.setVisibility(View.GONE);
        LinearLayout layTextForm = findViewById(R.id.layoutLoginPolja);
        layTextForm.setVisibility(View.VISIBLE);
        LinearLayout loginDugmeForma = findViewById(R.id.loginDugmeForma);
        loginDugmeForma.setVisibility(View.VISIBLE);

    }

    public void formChangeRegisterButtonPress(View v) {
        LinearLayout layRegLog = findViewById(R.id.layoutDugmici);
        layRegLog.setVisibility(View.GONE);
        LinearLayout usernameLay = findViewById(R.id.layoutRegisterPolja);
        usernameLay.setVisibility(View.VISIBLE);
        LinearLayout emailLay = findViewById(R.id.layoutEmailPoljaReg);
        emailLay.setVisibility(View.VISIBLE);
        LinearLayout passLay = findViewById(R.id.layoutPasswordPoljaReg);
        passLay.setVisibility(View.VISIBLE);
        LinearLayout registerPotvrda = findViewById(R.id.registerFormaPotvrda);
        registerPotvrda.setVisibility(View.VISIBLE);
        LinearLayout checkBox = findViewById(R.id.adminCheckBoxLayout);
        checkBox.setVisibility(View.VISIBLE);
        CheckBox box = findViewById(R.id.adminCheckBox);
        box.setVisibility(View.VISIBLE);

    }

    public void loginConfirmation(View v) {
        EditText usernameInput = findViewById(R.id.usernameText);
        EditText passwordInput = findViewById(R.id.passText);

        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.popuniteSva), Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.loginUser(username, password);

        if (cursor != null) {
            int idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID);
            int userId = cursor.getInt(idIndex);
            String email = dbHelper.getEmailByUsername(username);

            cursor.close();

            Intent intent = new Intent(MainActivity.this, EventsActivity.class);
            Bundle bundle = new Bundle();
            bundle.putInt("userId", userId);
            bundle.putString("username", username);
            bundle.putString("email", email);
            intent.putExtras(bundle);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, getString(R.string.neispravnoLogin), Toast.LENGTH_SHORT).show();
        }
    }

    public void registerConfirmation(View v) {
        EditText usernameInput = findViewById(R.id.usernameUnosReg);
        EditText emailInput = findViewById(R.id.emailUnos);
        EditText passwordInput = findViewById(R.id.passwordUnosReg);

        String username = usernameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.popuniteSva), Toast.LENGTH_SHORT).show();
            return;
        }
        boolean registerConfirm = dbHelper.registerUser(username, email, password);
        if (!registerConfirm)
        {
            Toast.makeText(this, getString(R.string.neuspesnaRegistracija), Toast.LENGTH_SHORT).show();
        }
        else {
            int userId = dbHelper.getUserIdByUsername(username);
            Intent intent = new Intent(MainActivity.this, EventsActivity.class);
            Bundle bundle = new Bundle();
            bundle.putInt("userId", userId);
            bundle.putString("username", username);
            bundle.putString("email", email);
            intent.putExtras(bundle);
            startActivity(intent);
            finish();
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new DatabaseHelper(this);
    }

    public void onBackPressed() {
        LinearLayout layRegLog = findViewById(R.id.layoutDugmici);
        if (layRegLog.getVisibility() == View.GONE || layRegLog.getVisibility() == View.INVISIBLE) {
            findViewById(R.id.layoutLoginPolja).setVisibility(View.GONE);
            findViewById(R.id.loginDugmeForma).setVisibility(View.GONE);
            findViewById(R.id.adminCheckBoxLayout).setVisibility(View.GONE);
            findViewById(R.id.adminCheckBox).setVisibility(View.GONE);
            findViewById(R.id.layoutRegisterPolja).setVisibility(View.GONE);
            findViewById(R.id.layoutEmailPoljaReg).setVisibility(View.GONE);
            findViewById(R.id.layoutPasswordPoljaReg).setVisibility(View.GONE);
            findViewById(R.id.registerFormaPotvrda).setVisibility(View.GONE);

            layRegLog.setVisibility(View.VISIBLE);
        } else {
            super.onBackPressed();
        }
    }


}
