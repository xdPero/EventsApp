package petar.nikolic.eventsApp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class EventsFragment extends Fragment {

    private EventAdapter adapter;
    private DatabaseHelper dbHelper;
    private int userId;
    private String serverUserId;
    private String username;

    private Button sveDugme;
    private Button partyDugme;
    private Button festivalDugme;
    private Button sutDugme;
    private Button exhibitionDugme;
    private Button concertDugme;
    private Button sportDugme;
    private Button kreirajEvent;
    public static EventsFragment instance;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);
        ListView listView = view.findViewById(R.id.listaDogadjaja);

        instance = this;
        dbHelper = new DatabaseHelper(getContext());
        if (getArguments() != null) {
            serverUserId = getArguments().getString("userId");
            username = getArguments().getString("username");
            if (username != null) {
                userId = dbHelper.getUserIdByUsername(username);
            } else {
                userId = -1;
            }
        }
        android.util.Log.e("MOJ_LOG_EVENTS_FRAG", "serverUserId: " + serverUserId);

        adapter = new EventAdapter(getContext(), userId);
        listView.setAdapter(adapter);


        adapter.setEvents(dbHelper.getSortedEvents());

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


                String realizovaniUserId = serverUserId;
                if ((realizovaniUserId == null || realizovaniUserId.isEmpty()) && getActivity() instanceof EventsActivity) {
                    realizovaniUserId = ((EventsActivity) getActivity()).userId;
                }
                android.util.Log.e("MOJ_LOG",
                        "Fragment serverUserId = " + serverUserId);

                android.util.Log.e("MOJ_LOG",
                        "Activity userId = " + ((EventsActivity)getActivity()).userId);

                intent.putExtra("userId", realizovaniUserId);

                String username = getActivity().getIntent().getStringExtra("username");
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Event selectedEvent = (Event) adapter.getItem(position);

                Intent intent = new Intent(getActivity(), EventDetailsActivity.class);

                intent.putExtra("eventId", selectedEvent.getId());
                intent.putExtra("serverEventId", dbHelper.getServerEventIdByLocalId(selectedEvent.getId()));

                String ispravanServerUserId = serverUserId;
                if ((ispravanServerUserId == null || ispravanServerUserId.isEmpty()) && getActivity() instanceof EventsActivity) {
                    ispravanServerUserId = ((EventsActivity) getActivity()).userId;
                }
                intent.putExtra("userId", ispravanServerUserId);
                intent.putExtra("username", username);
                intent.putExtra("localUserId", userId);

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

        Button[] buttons = {
                sveDugme, partyDugme, festivalDugme, sutDugme,
                exhibitionDugme, concertDugme, sportDugme
        };

        for (Button b : buttons) {
            b.setBackgroundColor(Color.BLACK);
            b.setTextColor(Color.WHITE);
        }

        clickedButton.setBackgroundColor(Color.parseColor("#8000FF"));
        clickedButton.setTextColor(Color.WHITE);

        if (clickedButton == sveDugme) {
            osveziDogadjajeSaServera(null);
        } else if (clickedButton == partyDugme) {
            osveziDogadjajeSaServera("Party");
        } else if (clickedButton == festivalDugme) {
            osveziDogadjajeSaServera("Festival");
        } else if (clickedButton == sutDugme) {
            osveziDogadjajeSaServera("Stand-Up & Theater");
        } else if (clickedButton == exhibitionDugme) {
            osveziDogadjajeSaServera("Exhibition");
        } else if (clickedButton == concertDugme) {
            osveziDogadjajeSaServera("Concert");
        } else if (clickedButton == sportDugme) {
            osveziDogadjajeSaServera("Sport");
        }
    }

    public void onResume()
    {
        super.onResume();
        refreshList();
        osveziDogadjajeSaServera(null);
    }

    private void osveziDogadjajeSaServera(final String kategorija) {
        Thread networkThread = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection urlConnection = null;
                try {
                    String urlString = SERVER_URL_BASE + "/events";
                    if (kategorija != null) {
                        urlString += "/" + java.net.URLEncoder.encode(kategorija, "UTF-8").replaceAll("\\+", "%20");
                    }

                    URL url = new URL(urlString);
                    urlConnection = (HttpURLConnection) url.openConnection();
                    urlConnection.setRequestMethod("GET");
                    urlConnection.setRequestProperty("Accept", "application/json");

                    int responseCode = urlConnection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line).append("\n");
                        }
                        br.close();

                        JSONArray jsonArray = new JSONArray(sb.toString());

                        if (kategorija == null) {
                            dbHelper.deleteAllEvents();
                        } else {
                            dbHelper.deleteEventsByCategory(kategorija);
                        }
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            final String serverEventId = obj.optString("_id", "");
                            String name = obj.optString("name", "Nepoznat događaj");
                            String description = obj.optString("description", "");
                            String location = obj.optString("location", "Nepoznata lokacija");
                            String eventTime = obj.optString("eventTime", "");
                            String categoryName = obj.optString("category", "");

                            int promoted = 0;
                            if (obj.has("promoted")) {
                                promoted = obj.getBoolean("promoted") ? 1 : 0;
                            }

                            int capacity = 0;
                            if (obj.has("capacity")) {
                                capacity = obj.getInt("capacity");
                            }
                            int numberOfAttendees = 0;
                            if (obj.has("numberOfAttendees"))
                            {
                                numberOfAttendees = obj.getInt("numberOfAttendees");
                            }
                            double averageRating = 0;
                            if (obj.has("avgRating"))
                            {
                                averageRating = obj.getDouble("avgRating");
                            }
                            int numberOfRatings = 0;
                            if (obj.has("numberOfRatings"))
                            {
                                numberOfRatings = obj.getInt("numberOfRatings");
                            }


                            dbHelper.insertOrUpdateEvent(serverEventId, name, description, location, eventTime, categoryName, promoted, capacity, numberOfAttendees, averageRating, numberOfRatings);
                        }

                        if (getActivity() != null) {
                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (kategorija == null) {
                                        adapter.setEvents(dbHelper.getSortedEvents());
                                    } else {
                                        adapter.setEvents(dbHelper.getSortedEventsByCategory(kategorija));
                                    }
                                }
                            });
                        }
                    } else {
                        prikaziGreskuNaGlavnojNiti(getString(R.string.serverStatus) + responseCode);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    prikaziGreskuNaGlavnojNiti(e.getMessage());
                } finally {
                    if (urlConnection != null) {
                        urlConnection.disconnect();
                    }
                }
            }
        });
        networkThread.start();
    }

    private void prikaziGreskuNaGlavnojNiti(final String detaljiGreške) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (detaljiGreške != null) {
                        Toast.makeText(getContext(), getString(R.string.greska) + detaljiGreške, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(getContext(), getString(R.string.greskaOsvezavanjeServer), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    public void refreshList()
    {
        if (adapter != null)
        {
            adapter.setEvents(
                    dbHelper.getSortedEvents());

            adapter.notifyDataSetChanged();

            android.util.Log.e(
                    "EVENTS_FRAGMENT",
                    "Lista osvežena");
        }
    }

    public void refreshEvents()
    {
        adapter.setEvents(dbHelper.getSortedEvents());

        android.util.Log.e(
                "EVENTS_FRAGMENT",
                "Lista osvezena");
    }


}