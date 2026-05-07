    package petar.nikolic.eventsApp;

    import android.graphics.Color;
    import android.os.Bundle;
    import petar.nikolic.eventsApp.AppData;
    import androidx.fragment.app.Fragment;

    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.Button;
    import android.widget.ListView;

    import java.sql.Array;
    import java.util.ArrayList;
    import java.util.List;



    public class EventsFragment extends Fragment {

        private EventAdapter adapter;
        private Button sveDugme;
        private Button partyDugme;
        private Button festivalDugme;
        private Button sutDugme;
        private Button exhibitionDugme;
        private Button sportDugme;


        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {

            View view = inflater.inflate(R.layout.fragment_events, container, false);
            ListView listView = view.findViewById(R.id.listaDogadjaja);
            adapter = new EventAdapter(getContext());

    // 2. POVEZIVANJE (Ovo se često zaboravi)
            listView.setAdapter(adapter);

    // 3. Dodavanje podataka (Preko Factory klase kako piše u zadatku)
            List<Event> events = AppData.getSortedEvents(); // Ili tvoja metoda za generisanje
            adapter.setEvents(events);


            sveDugme = view.findViewById(R.id.sveDugme);
            partyDugme = view.findViewById(R.id.partyDugme);
            festivalDugme = view.findViewById(R.id.festivalDugme);
            sutDugme = view.findViewById(R.id.sutDugme);
            exhibitionDugme = view.findViewById(R.id.ExhibitionDugme);
            sportDugme = view.findViewById(R.id.sportDugme);


            View.OnClickListener listener = this::selectButton;

            sveDugme.setOnClickListener(listener);
            partyDugme.setOnClickListener(listener);
            festivalDugme.setOnClickListener(listener);
            sutDugme.setOnClickListener(listener);
            exhibitionDugme.setOnClickListener(listener);
            sportDugme.setOnClickListener(listener);

            // početno stanje
            selectButton(sveDugme);


            return view;
        }




        private void selectButton(View selectedView)
        {
            Button clickedButton = (Button) selectedView;

            String category = clickedButton.getText().toString();

            // UI dio (boje)
            Button[] buttons = {
                    sveDugme,
                    partyDugme,
                    festivalDugme,
                    sutDugme,
                    exhibitionDugme,
                    sportDugme
            };

            for (Button b : buttons)
            {
                b.setBackgroundColor(Color.BLACK);
                b.setTextColor(Color.WHITE);
            }

            clickedButton.setBackgroundColor(Color.parseColor("#8000FF"));
            clickedButton.setTextColor(Color.WHITE);

            // FILTER
            if(category.equalsIgnoreCase("Sve"))
            {
                adapter.setEvents(AppData.getSortedEvents());
            }
            else
            {
                adapter.setEvents(AppData.getSortedEventsByCategory(category));
            }
        }



    }