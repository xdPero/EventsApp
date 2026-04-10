package petar.nikolic.eventsApp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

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



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        TextView welcomeUserText = findViewById(R.id.loggedUser);
        String username = getIntent().getStringExtra("username");
        welcomeUserText.setText(username);






    }
}