    package petar.nikolic.eventsApp;

    import androidx.appcompat.app.AppCompatActivity;

    import android.content.Intent;
    import android.os.Bundle;
    import android.view.View;
    import android.widget.TextView;

    public class ProfileActivity extends AppCompatActivity {

        String userId;
        String username;
        String email;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_profile);

            TextView profileUsername = findViewById(R.id.profileUsername);
            TextView profileEmail = findViewById(R.id.profileMail);

            username = getIntent().getStringExtra("username");
            email = getIntent().getStringExtra("email");
            userId = getIntent().getStringExtra("userId");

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
            Bundle bundle = new Bundle();
            bundle.putString("userId", userId);
            bundle.putString("username", username);
            intent.putExtras(bundle);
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