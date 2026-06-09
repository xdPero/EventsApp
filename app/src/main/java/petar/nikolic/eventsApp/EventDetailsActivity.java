package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {

    private Event currentEvent;
    private DatabaseHelper dbHelper;

    private String serverUserId;
    private int localUserId;
    private int eventId;
    private int free;

    private TextView tvFreeSlots;
    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);
        dbHelper = new DatabaseHelper(this);
        eventId = getIntent().getIntExtra("eventId", -1);
        serverUserId = getIntent().getStringExtra("userId");
        String username = getIntent().getStringExtra("username");
        localUserId = getIntent().getIntExtra("localUserId", -1);


        android.util.Log.e(
                "DEBUG_ACTIVITY",
                "eventId = " + eventId);

        android.util.Log.e(
                "DEBUG_ACTIVITY",
                "serverUserId = " + serverUserId);

        android.util.Log.e(
                "DEBUG_ACTIVITY",
                "username = " + username);

        android.util.Log.e(
                "DEBUG_ACTIVITY",
                "localUserId = " + localUserId);



        // Ako lokalni ID nije stigao direktno, potraži preko username-a
        if (localUserId == -1 && username != null && !username.isEmpty()) {
            localUserId = dbHelper.getUserIdByUsername(username);
        }

        android.util.Log.e("DEBUG_INTENT", "PRIMIO serverUserId = " + serverUserId + " | localUserId = " + localUserId);

        currentEvent = dbHelper.getEventById(eventId);

        if (currentEvent != null) {
            setupUI();
        } else {
            Toast.makeText(this, R.string.greskaUcitavanje, Toast.LENGTH_SHORT).show();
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

        long expirationTime =
                getSharedPreferences(
                        "exclusive_event",
                        MODE_PRIVATE)
                        .getLong(
                                "expirationTime",
                                0);

        String exclusiveName =
                getSharedPreferences(
                        "exclusive_event",
                        MODE_PRIVATE)
                        .getString(
                                "eventName",
                                "");

        if(currentEvent.getName().equals(exclusiveName))
        {
            if(System.currentTimeMillis() > expirationTime)
            {
                btnAtt.setEnabled(false);
                btnAtt.setText("ISTEKAO ROK");
            }
        }

        iv.setImageResource(currentEvent.getImageResId());
        tvTitle.setText(currentEvent.getName());
        tvDesc.setText(currentEvent.getDescription());
        tvCat.setText(currentEvent.getCategory());
        tvLocDate.setText(currentEvent.getLocation());
        tvTime.setText(currentEvent.getDateTime());

        if (currentEvent.getRatingCount() == 0) {
            tvRating.setText(getString(R.string.nemaOcena));
        } else {
            String formatiran = String.format(Locale.US, "%.2f", currentEvent.getAvgRating());
            String text = getString(R.string.prosecnaOcena, formatiran, currentEvent.getRatingCount());
            tvRating.setText(text);
        }
        updateCapacityUI();

        btnInt.setOnClickListener(v -> saljiPrisustvoNaServer("ZAINTERESOVAN"));
        btnAtt.setOnClickListener(v -> saljiPrisustvoNaServer("PRISUSTVUJE"));
    }

    private void updateCapacityUI() {
        if (currentEvent.getIsPromoted()) {
            tvFreeSlots.setVisibility(View.VISIBLE);
            free = currentEvent.getCapacity() - currentEvent.getAttendingCount();
            String slobodnoMesta = getString(R.string.slobodnihMjesta) + free + "/" + currentEvent.getCapacity();
            tvFreeSlots.setText(slobodnoMesta);
        } else {
            tvFreeSlots.setVisibility(View.GONE);
        }
    }

    private void saljiPrisustvoNaServer(final String tipStatusa) {

        android.util.Log.e("ATTENDING_DEBUG", "Kliknut " + tipStatusa);

        long expirationTime =
                getSharedPreferences(
                        "exclusive_event",
                        MODE_PRIVATE)
                        .getLong(
                                "expirationTime",
                                0);

        String exclusiveName =
                getSharedPreferences(
                        "exclusive_event",
                        MODE_PRIVATE)
                        .getString(
                                "eventName",
                                "");

        if (currentEvent.getName().equals(exclusiveName)
                && System.currentTimeMillis() > expirationTime)
        {
            Toast.makeText(
                            this,
                            "Vrijeme za prijavu je isteklo",
                            Toast.LENGTH_SHORT)
                    .show();

            return;
        }

        final String serverEventId =
                dbHelper.getServerEventIdByLocalId(eventId);

        android.util.Log.e(
                "MOJ_LOG",
                "--- PROVERA IDENTIFIKATORA PRE SLANJA ---");

        android.util.Log.e(
                "MOJ_LOG",
                "localUserId: " + localUserId);

        android.util.Log.e(
                "MOJ_LOG",
                "serverUserId: " + serverUserId);

        android.util.Log.e(
                "MOJ_LOG",
                "localEventId (eventId): " + eventId);

        android.util.Log.e(
                "MOJ_LOG",
                "serverEventId: " + serverEventId);

        android.util.Log.e(
                "ATTENDING_DEBUG",
                "local eventId = " + eventId);

        android.util.Log.e(
                "ATTENDING_DEBUG",
                "server eventId = " + serverEventId);

        android.util.Log.e(
                "ATTENDING_DEBUG",
                "server userId = " + serverUserId);

        android.util.Log.e(
                "ATTENDING_DEBUG",
                "local userId = " + localUserId);

        if (localUserId == -1
                || serverUserId == null
                || serverEventId == null
                || serverUserId.isEmpty()
                || serverEventId.isEmpty())
        {
            Toast.makeText(
                            this,
                            "Greška: Identifikatori korisnika ili događaja nisu ispravni!",
                            Toast.LENGTH_SHORT)
                    .show();

            return;
        }

        String trenutniStatus =
                dbHelper.getUserAttendanceStatus(
                        localUserId,
                        eventId);

        if ("PRISUSTVUJE".equals(trenutniStatus))
        {
            Toast.makeText(
                            this,
                            getString(R.string.vecPrijavljeni),
                            Toast.LENGTH_SHORT)
                    .show();

            return;
        }

        if ("ZAINTERESOVAN".equals(trenutniStatus)
                && tipStatusa.equals("ZAINTERESOVAN"))
        {
            Toast.makeText(
                            this,
                            getString(R.string.vecZainteresovan),
                            Toast.LENGTH_SHORT)
                    .show();

            return;
        }

        if (tipStatusa.equals("PRISUSTVUJE")
                && currentEvent.getIsPromoted()
                && (currentEvent.getCapacity()
                - currentEvent.getAttendingCount()) <= 0)
        {
            Toast.makeText(
                            this,
                            getString(R.string.nemaSlobodnih),
                            Toast.LENGTH_SHORT)
                    .show();

            return;
        }

        Thread networkThread = new Thread(new Runnable() {

            @Override
            public void run() {

                android.util.Log.e(
                        "ATTENDING_DEBUG",
                        "THREAD START");

                HttpURLConnection urlConnection = null;

                try {

                    URL url =
                            new URL(
                                    SERVER_URL_BASE
                                            + "/attendance");

                    urlConnection =
                            (HttpURLConnection)
                                    url.openConnection();

                    urlConnection.setRequestMethod(
                            "POST");

                    urlConnection.setRequestProperty(
                            "Content-Type",
                            "application/json;charset=UTF-8");

                    urlConnection.setRequestProperty(
                            "Accept",
                            "application/json");

                    urlConnection.setDoOutput(true);
                    urlConnection.setDoInput(true);

                    JSONObject jsonObject =
                            new JSONObject();

                    android.util.Log.e(
                            "ATTENDING_DEBUG",
                            "pravim JSON");

                    jsonObject.put(
                            "userId",
                            serverUserId);

                    jsonObject.put(
                            "eventId",
                            serverEventId);

                    jsonObject.put(
                            "commitment",
                            tipStatusa);

                    android.util.Log.e(
                            "ATTENDING_DEBUG",
                            jsonObject.toString());

                    DataOutputStream os =
                            new DataOutputStream(
                                    urlConnection.getOutputStream());

                    os.writeBytes(
                            jsonObject.toString());

                    os.flush();
                    os.close();

                    int responseCode =
                            urlConnection.getResponseCode();

                    android.util.Log.e(
                            "ATTENDING_DEBUG",
                            "responseCode = "
                                    + responseCode);

                    if (responseCode == HttpURLConnection.HTTP_OK
                            || responseCode == HttpURLConnection.HTTP_CREATED)
                    {
                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {

                                if (tipStatusa.equals("ZAINTERESOVAN"))
                                {
                                    boolean uspeh =
                                            dbHelper.setInterestedStatus(
                                                    localUserId,
                                                    eventId);

                                    if (uspeh)
                                    {
                                        Toast.makeText(
                                                        EventDetailsActivity.this,
                                                        getString(R.string.dodatZainteresovane),
                                                        Toast.LENGTH_SHORT)
                                                .show();
                                    }

                                    finish();
                                }
                                else
                                {
                                    String rezultat =
                                            dbHelper.setAttendingStatus(
                                                    localUserId,
                                                    eventId,
                                                    currentEvent.getIsPromoted(),
                                                    currentEvent.getCapacity(),
                                                    currentEvent.getAttendingCount());

                                    android.util.Log.e(
                                            "ATTENDING_DEBUG",
                                            "rezultat = " + rezultat);

                                    if ("SUCCESS".equals(rezultat))
                                    {
                                        Toast.makeText(
                                                        EventDetailsActivity.this,
                                                        getString(R.string.uspesnaPrijava),
                                                        Toast.LENGTH_SHORT)
                                                .show();
                                    }

                                    finish();
                                }
                            }
                        });
                    }
                    else
                    {
                        runOnUiThread(() ->
                                Toast.makeText(
                                                EventDetailsActivity.this,
                                                "Server odbio registraciju. Kod: "
                                                        + responseCode,
                                                Toast.LENGTH_SHORT)
                                        .show());
                    }

                }
                catch (Exception e)
                {
                    android.util.Log.e(
                            "ATTENDING_DEBUG",
                            "GRESKA",
                            e);

                    runOnUiThread(() ->
                            Toast.makeText(
                                            EventDetailsActivity.this,
                                            "Mrežna greška!",
                                            Toast.LENGTH_SHORT)
                                    .show());
                }
                finally
                {
                    if (urlConnection != null)
                    {
                        urlConnection.disconnect();
                    }
                }
            }
        });

        networkThread.start();
    }
}