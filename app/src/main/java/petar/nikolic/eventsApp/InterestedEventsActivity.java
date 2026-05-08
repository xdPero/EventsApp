package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

public class InterestedEventsActivity extends AppCompatActivity {

    private ListView listView;
    private EventAdapter adapter;
    private TextView tvEmptyMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interested_events);

        listView = findViewById(R.id.InterestedEventsList);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        adapter = new EventAdapter(this);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) adapter.getItem(position);
                Intent intent = new Intent(InterestedEventsActivity.this, EventDetailsActivity.class);
                intent.putExtra("event_name", selectedEvent.getName());
                startActivity(intent);
            }
        });
        updateUI();
    }


    private void updateUI() {
        List<Event> data = AppData.interestedEvents;

        if (data.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE); //
            listView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            adapter.setEvents(data);
        }
    }
}