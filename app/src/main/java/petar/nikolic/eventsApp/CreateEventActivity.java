package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class CreateEventActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    int kapacitet = 0;
    private String userId;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getStringExtra("userId");

        Spinner spinner = findViewById(R.id.spinnerKategorija);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.kategorijeSpinner, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);


        EditText etNaziv = findViewById(R.id.unosNazivaCreateEvent);
        EditText etOpis = findViewById(R.id.opisDogadjajaCreateEvent);
        EditText etLokacija = findViewById(R.id.unosLokacijeCreateEvent);
        EditText etDatum = findViewById(R.id.unosDatumaCreateEvent);
        EditText etKapacitet = findViewById(R.id.unosKapaciteta);
        CheckBox cbPromoted = findViewById(R.id.checkBoxPromoted);
        Button btnKreiraj = findViewById(R.id.btnKreiraj);


        cbPromoted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            etKapacitet.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked) kapacitet=0;
        });


        btnKreiraj.setOnClickListener(v -> {

            String naziv = etNaziv.getText().toString().trim();
            String opis = etOpis.getText().toString().trim();
            String lokacija = etLokacija.getText().toString().trim();
            String datum = etDatum.getText().toString().trim();


            String selektovanaKategorija = spinner.getSelectedItem().toString().trim();
            String kategorija = selektovanaKategorija;

            if (selektovanaKategorija.equalsIgnoreCase("Stand-up & Theater") ||
                    selektovanaKategorija.equalsIgnoreCase("Stand-up And Theater") ||
                    selektovanaKategorija.contains("Stand-Up")) {
                kategorija = "Stand-Up & Theater";
            } else if (selektovanaKategorija.equalsIgnoreCase("Concert") || selektovanaKategorija.equalsIgnoreCase("Koncert")) {
                kategorija = "Concert";
            } else if (selektovanaKategorija.equalsIgnoreCase("Festival")) {
                kategorija = "Festival";
            } else if (selektovanaKategorija.equalsIgnoreCase("Party") || selektovanaKategorija.equalsIgnoreCase("Žurka")) {
                kategorija = "Party";
            } else if (selektovanaKategorija.equalsIgnoreCase("Sport")) {
                kategorija = "Sport";
            } else if (selektovanaKategorija.equalsIgnoreCase("Exhibition") || selektovanaKategorija.equalsIgnoreCase("Izložba")) {
                kategorija = "Exhibition";
            }

            if (naziv.isEmpty() || lokacija.isEmpty() || datum.isEmpty()) {
                Toast.makeText(this, getString(R.string.popuniteSva), Toast.LENGTH_SHORT).show();
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            sdf.setLenient(false);

            try {
                sdf.parse(datum);
            } catch (ParseException e) {
                etDatum.setError(getString(R.string.formatDatuma));
                Toast.makeText(this, getString(R.string.neispravanDatum), Toast.LENGTH_SHORT).show();
                return;
            }

            int promoted = cbPromoted.isChecked() ? 1 : 0;
            final String konacnaKategorija = kategorija;

            if (cbPromoted.isChecked()) {
                String kapString = etKapacitet.getText().toString().trim();
                if (kapString.isEmpty() || Integer.parseInt(kapString) <= 0) {
                    Toast.makeText(this, getString(R.string.validanKapacitet), Toast.LENGTH_SHORT).show();
                    return;
                }
                kapacitet = Integer.parseInt(kapString);
            }
            else{
                kapacitet=0;
            }

            Thread networkThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    HttpURLConnection urlConnection = null;
                    try{
                        URL url = new URL(SERVER_URL_BASE + "/events");
                        urlConnection = (HttpURLConnection) url.openConnection();
                        urlConnection.setRequestMethod("POST");
                        urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                        urlConnection.setRequestProperty("Accept", "application/json");
                        urlConnection.setDoOutput(true);
                        urlConnection.setDoInput(true);

                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("name", naziv);
                        jsonObject.put("description", opis);
                        jsonObject.put("location", lokacija);
                        jsonObject.put("eventTime", datum);
                        jsonObject.put("category", konacnaKategorija);
                        jsonObject.put("promoted", cbPromoted.isChecked());
                        jsonObject.put("capacity", kapacitet);

                        DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
                        os.writeBytes(jsonObject.toString());
                        os.flush();
                        os.close();

                        int responseCode = urlConnection.getResponseCode();
                        if (responseCode == HttpURLConnection.HTTP_OK){
                            BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = br.readLine()) != null)
                            {
                                sb.append(line).append("\n");
                            }
                            br.close();
                            JSONObject responseJson = new JSONObject(sb.toString());
                            final String serverEventId = responseJson.getString("_id");
                            int promotedInt = cbPromoted.isChecked() ? 1 : 0;

                            // UPISUJEMO U LOKALNU BAZU SA SERVER_ID I POPRAVLJENOM KATEGORIJOM
                            final boolean isInserted = dbHelper.insertOrUpdateEvent(serverEventId, naziv, opis, lokacija, datum,
                                    konacnaKategorija, promotedInt, kapacitet, 0, 0.0, 0);

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isInserted)
                                    {
                                        Toast.makeText(CreateEventActivity.this, getString(R.string.uspesnoKreiran), Toast.LENGTH_SHORT).show();
                                        finish();
                                    }
                                    else{
                                        Toast.makeText(CreateEventActivity.this, getString(R.string.dogadjajUspesanUpisNeuspesan), Toast.LENGTH_SHORT).show();
                                        finish();
                                    }
                                }
                            });
                        }
                        else{
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(CreateEventActivity.this, getString(R.string.serverOdbioKreiranje), Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    } catch(Exception e){
                        e.printStackTrace();
                        runOnUiThread(new Runnable(){
                            @Override
                            public void run() {
                                Toast.makeText(CreateEventActivity.this, getString(R.string.serverOdbioKreiranje), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } finally{
                        if (urlConnection != null)
                        {
                            urlConnection.disconnect();
                        }
                    }
                }
            });
            networkThread.start();
        });
    }

    private int ikonicaZaDogadjaj(String category) {
        if (category == null) {
            return R.drawable.party;
        }
        if (category.toLowerCase().contains("stand-up") || category.toLowerCase().contains("theater")) {
            return R.drawable.standup_theater;
        } else if (category.equals("Concert")) {
            return R.drawable.concert;
        } else if (category.equals("Exhibition")) {
            return R.drawable.exhibition;
        } else if (category.equals("Festival")) {
            return R.drawable.festival;
        } else if (category.equals("Party")) {
            return R.drawable.party;
        } else if (category.equals("Sport")) {
            return R.drawable.sport;
        } else {
            return R.drawable.party;
        }
    }
}