    package petar.nikolic.eventsApp;

    import android.content.Intent;
    import android.graphics.Color;
    import android.os.Bundle;
    import petar.nikolic.eventsApp.AppData;
    import androidx.fragment.app.Fragment;

    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.AdapterView;
    import android.widget.Button;
    import android.widget.ListView;
    import java.util.List;



    public class EventsFragment extends Fragment {

        private EventAdapter adapter;
        private DatabaseHelper dbHelper;
        private int userId;
        private String serverUserId;

        private Button sveDugme;
        private Button partyDugme;
        private Button festivalDugme;
        private Button sutDugme;
        private Button exhibitionDugme;
        private Button concertDugme;
        private Button sportDugme;
        private Button kreirajEvent;


        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {

            View view = inflater.inflate(R.layout.fragment_events, container, false);
            ListView listView = view.findViewById(R.id.listaDogadjaja);

            dbHelper = new DatabaseHelper(getContext());
            if (getActivity() != null && getActivity().getIntent() != null) {
                serverUserId = getActivity().getIntent().getStringExtra("userId");
                String username = getActivity().getIntent().getStringExtra("username");
                if (username != null) {
                    userId = dbHelper.getUserIdByUsername(username);
                } else {
                    userId = -1;
                }
            }
            adapter = new EventAdapter(getContext(), userId);
            listView.setAdapter(adapter);

            List<Event> events = dbHelper.getSortedEvents();
            adapter.setEvents(events);


            sveDugme = view.findViewById(R.id.sveDugme);
            partyDugme = view.findViewById(R.id.partyDugme);
            festivalDugme = view.findViewById(R.id.festivalDugme);
            sutDugme = view.findViewById(R.id.sutDugme);
            exhibitionDugme = view.findViewById(R.id.ExhibitionDugme);
            sportDugme = view.findViewById(R.id.sportDugme);
            concertDugme = view.findViewById(R.id.concertDugme);
            kreirajEvent = view.findViewById(R.id.dodajEventDugme);


            kreirajEvent.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), CreateEventActivity.class);
                    intent.putExtra("userId", userId);
                    startActivity(intent);
                }
            });


            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Event selectedEvent = (Event) adapter.getItem(position);
                    Intent intent = new Intent(getActivity(), EventDetailsActivity.class);
                    intent.putExtra("eventId", selectedEvent.getId());
                    intent.putExtra("userId", userId);
                    startActivity(intent);
                }
            });


            View.OnClickListener listener = this::selectButton;

            sveDugme.setOnClickListener(listener);
            partyDugme.setOnClickListener(listener);
            festivalDugme.setOnClickListener(listener);
            sutDugme.setOnClickListener(listener);
            concertDugme.setOnClickListener(listener);
            exhibitionDugme.setOnClickListener(listener);
            sportDugme.setOnClickListener(listener);

            selectButton(sveDugme);


            return view;
        }

        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);

            boolean fragmentIsAdmin = false;
            if (getArguments() != null) {
                fragmentIsAdmin = getArguments().getBoolean("isAdmin", false);
            }

            if (kreirajEvent != null) {
                if (fragmentIsAdmin) {
                    kreirajEvent.setVisibility(View.VISIBLE);
                } else {
                    kreirajEvent.setVisibility(View.GONE);
                }
            }
        }



        private void selectButton(View selectedView) {
            Button clickedButton = (Button) selectedView;

            String category = clickedButton.getText().toString().trim();

            Button[] buttons = {
                    sveDugme,
                    partyDugme,
                    festivalDugme,
                    sutDugme,
                    exhibitionDugme,
                    concertDugme,
                    sportDugme
            };

            for (Button b : buttons) {
                b.setBackgroundColor(Color.BLACK);
                b.setTextColor(Color.WHITE);
            }

            clickedButton.setBackgroundColor(Color.parseColor("#8000FF"));
            clickedButton.setTextColor(Color.WHITE);


            if (clickedButton == sveDugme) {
                adapter.setEvents(dbHelper.getSortedEvents());
            } else if (clickedButton == sutDugme) {
                adapter.setEvents(dbHelper.getSortedEventsByCategory(getString(R.string.StandUp)));
            } else if (clickedButton == sportDugme) {
                adapter.setEvents(dbHelper.getSortedEventsByCategory(getString(R.string.Sport)));
            } else {
                adapter.setEvents(dbHelper.getSortedEventsByCategory(category));
            }
        }

        @Override
        public void onResume() {
            super.onResume();
            osveziPodatkeIzBaze();
        }
        private void osveziPodatkeIzBaze() {
            if (dbHelper == null || adapter == null) return;
            if (sveDugme != null && sveDugme.getBackground() != null) {

                if (sveDugme.getText().toString().contains(getString(R.string.Sve))) {

                    adapter.setEvents(dbHelper.getSortedEvents());
                }
            }
        }

    }
