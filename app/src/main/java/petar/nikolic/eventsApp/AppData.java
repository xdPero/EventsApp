package petar.nikolic.eventsApp;
import android.graphics.Color;
import android.widget.Button;

import petar.nikolic.eventsApp.EventFactory;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;


public class AppData {
    public static List<Event> allEvents = new ArrayList<>();
    public static List<Event> interestedEvents = new ArrayList<>();
    public static List<Event> attendingEvents = new ArrayList<>();

    static
    {
        // --- PROMOTED DOGAĐAJI
        allEvents.add(EventFactory.createPromotedEvent("Večiti Derbi: Partizan vs CZV", "Najveća utakmica srpskog fudbala.", "Stadion JNA", "25.05.2026 19:00", "Sport", R.drawable.sport, 50000));
        allEvents.add(EventFactory.createPromotedEvent("EXIT Festival", "Nezaboravan provod", "Novi Sad", "10.07.2026 21:00", "Festival", R.drawable.festival, 20000));

        // --- REGULARNI DOGAĐAJI
        allEvents.add(EventFactory.createRegularEvent("Dani piva", "Kulturni događaj u Zrenjaninu", "Zrenjanin", "25.06.2026 19:00", "Festival", R.drawable.festival));
        allEvents.add(EventFactory.createRegularEvent("Kupusijada", "Poznat događaj u Futogu", "Futog", "29.06.2026 12:00", "Festival", R.drawable.festival));
        allEvents.add(EventFactory.createRegularEvent("Fontana Bajić", "Tipična studentska žurka", "Novi Sad", "29.04.2026 20:00", "Party", R.drawable.party));
        allEvents.add(EventFactory.createRegularEvent("Beogradski Sajam Knjiga", "Međunarodni sajam knjiga.", "Beogradski Sajam", "25.10.2025 10:00", "Exhibition", R.drawable.exhibition));
        allEvents.add(EventFactory.createRegularEvent("Brucošijada na Sajmu", "Tradicionalni doček nove generacije studenata.", "Novosadski Sajam", "15.10.2025 22:00", "Party", R.drawable.party));
        allEvents.add(EventFactory.createRegularEvent("Pub Kviz: Opšte Znanje", "Skupi ekipu i osvoji vaučer za pivo.", "Beer Garden", "12.05.2025 20:00", "Stand-Up And Theater", R.drawable.standup_theater));
        allEvents.add(EventFactory.createRegularEvent("Basket 3x3: Studentski Dom", "Turnir u krugu doma 'Studenjak'.", "Studentski grad", "18.05.2026 16:00", "Sport", R.drawable.sport));
        allEvents.add(EventFactory.createRegularEvent("Noć Muzeja", "Besplatan ulaz uz indeks.", "Razne lokacije, Beograd", "16.05.2026 18:00", "Exhibition", R.drawable.exhibition));
        allEvents.add(EventFactory.createRegularEvent("Koncert Partibrejkersa", "Rock&Roll", "Dom Omladine", "05.06.2026 21:00", "Concert", R.drawable.concert));
        allEvents.add(EventFactory.createRegularEvent("Belgrade Beer Fest", "Pivo, pljeskavice i muzika.", "Ušće", "15.08.2026 19:00", "Festival", R.drawable.festival));
        allEvents.add(EventFactory.createRegularEvent("Kafa na Adi", "Prvo prolećno kupanje (ili samo bleja).", "Ada Ciganlija", "20.05.2026 12:00", "Party", R.drawable.party));
        allEvents.add(EventFactory.createRegularEvent("Turnir u Fifi (e-Sport)", "Pokaži ko je najbolji na konzoli.", "Gaming Hub", "10.04.2026 14:00", "Exhibition", R.drawable.exhibition));
        allEvents.add(EventFactory.createRegularEvent("Lovefest", "Vikend u Vrnjačkoj Banji.", "Vrnjačka Banja", "06.08.2026 20:00", "Festival", R.drawable.festival));
        allEvents.add(EventFactory.createRegularEvent("Izložba: Teslin Svet", "Interaktivna postavka.", "Muzej Nikole Tesle", "15.06.2026 11:00", "Exhibition", R.drawable.exhibition));
        allEvents.add(EventFactory.createRegularEvent("Klub 20/44", "Bleja na splavu do jutra.", "Savski kej", "22.05.2026 23:30", "Party", R.drawable.party));
        allEvents.add(EventFactory.createRegularEvent("Zaječarska Gitarijada", "Najstariji rok festival na Balkanu.", "Zaječar", "27.08.2026 18:00", "Festival", R.drawable.festival));


        interestedEvents.add(allEvents.get(0));
        interestedEvents.add(allEvents.get(2));
        interestedEvents.add(allEvents.get(4));
        interestedEvents.add(allEvents.get(15));
        interestedEvents.add(allEvents.get(17));

        attendingEvents.add(allEvents.get(1));
        attendingEvents.add(allEvents.get(9));
        attendingEvents.add(allEvents.get(10));
        attendingEvents.add(allEvents.get(13));
        attendingEvents.add(allEvents.get(7));
        attendingEvents.add(allEvents.get(6));
        attendingEvents.add(allEvents.get(3));
        attendingEvents.add(allEvents.get(5));
    }

    public static List<Event> getSortedEvents()
    {
        List<Event> sortedList = new ArrayList<>(allEvents);
        Collections.sort(sortedList, (e1, e2) -> Boolean.compare(e2.getIsPromoted(), e1.getIsPromoted()));
        return sortedList;
    }
    public static List<Event> getSortedEventsByCategory(String category)
    {
        return getSortedEvents().stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public static Event findByName(String name)
    {
        for (Event event : allEvents)
        {
            if (event.getName().equalsIgnoreCase(name))
            {
                return event;
            }
        }
        return null;
    }
}
