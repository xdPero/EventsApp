package petar.nikolic.eventsApp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class AttendingEventAdapter extends BaseAdapter {

    private Context context;
    private List<Event> events;
    private LayoutInflater inflater;
    private int userId;


    public AttendingEventAdapter(Context context, int userId) {
        this.context = context;
        this.userId = userId;
        this.events = new ArrayList<>();
        this.inflater = LayoutInflater.from(context);
    }

    public void setEvents(List<Event> events) {
        this.events = events;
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
            convertView = inflater.inflate(R.layout.event_item_attending, parent, false);

            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.imeDogadjajaLista);
            holder.tvTime = convertView.findViewById(R.id.vremeEventaItem);
            holder.tvLoc = convertView.findViewById(R.id.lokacijaEventaItem);
            holder.btnOceni = convertView.findViewById(R.id.btnOceni);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Event event = events.get(position);

        holder.tvName.setText(event.getName());
        holder.tvTime.setText(event.getDateTime());
        holder.tvLoc.setText(event.getLocation());

        if (event.isPast(event.getDateTime())) {
            holder.btnOceni.setVisibility(View.VISIBLE);

            holder.btnOceni.setOnClickListener(v -> {
                Intent intent = new Intent(context, RatingActivity.class);

                intent.putExtra("eventId", event.getId());
                intent.putExtra("userId", userId);
                intent.putExtra("event_name", event.getName());

                context.startActivity(intent);
            });

        } else {
            holder.btnOceni.setVisibility(View.GONE);
        }

        return convertView;
    }

    static class ViewHolder {
        TextView tvName, tvTime, tvLoc;
        Button btnOceni;
    }
}