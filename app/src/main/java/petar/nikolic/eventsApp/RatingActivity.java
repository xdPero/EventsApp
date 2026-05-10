package petar.nikolic.eventsApp;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;

public class RatingActivity extends AppCompatActivity {

    private TextView tvEventName;
    private Button btnPotvrdi;
    private List<ImageButton> starButtons;
    private int selectedRating = 0;
    private Event currentEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        String eventName = getIntent().getStringExtra("event_name");
        currentEvent = AppData.findByName(eventName);

        tvEventName = findViewById(R.id.tvRatingEventName);
        tvEventName.setText(eventName);

        btnPotvrdi = findViewById(R.id.btnPotvrdiOcenu);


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
                Toast.makeText(this, "Odaberite ocenu pre potvrde.", Toast.LENGTH_SHORT).show();
            } else if (currentEvent != null) {
                currentEvent.addRating(selectedRating);
                Toast.makeText(this, "Ocena je sačuvana.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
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