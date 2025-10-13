package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Fetches sub-breeds from the public Dog API.
 * Endpoint: https://dog.ceo/api/breed/{breed}/list
 */
public class DogApiBreedFetcher implements BreedFetcher {

    private static final String ENDPOINT_TEMPLATE = "https://dog.ceo/api/breed/%s/list";
    private final OkHttpClient client = new OkHttpClient();

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        String url = String.format(ENDPOINT_TEMPLATE, breed.toLowerCase());
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() == null) {
                throw new BreedNotFoundException("Empty response body for breed: " + breed, true);
            }
            String body = response.body().string();
            if (!response.isSuccessful()) {
                throw new BreedNotFoundException("HTTP " + response.code() + " for breed: " + breed, true);
            }
            JSONObject json = new JSONObject(body);
            String status = json.optString("status", "error");
            if (!"success".equalsIgnoreCase(status)) {
                String msg = json.optString("message", "Breed not found");
                throw new BreedNotFoundException(msg + " (" + breed + ")", true);
            }
            JSONArray arr = json.optJSONArray("message");
            List<String> result = new ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    result.add(arr.getString(i));
                }
            }
            return result;
        } catch (IOException ioe) {
            throw new BreedNotFoundException(breed, ioe);
        }
    }
}
