package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;


import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

public class CreateEventActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);


        Spinner spinner = findViewById(R.id.spinnerKategorija);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.kategorijeSpinner, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);


        CheckBox cbPromoted = findViewById(R.id.checkBoxPromoted);
        EditText unosKapaciteta = findViewById(R.id.unosKapaciteta);

        cbPromoted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            unosKapaciteta.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });


        findViewById(R.id.btnKreiraj).setOnClickListener(v -> {

            String naziv = ((EditText)findViewById(R.id.unosNazivaCreateEvent)).getText().toString();
            String kategorija = spinner.getSelectedItem().toString();

            if (naziv.isEmpty()) {
                Toast.makeText(this, "Popunite sva obavezna polja.", Toast.LENGTH_SHORT).show();
                return;
            }


            Event noviEvent;
            if (cbPromoted.isChecked()) {
                int kap = Integer.parseInt(unosKapaciteta.getText().toString());
                noviEvent = EventFactory.createPromotedEvent(naziv, "Opis...", "Lokacija", "Datum", kategorija, ikonicaZaDogadjaj(kategorija), kap);
            } else {
                noviEvent = EventFactory.createRegularEvent(naziv, "Opis...", "Lokacija", "Datum", kategorija, ikonicaZaDogadjaj(kategorija));
            }
            AppData.allEvents.add(noviEvent);
            finish();
        });
    }

    private int ikonicaZaDogadjaj(String category) {
        switch (category) {
            case "Concert":
                return R.drawable.concert;
            case "Exhibition":
                return R.drawable.exhibition;
            case "Festival":
                return R.drawable.festival;
            case "Party":
                return R.drawable.party;
            case "Sport":
                return R.drawable.sport;
            case "Stand-Up & Theater":
                return R.drawable.standup_theater;
            default:
                return R.drawable.party;
        }
    }


}