package petar.nikolic.eventsApp;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class RatingActivity extends AppCompatActivity {

    private TextView tvEventName;
    private Button btnPotvrdi;
    private List<ImageButton> starButtons;
    private int selectedRating = 0;

    private DatabaseHelper dbHelper;
    private String serverUserId;
    private String serverEventId;
    private int localUserId;
    private int localEventId;
    private Event currentEvent;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);


        serverUserId = getIntent().getStringExtra("userId");
        localEventId = getIntent().getIntExtra("eventId", -1);

        dbHelper = new DatabaseHelper(this);
        currentEvent = dbHelper.getEventById(localEventId);
        serverEventId = dbHelper.getServerEventIdByLocalId(localEventId);

        if (serverUserId != null && !serverUserId.isEmpty()) {
            localUserId = dbHelper.getLocalUserIdByServerId(serverUserId);
        }

        tvEventName = findViewById(R.id.tvRatingEventName);
        btnPotvrdi = findViewById(R.id.btnPotvrdiOcenu);

        if (currentEvent != null) {
            String upis = getString(R.string.oceniDogadjaj) + ": " + currentEvent.getName();
            tvEventName.setText(upis);
        }

        starButtons = new ArrayList<>();
        starButtons.add(findViewById(R.id.btnStar1));
        starButtons.add(findViewById(R.id.btnStar2));
        starButtons.add(findViewById(R.id.btnStar3));
        starButtons.add(findViewById(R.id.btnStar4));
        starButtons.add(findViewById(R.id.btnStar5));

        for (int i = 0; i < starButtons.size(); i++) {
            final int ratingValue = i + 1;
            starButtons.get(i).setOnClickListener(v -> updateStarUI(ratingValue));
        }

        btnPotvrdi.setOnClickListener(v -> {
            if (selectedRating == 0) {
                Toast.makeText(this, getString(R.string.odabirOcena), Toast.LENGTH_SHORT).show();
                return;
            }
            if (serverUserId == null || serverUserId.isEmpty() || serverEventId == null || serverEventId.isEmpty()) {
                Toast.makeText(this, "Greška: nedostaju identifikatori!", Toast.LENGTH_SHORT).show();
                return;
            }
            saljiOcenuNaServer(selectedRating);
        });
    }

    private void saljiOcenuNaServer(int ocena) {
        Thread networkThread = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection urlConnection = null;
                try {
                    URL url = new URL(SERVER_URL_BASE + "/ratings");
                    urlConnection = (HttpURLConnection) url.openConnection();
                    urlConnection.setRequestMethod("POST");
                    urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                    urlConnection.setRequestProperty("Accept", "application/json");
                    urlConnection.setDoOutput(true);
                    urlConnection.setDoInput(true);

                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("userId", serverUserId);
                    jsonObject.put("eventId", serverEventId);
                    jsonObject.put("rating", ocena);

                    DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
                    os.writeBytes(jsonObject.toString());
                    os.flush();
                    os.close();

                    int responseCode = urlConnection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                        String rezultat = dbHelper.insertRating(localUserId, localEventId, ocena);
                        runOnUiThread(() -> {
                            if ("SUCCESS".equals(rezultat) || "ALREADY_RATED".equals(rezultat)) {
                                Toast.makeText(RatingActivity.this, getString(R.string.uspesnaOcena), Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(RatingActivity.this, getString(R.string.greskaOcena), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else if (responseCode == 409) {
                        runOnUiThread(() -> Toast.makeText(RatingActivity.this, getString(R.string.vecOcenjeno), Toast.LENGTH_SHORT).show());
                    } else {
                        runOnUiThread(() -> Toast.makeText(RatingActivity.this, "Server odbio ocenu. Kod: " + responseCode, Toast.LENGTH_SHORT).show());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(RatingActivity.this, getString(R.string.greskaServer), Toast.LENGTH_SHORT).show());
                } finally {
                    if (urlConnection != null) urlConnection.disconnect();
                }
            }
        });
        networkThread.start();
    }

    private void updateStarUI(int rating) {
        selectedRating = rating;
        ColorStateList activeColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.gold));
        ColorStateList inactiveColor = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.gray));
        for (int i = 0; i < starButtons.size(); i++) {
            if (i < rating) {
                starButtons.get(i).setImageTintList(activeColor);
            } else {
                starButtons.get(i).setImageTintList(inactiveColor);
            }
        }
    }
}