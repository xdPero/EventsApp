package petar.nikolic.eventsApp;

import android.content.Context;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UserRepository {

    private final DatabaseHelper dbHelper;
    private final String SERVER_URL_BASE = "http://127.0.0.1:3000";

    public UserRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public static class UserResult {
        public boolean success;
        public String message;
        public String serverUserId;
        public String username;
        public String email;
        public boolean isAdmin;
        public int responseCode;

        public UserResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
    public UserResult login(String username, String password) {
        HttpURLConnection urlConnection = null;

        try {
            URL url = new URL(SERVER_URL_BASE + "/login");
            urlConnection = (HttpURLConnection) url.openConnection();

            urlConnection.setRequestMethod("POST");
            urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            urlConnection.setRequestProperty("Accept", "application/json");
            urlConnection.setDoOutput(true);
            urlConnection.setDoInput(true);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("username", username);
            jsonObject.put("password", password);

            DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
            os.writeBytes(jsonObject.toString());
            os.flush();
            os.close();

            int responseCode = urlConnection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                JSONObject responseJson = readJsonResponse(urlConnection);

                String serverUserId = responseJson.getString("_id");
                String email = responseJson.getString("email");
                boolean isAdmin = responseJson.getBoolean("isAdmin");

                dbHelper.saveOrUpdateUserFromServer(serverUserId, username, email, password, isAdmin);

                UserResult result = new UserResult(true, "LOGIN_SUCCESS");
                result.serverUserId = serverUserId;
                result.username = username;
                result.email = email;
                result.isAdmin = isAdmin;
                result.responseCode = responseCode;

                return result;
            }

            UserResult result = new UserResult(false, "LOGIN_FAILED");
            result.responseCode = responseCode;
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return new UserResult(false, "SERVER_ERROR");
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    public UserResult register(String username, String email, String password, boolean isAdmin) {
        HttpURLConnection urlConnection = null;

        try {
            URL url = new URL(SERVER_URL_BASE + "/users");
            urlConnection = (HttpURLConnection) url.openConnection();

            urlConnection.setRequestMethod("POST");
            urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            urlConnection.setRequestProperty("Accept", "application/json");
            urlConnection.setDoOutput(true);
            urlConnection.setDoInput(true);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("username", username);
            jsonObject.put("password", password);
            jsonObject.put("email", email);
            jsonObject.put("isAdmin", isAdmin);

            DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
            os.writeBytes(jsonObject.toString());
            os.flush();
            os.close();

            int responseCode = urlConnection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK ||
                    responseCode == HttpURLConnection.HTTP_CREATED) {

                JSONObject responseJson = readJsonResponse(urlConnection);

                String serverUserId = responseJson.getString("_id");
                String responseUsername = responseJson.optString("username", username);
                String responseEmail = responseJson.optString("email", email);
                boolean responseIsAdmin = responseJson.optBoolean("isAdmin", isAdmin);

                boolean saved = dbHelper.saveOrUpdateUserFromServer(
                        serverUserId,
                        responseUsername,
                        responseEmail,
                        password,
                        responseIsAdmin
                );

                if (!saved) {
                    return new UserResult(false, "SQLITE_SAVE_FAILED");
                }

                UserResult result = new UserResult(true, "REGISTER_SUCCESS");
                result.serverUserId = serverUserId;
                result.username = responseUsername;
                result.email = responseEmail;
                result.isAdmin = responseIsAdmin;
                result.responseCode = responseCode;

                return result;
            }

            UserResult result = new UserResult(false, "REGISTER_FAILED");
            result.responseCode = responseCode;
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return new UserResult(false, "SERVER_ERROR");
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    public UserResult changePassword(String username, String oldPassword, String newPassword) {
        HttpURLConnection urlConnection = null;

        try {
            URL url = new URL(SERVER_URL_BASE + "/password");
            urlConnection = (HttpURLConnection) url.openConnection();

            urlConnection.setRequestMethod("PUT");
            urlConnection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
            urlConnection.setRequestProperty("Accept", "application/json");
            urlConnection.setDoOutput(true);
            urlConnection.setDoInput(true);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("username", username);
            jsonObject.put("oldPassword", oldPassword);
            jsonObject.put("newPassword", newPassword);

            DataOutputStream os = new DataOutputStream(urlConnection.getOutputStream());
            os.writeBytes(jsonObject.toString());
            os.flush();
            os.close();

            int responseCode = urlConnection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                boolean updated = dbHelper.updateCachedUserPassword(username, newPassword);

                if (!updated) {
                    return new UserResult(false, "SQLITE_PASSWORD_UPDATE_FAILED");
                }

                UserResult result = new UserResult(true, "PASSWORD_CHANGED");
                result.username = username;
                result.responseCode = responseCode;
                return result;
            }

            if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                UserResult result = new UserResult(false, "WRONG_OLD_PASSWORD");
                result.responseCode = responseCode;
                return result;
            }

            UserResult result = new UserResult(false, "PASSWORD_CHANGE_FAILED");
            result.responseCode = responseCode;
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return new UserResult(false, "SERVER_ERROR");
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    private JSONObject readJsonResponse(HttpURLConnection urlConnection) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
        StringBuilder sb = new StringBuilder();

        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }

        br.close();
        return new JSONObject(sb.toString());
    }
}