package petar.nikolic.eventsApp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class FriendsFragment extends Fragment {

    private ListView friendsActivityList;
    private TextView tvNoFriendsActivity;
    private ArrayAdapter<String> adapter;
    private List<String> stavke = new ArrayList<>();

    private String serverUserId;

    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_friends, container, false);

        friendsActivityList = view.findViewById(R.id.friends_activity_list);
        tvNoFriendsActivity = view.findViewById(R.id.tv_no_friends_activity);

        if (getArguments() != null) {
            serverUserId = getArguments().getString("userId");
        }

        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, stavke);
        friendsActivityList.setAdapter(adapter);

        ucitajFriendsActivity();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        ucitajFriendsActivity();
    }

    private void ucitajFriendsActivity() {
        if (serverUserId == null || serverUserId.isEmpty()) return;

        Thread networkThread = new Thread(() -> {
            HttpURLConnection urlConnection = null;
            try {
                URL url = new URL(SERVER_URL_BASE + "/friends-activity/" + serverUserId);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setRequestProperty("Accept", "application/json");

                int responseCode = urlConnection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();

                    JSONArray jsonArray = new JSONArray(sb.toString());
                    List<String> noveStavke = new ArrayList<>();

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String username = obj.optString("username", "Unknown");
                        String eventName = obj.optString("eventName", "Unknown");
                        String commitment = obj.optString("commitment", "");

                        String tekst;
                        if ("PRISUSTVUJE".equals(commitment)) {
                            tekst = username + " is also attending " + eventName;
                        } else {
                            tekst = username + " is also interested in " + eventName;
                        }
                        noveStavke.add(tekst);
                    }

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            stavke.clear();
                            stavke.addAll(noveStavke);
                            adapter.notifyDataSetChanged();

                            if (stavke.isEmpty()) {
                                tvNoFriendsActivity.setVisibility(View.VISIBLE);
                                friendsActivityList.setVisibility(View.GONE);
                            } else {
                                tvNoFriendsActivity.setVisibility(View.GONE);
                                friendsActivityList.setVisibility(View.VISIBLE);
                            }
                        });
                    }
                } else {
                    prikaziGresku("Server error: " + responseCode);
                }
            } catch (Exception e) {
                e.printStackTrace();
                prikaziGresku(e.getMessage());
            } finally {
                if (urlConnection != null) urlConnection.disconnect();
            }
        });
        networkThread.start();
    }

    private void prikaziGresku(String poruka) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() ->
                    Toast.makeText(getContext(), "Greška: " + poruka, Toast.LENGTH_SHORT).show()
            );
        }
    }
}