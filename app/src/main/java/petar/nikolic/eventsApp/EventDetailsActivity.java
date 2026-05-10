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
    int free;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);


        String eventName = getIntent().getStringExtra("event_name");
        currentEvent = AppData.findByName(eventName);

        if (currentEvent != null) {
            setupUI();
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
        TextView tvFreeSlots = findViewById(R.id.slobodnaMesta);

        Button btnInt = findViewById(R.id.btnInterested);
        Button btnAtt = findViewById(R.id.btnAttending);

        iv.setImageResource(currentEvent.getImageResId());
        tvTitle.setText(currentEvent.getName());
        tvDesc.setText(currentEvent.getDescription());
        tvCat.setText(currentEvent.getCategory());
        tvLocDate.setText(currentEvent.getLocation());
        tvTime.setText(currentEvent.getDateTime());


        if (currentEvent.getRatingCount() == 0) {
            tvRating.setText("Još uvek nema ocena");
        } else {

            String text = "Prosečna ocena: " + currentEvent.getAvgRating() + " (" + currentEvent.getRatingCount() + " ocena)";
            tvRating.setText(text);
        }


        if (currentEvent.getIsPromoted()) {
            tvFreeSlots.setVisibility(View.VISIBLE);
            free = currentEvent.getCapacity() - currentEvent.getAttendingCount();
            String slobodnoMesta = "Slobodnih mesta: " + free + "/" + currentEvent.getCapacity();
            tvFreeSlots.setText(slobodnoMesta);
        } else {
            tvFreeSlots.setVisibility(View.GONE);
        }
        btnInt.setOnClickListener(v -> {
            if(!AppData.interestedEvents.contains(currentEvent)) {
                AppData.interestedEvents.add(currentEvent);
            }
            Toast.makeText(this, "Dodat u zainteresovane.", Toast.LENGTH_SHORT).show();
        });

        btnAtt.setOnClickListener(v -> {
            if(!AppData.attendingEvents.contains(currentEvent)) {
                if (free == 0) {
                    Toast.makeText(this, "Nema vise slobodnih mjesta za dati dogadjaj", Toast.LENGTH_SHORT).show();
                } else {
                    currentEvent.setAttendingCount(currentEvent.getAttendingCount() + 1);
                    free = currentEvent.getCapacity() - currentEvent.getAttendingCount();
                    Toast.makeText(this, "Prijavili ste se na događaj.", Toast.LENGTH_SHORT).show();
                    AppData.attendingEvents.add(currentEvent);
                }
            }
            else
            {
                Toast.makeText(this, "Vec ste prijavljeni na ovaj događaj", Toast.LENGTH_SHORT).show();
            }

        });
    }
}