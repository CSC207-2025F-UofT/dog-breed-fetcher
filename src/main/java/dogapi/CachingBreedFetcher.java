package dogapi;

import java.util.*;

/**
 * This BreedFetcher caches fetch request results to improve performance and
 * lessen the load on the underlying data source. An implementation of BreedFetcher
 * must be provided. The number of calls to the underlying fetcher are recorded.
 *
 * If a call to getSubBreeds produces a BreedNotFoundException, then it is NOT cached
 * in this implementation. The provided tests check for this behaviour.
 *
 * The cache maps the name of a breed to its list of sub breed names.
 */
public class CachingBreedFetcher implements BreedFetcher {
    // TODO Task 2: Complete this class
    private int callsMade = 0;
    public CachingBreedFetcher(BreedFetcher fetcher) {

    }

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        String key = normalize(breed);
        if (cache.containsKey(key)) {
            return new ArrayList<>(cache.get(key));
        }

        callsMade++;
        List<String> subs = fetcher.getSubBreeds(breed);
        List<String> copy = new ArrayList<>(subs);
        cache.put(key, Collections.unmodifiableList(copy));
        return new ArrayList<>(copy);
    }

    public int getCallsMade() {
        return callsMade;
    }

    private static String normalize(String breed) {
        return breed == null ? "null" : breed.trim().toLowerCase(Locale.ROOT);
    }
}

}