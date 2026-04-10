package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class EventsActivity extends AppCompatActivity {

    public void myEventsPritisnut(View v)
    {
        MyEvents fragment = new MyEvents();
        getSupportFragmentManager().beginTransaction().replace(R.id.kontejnerFragmenata, fragment).commit();
        TextView nue = findViewById(R.id.labelNakonLogovanja);
        nue.setVisibility(View.INVISIBLE);
    }

    public void interestedEventsClick(View v)
    {
        Intent intent = new Intent(EventsActivity.this, InterestedEventsActivity.class);
        startActivity(intent);
    }
    public void attendingEventsClick(View v)
    {
        Intent intent = new Intent(EventsActivity.this, AttendingEventsActivity.class);
        startActivity(intent);
    }
    public void myProfileClick(View v)
    {
        //zasad verzija
        Intent intent = new Intent(EventsActivity.this, ProfileActivity.class);
        intent.putExtra("username","admin");
        intent.putExtra("email","admin@gmail.com");
        startActivity(intent);

    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        TextView welcomeUserText = findViewById(R.id.loggedUser);
        String username = getIntent().getStringExtra("username");
        welcomeUserText.setText(username);


    }
}