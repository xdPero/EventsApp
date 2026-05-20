package petar.nikolic.eventsApp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends BaseAdapter {

    private Context context;
    private List<Event> events;
    private LayoutInflater inflater;
    private int userId;


    public EventAdapter(Context context, int userId) {
        this.context = context;
        this.userId = userId;
        this.events = new ArrayList<>();
        this.inflater = LayoutInflater.from(context);
    }

    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    public void clearEvents() {
        this.events.clear();
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return events.size();
    }

    @Override
    public Object getItem(int position) {
        return events.get(position);
    }

    @Override
    public long getItemId(int position) {
        return events.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.event_item, parent, false);

            holder = new ViewHolder();
            holder.mainContainer = (LinearLayout) convertView;
            holder.ivImage = convertView.findViewById(R.id.slikaEventaItem);
            holder.tvName = convertView.findViewById(R.id.imeDogadjajaLista);
            holder.tvCategory = convertView.findViewById(R.id.vrstaEventaItem);
            holder.tvLoc = convertView.findViewById(R.id.lokacijaEventaItem);
            holder.tvTime= convertView.findViewById(R.id.vremeEventaItem);
            holder.tvFeatured = convertView.findViewById(R.id.featuredLabelItem);
            holder.tvCapacity = convertView.findViewById(R.id.slobodnaMestaItem);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Event event = events.get(position);

        holder.ivImage.setImageResource(event.getImageResId());
        holder.tvName.setText(event.getName());
        holder.tvCategory.setText(event.getCategory());
        holder.tvLoc.setText(event.getLocation());
        holder.tvTime.setText(event.getDateTime());

        if (event.getIsPromoted()) {
            holder.tvFeatured.setVisibility(View.VISIBLE);
            holder.tvCapacity.setVisibility(View.VISIBLE);

            int freeSpots = event.getCapacity() - event.getAttendingCount();
            //String text = "Slobodnih mesta: " + freeSpots + "/" + event.getCapacity();
            String text = context.getString(R.string.slobodnihMesta, freeSpots, event.getCapacity());
            holder.tvCapacity.setText(text);

            holder.mainContainer.setBackgroundColor(context.getColor(R.color.lightBlue));
        } else {
            holder.tvFeatured.setVisibility(View.GONE);
            holder.tvCapacity.setVisibility(View.GONE);
            holder.mainContainer.setBackgroundColor(Color.TRANSPARENT);
        }


        convertView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(context, EventDetailsActivity.class);
            intent.putExtra("eventId", event.getId());
            intent.putExtra("userId", userId);
            context.startActivity(intent);
        });

        return convertView;
    }

    static class ViewHolder {
        LinearLayout mainContainer;
        ImageView ivImage;
        TextView tvName, tvCategory, tvLoc, tvFeatured, tvCapacity, tvTime;
        Button ocena;
    }
}