package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class PasswordActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;

    String userId;
    String username;
    int localUserId;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password);
        userId = getIntent().getStringExtra("userId");
        username = getIntent().getStringExtra("username");
        databaseHelper = new DatabaseHelper(this);
        localUserId = databaseHelper.getUserIdByUsername(username);

    }

    public void confirmPasswordChange(View v) {
        EditText oldPasswordInput = findViewById(R.id.currentPasswordEditText);
        EditText newPasswordInput = findViewById(R.id.newPasswordEditText);
        databaseHelper = new DatabaseHelper(this);

        String oldPassword = oldPasswordInput.getText().toString().trim();
        String newPassword = newPasswordInput.getText().toString().trim();
        if (oldPassword.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, getString(R.string.svaPolja), Toast.LENGTH_SHORT).show();
            return;
        }
        if (userId == null || userId.isEmpty() || username.isEmpty()) {
            Toast.makeText(this, getString(R.string.nijePrepoznat), Toast.LENGTH_SHORT).show();
            return;
        }

        if (oldPassword.equals(newPassword)) {
            Toast.makeText(this, getString(R.string.lozinkaConflict), Toast.LENGTH_SHORT).show();
            return;
        }
        Thread networkThread = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection urlConnection = null;
                try {
                    URL url = new URL(SERVER_URL_BASE + "/password");
                    urlConnection = (HttpURLConnection) url.openConnection();

                    urlConnection.setRequestMethod("PUT");
                    urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                    urlConnection.setRequestProperty("Accept", "application/json");
                    urlConnection.setDoOutput(true);
                    urlConnection.setDoInput(true);

                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("username", username);
                    jsonObject.put("oldPassword", oldPassword);
                    jsonObject.put("newPassword", newPassword);

                    DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
                    os.writeBytes(jsonObject.toString());
                    os.flush();
                    os.close();

                    int responseCode = urlConnection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK) {

                        final boolean isChanged = databaseHelper.updatePassword(localUserId, newPassword);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (isChanged) {
                                    Toast.makeText(PasswordActivity.this, getString(R.string.lozinkaPromenjena), Toast.LENGTH_SHORT).show();
                                    oldPasswordInput.setText("");
                                    newPasswordInput.setText("");
                                    finish();
                                } else {
                                    Toast.makeText(PasswordActivity.this, getString(R.string.greskaPromenaBaza), Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) { // 401
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(PasswordActivity.this, getString(R.string.neispravnaLozinka), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(PasswordActivity.this, getString(R.string.serverOdbioLoz), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(PasswordActivity.this, getString(R.string.greskaServer), Toast.LENGTH_SHORT).show();
                        }
                    });
                } finally {
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                }
            }
        });
        networkThread.start();
    }
    }
