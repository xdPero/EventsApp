package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

public class PasswordActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password);
    }

    public void confirmPasswordChange(View v) {
        EditText oldPasswordInput = findViewById(R.id.currentPasswordEditText);
        EditText newPasswordInput = findViewById(R.id.newPasswordEditText);
        databaseHelper = new DatabaseHelper(this);

        String oldPassword = oldPasswordInput.getText().toString().trim();
        String newPassword = newPasswordInput.getText().toString().trim();

        if (oldPassword.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Popunite sva polja.", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = -1;
        String username = "";
        Bundle bundle = getIntent().getExtras();

        if (bundle != null) {
            userId = bundle.getInt("userId", -1);
            username = bundle.getString("username", "");
        }
        if (userId == -1 || username.isEmpty()) {
            Toast.makeText(this, "Greška: Korisnik nije prepoznat.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (oldPassword.equals(newPassword)) {
            Toast.makeText(this, "Nova lozinka ne može biti ista kao stara.", Toast.LENGTH_SHORT).show();
            return;
        }
        Cursor cursor = databaseHelper.loginUser(username, oldPassword);

        if (cursor == null) {
            Toast.makeText(this, "Trenutna lozinka nije ispravna.", Toast.LENGTH_SHORT).show();
            return;
        } else {
            cursor.close();
        }

        boolean isChanged = databaseHelper.updatePassword(userId, newPassword);

        if (isChanged) {
            Toast.makeText(this, "Lozinka je uspešno promenjena.", Toast.LENGTH_SHORT).show();
            oldPasswordInput.setText("");
            newPasswordInput.setText("");
            finish();
        } else {
            Toast.makeText(this, "Greška pri upisu u bazu podataka.", Toast.LENGTH_SHORT).show();
        }
    }
}