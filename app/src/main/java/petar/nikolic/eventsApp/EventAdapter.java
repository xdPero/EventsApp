package petar.nikolic.eventsApp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/* Nasleđuje BaseAdapter prema materijalima sa vežbi [cite: 803, 899] */
public class EventAdapter extends BaseAdapter {

    private Context context;
    private List<Event> events;
    private LayoutInflater inflater;

    public EventAdapter(Context context) {
        this.context = context;
        this.events = new ArrayList<>();
        this.inflater = LayoutInflater.from(context); // [cite: 1119, 1120]
    }

    /* Postavljanje nove liste i osvežavanje prikaza [cite: 53, 813] */
    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    /* Brisanje svih elemenata [cite: 53, 1074] */
    public void clearEvents() {
        this.events.clear();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return events.size(); // [cite: 804, 821]
    }

    @Override
    public Object getItem(int position) {
        return events.get(position); // [cite: 805, 825]
    }

    @Override
    public long getItemId(int position) {
        return position; // [cite: 806, 835]
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        /* Provera da li se View može reciklirati [cite: 844, 848, 1124] */
        if (convertView == null) {
            // Naduvavanje tvog event_item.xml layout-a [cite: 842, 1124]
            convertView = inflater.inflate(R.layout.event_item, parent, false);

            holder = new ViewHolder();
            // Povezivanje elemenata koristeći tvoj korenski LinearLayout [cite: 227, 1109]
            holder.mainContainer = (LinearLayout) convertView;
            holder.ivImage = convertView.findViewById(R.id.slikaEventaItem);
            holder.tvName = convertView.findViewById(R.id.imeDogadjajaLista);
            holder.tvCategory = convertView.findViewById(R.id.vrstaEventaItem);
            holder.tvLoc = convertView.findViewById(R.id.lokacijaEventaItem);
            holder.tvTime= convertView.findViewById(R.id.vremeEventaItem);
            holder.tvFeatured = convertView.findViewById(R.id.featuredLabelItem);
            holder.tvCapacity = convertView.findViewById(R.id.slobodnaMestaItem);

            convertView.setTag(holder); // Čuvanje holder-a u tagu [cite: 887, 1125]
        } else {
            holder = (ViewHolder) convertView.getTag(); // [cite: 890, 1126]
        }

        Event event = events.get(position);

        /* Popunjavanje osnovnih podataka [cite: 55-59, 1127] */
        holder.ivImage.setImageResource(event.getImageResId());
        holder.tvName.setText(event.getName());
        holder.tvCategory.setText(event.getCategory());
        holder.tvLoc.setText(event.getLocation());
        holder.tvTime.setText(event.getDateTime());


        /* Logika za Promoted događaje [cite: 60-62] */
        if (event.getIsPromoted()) {
            holder.tvFeatured.setVisibility(View.VISIBLE);
            holder.tvCapacity.setVisibility(View.VISIBLE);

            // Format: Slobodnih mesta: X/Y [cite: 61]
            int freeSpots = event.getCapacity() - event.getAttendingCount();
            String text = "Slobodnih mesta: " + freeSpots + "/" + event.getCapacity();
            holder.tvCapacity.setText(text);

            // Vizuelna distinkcija (npr. siva pozadina) [cite: 62]
            holder.mainContainer.setBackgroundColor(Color.LTGRAY);
        } else {
            holder.tvFeatured.setVisibility(View.GONE);
            holder.tvCapacity.setVisibility(View.GONE);
            holder.mainContainer.setBackgroundColor(Color.TRANSPARENT);
        }

        return convertView; // [cite: 869, 1130]
    }

    /* ViewHolder klasa prema zahtevima projekta i materijalima [cite: 232, 873, 1133] */
    static class ViewHolder {
        LinearLayout mainContainer;
        ImageView ivImage;
        TextView tvName, tvCategory, tvLoc, tvFeatured, tvCapacity, tvTime;
    }
}