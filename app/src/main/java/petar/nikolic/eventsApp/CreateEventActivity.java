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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class CreateEventActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    int kapacitet;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        dbHelper = new DatabaseHelper(this);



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
        });


        btnKreiraj.setOnClickListener(v -> {

            String naziv = etNaziv.getText().toString().trim();
            String opis = etOpis.getText().toString().trim();
            String lokacija = etLokacija.getText().toString().trim();
            String datum = etDatum.getText().toString().trim();
            String kategorija = spinner.getSelectedItem().toString();

            if (naziv.isEmpty() || lokacija.isEmpty() || datum.isEmpty()) {
                Toast.makeText(this, "Popunite sva obavezna polja.", Toast.LENGTH_SHORT).show();
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            sdf.setLenient(false);

            try {
                sdf.parse(datum);
            } catch (ParseException e) {
                etDatum.setError("Format mora biti dd.MM.yyyy HH:mm (npr. 25.05.2026 19:00)");
                Toast.makeText(this, "Neispravan format datuma!", Toast.LENGTH_SHORT).show();
                return;
            }

            int promoted = cbPromoted.isChecked() ? 1 : 0;


            if (cbPromoted.isChecked()) {
                String kapString = etKapacitet.getText().toString().trim();


                if (kapString.isEmpty() || Integer.parseInt(kapString) <= 0) {
                    Toast.makeText(this, "Unesite ispravan kapacitet.", Toast.LENGTH_SHORT).show();
                    return;
                }

                kapacitet = Integer.parseInt(kapString);
            }

            boolean isInserted = dbHelper.insertEvent(naziv, opis, lokacija, datum, kategorija, promoted, kapacitet);
            if(isInserted)
            {
                Toast.makeText(this, "Događaj uspešno kreiran", Toast.LENGTH_SHORT).show();
            }
            else
            {
                Toast.makeText(this, "Greška pri upisu u bazu", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }

    private int ikonicaZaDogadjaj(String category) {
        switch (category) {
            case "Concert": return R.drawable.concert;
            case "Exhibition": return R.drawable.exhibition;
            case "Festival": return R.drawable.festival;
            case "Party": return R.drawable.party;
            case "Sport": return R.drawable.sport;
            case "Stand-Up & Theater": return R.drawable.standup_theater;
            default: return R.drawable.party;
        }
    }
}