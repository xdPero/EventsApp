    package petar.nikolic.eventsApp;

    import androidx.appcompat.app.AppCompatActivity;

    import android.content.Intent;
    import android.os.Bundle;
    import android.view.View;
    import android.widget.TextView;

    public class ProfileActivity extends AppCompatActivity {

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_profile);

            TextView profileUsername = findViewById(R.id.profileUsername);
            TextView profileEmail = findViewById(R.id.profileMail);

            String username = getIntent().getStringExtra("username");
            String email = getIntent().getStringExtra("email");

            if (username != null) {
                profileUsername.setText(username);
            }

            if (email != null) {
                profileEmail.setText(email);
            }

        }
        public void openPasswordChange(View v)
        {
            Intent intent = new Intent(ProfileActivity.this, PasswordActivity.class);
            startActivity(intent);
        }
        public void endSessionClick(View v)
        {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }