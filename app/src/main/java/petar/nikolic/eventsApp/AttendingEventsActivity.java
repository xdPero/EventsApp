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
import java.util.ArrayList;
import java.util.List;

public class AttendingEventsActivity extends AppCompatActivity {

    private ListView lvUpcoming, lvPast;
    private TextView tvHeaderUpcoming, tvHeaderPast, tvEmpty;
    private AttendingEventAdapter upcomingAdapter, pastAdapter;

    private DatabaseHelper dbHelper;
    private int localUserId;
    private String serverUserId;
    private String username;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attending_events);

        dbHelper = new DatabaseHelper(this);
        serverUserId = getIntent().getStringExtra("userId");
        username = getIntent().getStringExtra("username");
        if (username != null) {
            localUserId = dbHelper.getUserIdByUsername(username);
        } else {
            localUserId = getIntent().getIntExtra("localUserId", -1);
        }

        lvUpcoming = findViewById(R.id.listaPredstojecihDogadjaja);
        lvPast = findViewById(R.id.listaProslihDogadjaja);
        tvHeaderUpcoming = findViewById(R.id.predstojeciDogadjaji);
        tvHeaderPast = findViewById(R.id.prosliDogadjaji);
        tvEmpty = findViewById(R.id.nemaElemenata);

        upcomingAdapter = new AttendingEventAdapter(this, serverUserId);
        pastAdapter = new AttendingEventAdapter(this, serverUserId);
        lvUpcoming.setAdapter(upcomingAdapter);
        lvPast.setAdapter(pastAdapter);

        lvUpcoming.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) upcomingAdapter.getItem(position);
                Intent intent = new Intent(AttendingEventsActivity.this, EventDetailsActivity.class);
                intent.putExtra("eventId", selectedEvent.getId());
                intent.putExtra("userId", serverUserId);
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });

        lvPast.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) pastAdapter.getItem(position);
                Intent intent = new Intent(AttendingEventsActivity.this, EventDetailsActivity.class);
                intent.putExtra("eventId", selectedEvent.getId());
                intent.putExtra("userId", serverUserId);
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });

        fetchAttendanceFromServer();
    }

    // Udara GET /attendance/:userId, parsira odgovor, upisuje u lokalnu bazu,
    // pa poziva setupData() koji čita iz baze i puni liste.
    private void fetchAttendanceFromServer() {
        if (serverUserId == null || serverUserId.isEmpty()) {
            setupData();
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

                        // Prolazimo kroz sve attendance zapise i upisujemo u lokalnu bazu
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject record = jsonArray.getJSONObject(i);
                            String commitment = record.optString("commitment", "");

                            // Svaki zapis ima populate-ovani event objekat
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

                            // Dohvatamo lokalni ID tek upisanog događaja
                            int localEventId = dbHelper.getLocalEventIdByServerId(serverEventId);
                            if (localEventId == -1) continue;

                            // Na osnovu commitment vrednosti postavljamo status u bazi
                            if ("PRISUSTVUJE".equalsIgnoreCase(commitment)) {
                                dbHelper.setAttendingStatus(localUserId, localEventId,
                                        promoted == 1, capacity, numberOfAttendees);
                            } else if ("ZAINTERESOVAN".equalsIgnoreCase(commitment)) {
                                dbHelper.setInterestedStatus(localUserId, localEventId);
                            }
                        }
                    } else {
                        android.util.Log.e("AttendingActivity",
                                "Server vratio kod: " + responseCode);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (urlConnection != null) urlConnection.disconnect();
                }

                // Bez obzira na rezultat mrežnog poziva, prikazujemo šta imamo lokalno
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        setupData();
                    }
                });
            }
        });
        networkThread.start();
    }

    private void setupData() {
        List<Event> upcomingList = new ArrayList<>();
        List<Event> pastList = new ArrayList<>();

        List<Event> dbAttendingEvents = dbHelper.getAttendingEventsForUser(localUserId);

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
        fetchAttendanceFromServer();
    }
}