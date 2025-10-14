package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        // 输入规范化与基本校验
        String normalized = (breed == null ? "" : breed.trim().toLowerCase(Locale.ROOT));
        if (normalized.isEmpty()) {
            throw new BreedFetcher.BreedNotFoundException("Breed name must not be empty.");
        }

        String url = "https://dog.ceo/api/breed/"
                + URLEncoder.encode(normalized, StandardCharsets.UTF_8)
                + "/list";

        try (Response response = client.newCall(new Request.Builder().url(url).get().build()).execute()) {
            if (response.body() == null) {
                throw new BreedFetcher.BreedNotFoundException("Empty response from API.");
            }

            String body = response.body().string();
            JSONObject json = new JSONObject(body);
            String status = json.optString("status", "");

            if ("success".equalsIgnoreCase(status)) {
                JSONArray arr = json.optJSONArray("message");
                List<String> result = new ArrayList<>();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        result.add(arr.getString(i));
                    }
                }
                return result; // 可能为空列表（该品种没有子品种）
            } else {
                String apiMsg = json.optString("message", "Unknown error");
                // 文档示例：{"status":"error","message":"Breed not found (main breed does not exist)","code":404}
                throw new BreedFetcher.BreedNotFoundException(
                        "Breed not found: " + normalized + " (" + apiMsg + ")"
                );
            }
        } catch (Exception e) {
            // 将任意异常（网络/解析/非法URL等）统一封装为契约异常
            if (e instanceof BreedFetcher.BreedNotFoundException) {
                throw (BreedFetcher.BreedNotFoundException) e;
            }
            throw new BreedFetcher.BreedNotFoundException(
                    "Failed to fetch sub-breeds for breed: " + normalized, e
            );
        }
    }
}
