package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class EventsActivity extends AppCompatActivity {
    String username;
    String email;
    String userId;
    boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);
        NotificationHelper.createNotificationChannel(this);

        NotificationHelper.showNewEventNotification(
                this,
                "TEST EVENT");


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100);
            }
        }

        Intent serviceIntent =
                new Intent(
                        this,
                        ExclusiveEventService.class);
        startService(serviceIntent);


        TextView welcomeUserText = findViewById(R.id.loggedUser);
        Bundle out = new Bundle();
        EventsFragment fragment = new EventsFragment();

        Bundle primljeniBundle = getIntent().getExtras();
        if (primljeniBundle != null) {
            username = primljeniBundle.getString("username");
            email = primljeniBundle.getString("email");
            userId = primljeniBundle.getString("userId");
            isAdmin = primljeniBundle.getBoolean("isAdmin", false);
        }

        out.putString("userId", userId);
        out.putString("username", username);
        out.putString("email", email);
        out.putBoolean("isAdmin", isAdmin);
        welcomeUserText.setText(username);
        fragment.setArguments(out);
        getSupportFragmentManager().beginTransaction().replace(R.id.kontejnerFragmenata, fragment).commit();

    }

    public void eventsButtonClick(View v) {
        EventsFragment eventsFrag = new EventsFragment();
        Bundle args = new Bundle();
        args.putBoolean("isAdmin", isAdmin);
        args.putString("userId", userId);
        args.putString("username", username);
        eventsFrag.setArguments(args);
        getSupportFragmentManager().beginTransaction().replace(R.id.kontejnerFragmenata, eventsFrag).commit();
    }

    public void myEventsPritisnut(View v) {
        MyEvents fragment = new MyEvents();
        Bundle args = new Bundle();
        args.putString("userId", userId);
        args.putString("username", username);
        fragment.setArguments(args);
        getSupportFragmentManager().beginTransaction().replace(R.id.kontejnerFragmenata, fragment).addToBackStack(null).commit();
    }

    public void interestedEventsClick(View v) {
        Intent intent = new Intent(EventsActivity.this, InterestedEventsActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("userId", userId);
        bundle.putString("username", username);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    public void attendingEventsClick(View v) {
        Intent intent = new Intent(EventsActivity.this, AttendingEventsActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("userId", userId);
        bundle.putString("username", username);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    public void myProfileClick(View v) {
        Intent intent = new Intent(EventsActivity.this, ProfileActivity.class);
        Bundle bundle = new Bundle();
        bundle.putString("username", username);
        bundle.putString("userId", userId);
        bundle.putString("email", email);
        intent.putExtras(bundle);
        startActivity(intent);
    }

    public void friendsButtonClick(View v) {
        FriendsFragment fragment = new FriendsFragment();
        Bundle args = new Bundle();
        args.putString("userId", userId);
        args.putString("username", username);
        fragment.setArguments(args);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.kontejnerFragmenata, fragment)
                .commit();
    }


    @Override
    public void onBackPressed() {
        Toast.makeText(this, getString(R.string.vecPrijavljeniActivity), Toast.LENGTH_SHORT).show();
    }
}