package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class AttendingEventsActivity extends AppCompatActivity {

    private ListView lvUpcoming, lvPast;
    private TextView tvHeaderUpcoming, tvHeaderPast, tvEmpty;
    private AttendingEventAdapter upcomingAdapter, pastAdapter;

    private DatabaseHelper dbHelper;
    private int userId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attending_events);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("userId", -1);



        lvUpcoming = findViewById(R.id.listaPredstojecihDogadjaja);
        lvPast = findViewById(R.id.listaProslihDogadjaja);
        tvHeaderUpcoming = findViewById(R.id.predstojeciDogadjaji);
        tvHeaderPast = findViewById(R.id.prosliDogadjaji);
        tvEmpty = findViewById(R.id.nemaElemenata);


        upcomingAdapter = new AttendingEventAdapter(this, userId);
        pastAdapter = new AttendingEventAdapter(this, userId);

        lvUpcoming.setAdapter(upcomingAdapter);
        lvPast.setAdapter(pastAdapter);


        lvUpcoming.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) upcomingAdapter.getItem(position);
                Intent intent = new Intent(AttendingEventsActivity.this, EventDetailsActivity.class);
                intent.putExtra("eventId", selectedEvent.getId());
                intent.putExtra("userId", userId);
                startActivity(intent);
            }
        });

        lvPast.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) pastAdapter.getItem(position);
                Intent intent = new Intent(AttendingEventsActivity.this, EventDetailsActivity.class);
                intent.putExtra("eventId", selectedEvent.getId());
                intent.putExtra("userId", userId);
                startActivity(intent);
            }
        });

        setupData();
    }

    private void setupData() {
        List<Event> upcomingList = new ArrayList<>();
        List<Event> pastList = new ArrayList<>();

        List<Event> dbAttendingEvents = dbHelper.getAttendingEventsForUser(userId);

        for (Event e : dbAttendingEvents) {
            if (e.isPast(e.getDateTime())) {
                pastList.add(e);
            } else {
                upcomingList.add(e);
            }
        }


        if (dbAttendingEvents.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(getString(R.string.bezPrijavljenih));
            hideAll();
            return;
        } else {
            tvEmpty.setVisibility(View.GONE);
        }

        if (upcomingList.isEmpty()) {
            tvHeaderUpcoming.setVisibility(View.GONE);
            lvUpcoming.setVisibility(View.GONE);
        } else {
            tvHeaderUpcoming.setVisibility(View.VISIBLE);
            lvUpcoming.setVisibility(View.VISIBLE);
            upcomingAdapter.setEvents(upcomingList);
        }

        if (pastList.isEmpty()) {
            tvHeaderPast.setVisibility(View.GONE);
            lvPast.setVisibility(View.GONE);
        } else {
            tvHeaderPast.setVisibility(View.VISIBLE);
            lvPast.setVisibility(View.VISIBLE);
            pastAdapter.setEvents(pastList);
        }
    }

    private void hideAll() {
        tvHeaderUpcoming.setVisibility(View.GONE);
        lvUpcoming.setVisibility(View.GONE);
        tvHeaderPast.setVisibility(View.GONE);
        lvPast.setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupData();
    }
}