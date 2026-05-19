package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class EventDetailsActivity extends AppCompatActivity {

    private Event currentEvent;
    private DatabaseHelper dbHelper;
    private int userId;
    private int eventId;
    private int free;

    private TextView tvFreeSlots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);
        dbHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("userId", -1);
        eventId = getIntent().getIntExtra("eventId", -1);

        String eventName = getIntent().getStringExtra("event_name");
        currentEvent = dbHelper.getEventById(eventId);

        if (currentEvent != null) {
            setupUI();
        }
        else
        {
            Toast.makeText(this, "Greska pri ucitavanju dogadjaja", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupUI() {
        ImageView iv = findViewById(R.id.slikaEventa);
        TextView tvTitle = findViewById(R.id.imeDogadjajaLista);
        TextView tvDesc = findViewById(R.id.opisDogadjaja);
        TextView tvCat = findViewById(R.id.tipDogadjaja);
        TextView tvLocDate = findViewById(R.id.mestoDogadjaja);
        TextView tvTime = findViewById(R.id.datumDogadjaja);


        TextView tvRating = findViewById(R.id.oceneDogadjaj);
        tvFreeSlots = findViewById(R.id.slobodnaMesta);

        Button btnInt = findViewById(R.id.btnInterested);
        Button btnAtt = findViewById(R.id.btnAttending);

        iv.setImageResource(currentEvent.getImageResId());
        tvTitle.setText(currentEvent.getName());
        tvDesc.setText(currentEvent.getDescription());
        tvCat.setText(currentEvent.getCategory());
        tvLocDate.setText(currentEvent.getLocation());
        tvTime.setText(currentEvent.getDateTime());


        if (currentEvent.getRatingCount() == 0) {
            tvRating.setText(getString(R.string.nemaOcena)); // ovo treba da se ispravi
        } else {

            String text = "Prosečna ocena: " + currentEvent.getAvgRating() + " (" + currentEvent.getRatingCount() + " ocena)";
            tvRating.setText(text);
        }
        updateCapacityUI();


        if (currentEvent.getIsPromoted()) {
            tvFreeSlots.setVisibility(View.VISIBLE);
            free = currentEvent.getCapacity() - currentEvent.getAttendingCount();
            String slobodnoMesta = "Slobodnih mesta: " + free + "/" + currentEvent.getCapacity();
            tvFreeSlots.setText(slobodnoMesta);
        } else {
            tvFreeSlots.setVisibility(View.GONE);
        }
        btnInt.setOnClickListener(v -> {
            boolean uspeh = dbHelper.setInterestedStatus(userId, eventId);
            if(uspeh) {
                Toast.makeText(this, "Dodat u zainteresovane", Toast.LENGTH_SHORT).show();
                finish();
            }
            else
            {
                String status = dbHelper.getUserAttendanceStatus(userId, eventId);
                if ("PRISUSTVUJE".equals(status)) {
                    Toast.makeText(this, "Već ste prijavljeni da prisustvujete ovom događaju.", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Ovaj događaj se već nalazi u vašoj listi zainteresovanih.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

        });

        btnAtt.setOnClickListener(v -> {
            String rezultat = dbHelper.setAttendingStatus(
                    userId,
                    eventId,
                    currentEvent.getIsPromoted(),
                    currentEvent.getCapacity(),
                    currentEvent.getAttendingCount()
            );

            switch (rezultat) {
                case "SUCCESS":
                    Toast.makeText(this, "Prijavili ste se na događaj.", Toast.LENGTH_SHORT).show();
                    currentEvent.setAttendingCount(currentEvent.getAttendingCount() + 1);
                    updateCapacityUI();
                    break;

                case "ALREADY_ATTENDING":
                    Toast.makeText(this, "Već ste prijavljeni na ovaj događaj.", Toast.LENGTH_SHORT).show();
                    break;

                case "NO_SPOTS":
                    Toast.makeText(this, "Nema više slobodnih mjesta za dati dogadjaj", Toast.LENGTH_SHORT).show();
                    break;

                default:
                    Toast.makeText(this, "Greška prilikom prijave.", Toast.LENGTH_SHORT).show();
                    break;
            }
            finish();
        });
    }

    private void updateCapacityUI() {
        if (currentEvent.getIsPromoted()) {
            tvFreeSlots.setVisibility(View.VISIBLE);
            free = currentEvent.getCapacity() - currentEvent.getAttendingCount();
            String slobodnoMesta = "Slobodnih mesta: " + free + "/" + currentEvent.getCapacity();
            tvFreeSlots.setText(slobodnoMesta);
        } else {
            tvFreeSlots.setVisibility(View.GONE);
        }
    }

}