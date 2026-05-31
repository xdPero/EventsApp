package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class InterestedEventsActivity extends AppCompatActivity {

    private ListView listView;
    private EventAdapter adapter;
    private TextView tvEmptyMessage;

    private String serverUserId;
    private String username;
    private int localUserId;
    private DatabaseHelper dbHelper;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interested_events);

        dbHelper = new DatabaseHelper(this);
        serverUserId = getIntent().getStringExtra("userId");
        username = getIntent().getStringExtra("username");

        if (username != null) {
            localUserId = dbHelper.getUserIdByUsername(username);
        } else {
            localUserId = getIntent().getIntExtra("localUserId", -1);
        }

        listView = findViewById(R.id.InterestedEventsList);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);

        adapter = new EventAdapter(this, localUserId);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) adapter.getItem(position);
                Intent intent = new Intent(InterestedEventsActivity.this, EventDetailsActivity.class);
                intent.putExtra("eventId", selectedEvent.getId());
                intent.putExtra("userId", serverUserId);
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });

        fetchAttendanceFromServer();
    }

    // Udara GET /attendance/:userId, uzima samo ZAINTERESOVAN zapise,
    // upisuje ih u lokalnu bazu i osvežava listu.
    private void fetchAttendanceFromServer() {
        if (serverUserId == null || serverUserId.isEmpty()) {
            updateUI();
            return;
        }

        Thread networkThread = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection urlConnection = null;
                try {
                    URL url = new URL(SERVER_URL_BASE + "/attendance/" + serverUserId);
                    urlConnection = (HttpURLConnection) url.openConnection();
                    urlConnection.setRequestMethod("GET");
                    urlConnection.setRequestProperty("Accept", "application/json");

                    int responseCode = urlConnection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        BufferedReader br = new BufferedReader(
                                new InputStreamReader(urlConnection.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line).append("\n");
                        }
                        br.close();

                        JSONArray jsonArray = new JSONArray(sb.toString());

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject record = jsonArray.getJSONObject(i);
                            String commitment = record.optString("commitment", "");

                            // Nas ovde zanimaju samo zainteresovani zapisi??
                            if (!"ZAINTERESOVAN".equalsIgnoreCase(commitment)) continue;

                            JSONObject eventObj = record.optJSONObject("event");
                            if (eventObj == null) continue;

                            String serverEventId = eventObj.optString("_id", "");
                            String name = eventObj.optString("name", "");
                            String description = eventObj.optString("description", "");
                            String location = eventObj.optString("location", "");
                            String eventTime = eventObj.optString("eventTime", "");
                            String category = eventObj.optString("category", "");
                            int promoted = eventObj.optBoolean("promoted", false) ? 1 : 0;
                            int capacity = eventObj.optInt("capacity", 0);
                            int numberOfAttendees = eventObj.optInt("numberOfAttendees", 0);
                            double averageRating = eventObj.optDouble("averageRating", 0.0);
                            int numberOfRatings = eventObj.optInt("numberOfRatings", 0);

                            if (serverEventId.isEmpty() || name.isEmpty()) continue;

                            // Upisujemo/ažuriramo događaj u lokalnoj bazi
                            dbHelper.insertOrUpdateEvent(serverEventId, name, description, location,
                                    eventTime, category, promoted, capacity,
                                    numberOfAttendees, averageRating, numberOfRatings);

                            // Dohvatimo lokalni ID i postavljamo interested status
                            int localEventId = dbHelper.getLocalEventIdByServerId(serverEventId);
                            if (localEventId == -1) continue;

                            dbHelper.setInterestedStatus(localUserId, localEventId);
                        }
                    } else {
                        android.util.Log.e("InterestedActivity",
                                "Server vratio kod: " + responseCode);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (urlConnection != null) urlConnection.disconnect();
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        updateUI();
                    }
                });
            }
        });
        networkThread.start();
    }

    private void updateUI() {
        List<Event> data = dbHelper.getInterestedEventsForUser(localUserId);

        if (data.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            adapter.setEvents(data);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchAttendanceFromServer();
    }
}