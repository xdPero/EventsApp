package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class EventsActivity extends AppCompatActivity
{
    String username;
    String email;
    int userId;



    public void myEventsPritisnut(View v) {
        MyEvents fragment = new MyEvents();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.kontejnerFragmenata, fragment)
                .addToBackStack(null)
                .commit();
    }

    public void interestedEventsClick(View v)
    {
        Intent intent = new Intent(EventsActivity.this, InterestedEventsActivity.class);
        intent.putExtra("userId", userId);
        startActivity(intent);
    }
    public void attendingEventsClick(   View v)
    {
        Intent intent = new Intent(EventsActivity.this, AttendingEventsActivity.class);
        intent.putExtra("userId", userId);
        startActivity(intent);
    }
    public void myProfileClick(View v)
    {
        Intent intent = new Intent(EventsActivity.this, ProfileActivity.class);
        intent.putExtra("username",username);
        intent.putExtra("userId", userId);
        intent.putExtra("email",email);
        startActivity(intent);

    }
    public void eventsButtonClick(View v)
    {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.kontejnerFragmenata);

        if (fragment != null)
        {
            getSupportFragmentManager().beginTransaction().remove(fragment).commit();
        }
        EventsFragment eventsFrag = new EventsFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.kontejnerFragmenata, eventsFrag).commit();


    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);
        TextView welcomeUserText = findViewById(R.id.loggedUser);
        username = getIntent().getStringExtra("username");
        email = getIntent().getStringExtra("email");
        userId = getIntent().getIntExtra("userId", -1);
        welcomeUserText.setText(username);

        EventsFragment fragment = new EventsFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.kontejnerFragmenata, fragment).commit();


    }
    public void onBackPressed() {
            Toast.makeText(this, getString(R.string.vecPrijavljeniActivity), Toast.LENGTH_SHORT).show();
        }




}