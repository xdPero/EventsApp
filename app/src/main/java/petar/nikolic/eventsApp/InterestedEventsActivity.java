package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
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