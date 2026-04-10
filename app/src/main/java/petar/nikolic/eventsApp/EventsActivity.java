package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

public class EventsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        TextView welcomeUserText = findViewById(R.id.loggedUser);
        String username = getIntent().getStringExtra("username");
        welcomeUserText.setText(username);


    }
}