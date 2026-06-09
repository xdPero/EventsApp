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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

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

        Thread loginThread = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection urlConnection = null;
                try {
                    URL url = new URL(SERVER_URL_BASE + "/login");
                    urlConnection = (HttpURLConnection) url.openConnection();

                    urlConnection.setRequestMethod("POST");
                    urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                    urlConnection.setRequestProperty("Accept", "application/json");
                    urlConnection.setDoOutput(true);
                    urlConnection.setDoInput(true);


                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("username", username);
                    jsonObject.put("password", password);
                    DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
                    os.writeBytes(jsonObject.toString());
                    os.flush();
                    os.close();

                    int responseCode = urlConnection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line).append("\n");
                        }
                        br.close();

                        JSONObject responseJson = new JSONObject(sb.toString());
                        final String serverUserId = responseJson.getString("_id");
                        final String email = responseJson.getString("email");
                        final boolean serverIsAdmin = responseJson.getBoolean("isAdmin");

                        android.util.Log.e("MOJ_LOG_LOGIN", "--- USPEŠAN LOGIN NA SERVERU ---");
                        android.util.Log.e("MOJ_LOG_LOGIN", "Dobijeni serverUserId: " + serverUserId);
                        android.util.Log.e("MOJ_LOG_LOGIN", "Korisnik: " + username + " | Admin: " + serverIsAdmin);

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                getSharedPreferences(
                                        "user_data",
                                        MODE_PRIVATE)
                                        .edit()
                                        .putString("userId", serverUserId)
                                        .putString("username", username)
                                        .putString("email", email)
                                        .putBoolean("isAdmin", serverIsAdmin)
                                        .apply();
                                Intent intent = new Intent(MainActivity.this, EventsActivity.class);
                                Bundle bundle = new Bundle();
                                bundle.putString("userId", serverUserId);
                                bundle.putString("username", username);
                                bundle.putString("email", email);
                                bundle.putBoolean("isAdmin", serverIsAdmin);
                                intent.putExtras(bundle);
                                startActivity(intent);
                                finish();
                            }
                        });
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, getString(R.string.neispravnoLogin), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, getString(R.string.greskaServer), Toast.LENGTH_SHORT).show();
                        }
                    });
                } finally {
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                }
            }
        });
        loginThread.start();
    }

    public void registerConfirmation(View v) {
        EditText usernameInput = findViewById(R.id.usernameUnosReg);
        EditText emailInput = findViewById(R.id.emailUnos);
        EditText passwordInput = findViewById(R.id.passwordUnosReg);
        CheckBox adminCheckBox = findViewById(R.id.adminCheckBox);

        String username = usernameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        boolean isAdmin = adminCheckBox.isChecked();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.popuniteSva), Toast.LENGTH_SHORT).show();
            return;
        }
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection urlConnection = null;
                try {
                    URL url = new URL(SERVER_URL_BASE + "/users");
                    urlConnection = (HttpURLConnection) url.openConnection();

                    urlConnection.setRequestMethod("POST");
                    urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                    urlConnection.setRequestProperty("Accept", "application/json");
                    urlConnection.setDoOutput(true);
                    urlConnection.setDoInput(true);

                    urlConnection.connect();
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("username", username);
                    jsonObject.put("password", password);
                    jsonObject.put("email", email);
                    jsonObject.put("isAdmin", isAdmin);

                    DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
                    os.writeBytes(jsonObject.toString());
                    os.flush();
                    os.close();

                    int responseCode = urlConnection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line).append("\n");
                        }
                        br.close();

                        String jsonString = sb.toString();
                        JSONObject responseJson = new JSONObject(jsonString);
                        final String serverUserId = responseJson.getString("_id");
                        final boolean serverIsAdmin = responseJson.getBoolean("isAdmin");

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                boolean registerConfirm = dbHelper.registerUser(serverUserId, username, email, password, isAdmin);

                                if (!registerConfirm) {
                                    Toast.makeText(MainActivity.this, "Greška: Korisnik kreiran na serveru, ali lokalna baza odbija upis!", Toast.LENGTH_LONG).show();
                                    return;
                                }


                                getSharedPreferences(
                                        "user_data",
                                        MODE_PRIVATE)
                                        .edit()
                                        .putString("userId", serverUserId)
                                        .putString("username", username)
                                        .putString("email", email)
                                        .putBoolean("isAdmin", serverIsAdmin)
                                        .apply();
                                Intent intent = new Intent(MainActivity.this, EventsActivity.class);
                                Bundle bundle = new Bundle();
                                bundle.putString("userId", serverUserId);
                                bundle.putString("username", username);
                                bundle.putString("email", email);
                                bundle.putBoolean("isAdmin", serverIsAdmin);
                                intent.putExtras(bundle);
                                startActivity(intent);
                                finish();
                            }
                        });
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, getString(R.string.korisnikPostoji), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, getString(R.string.greskaServer), Toast.LENGTH_SHORT).show();
                        }
                    });
                } finally {
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                }
            }
        });
        t1.start();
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
