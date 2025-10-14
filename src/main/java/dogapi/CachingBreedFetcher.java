package dogapi;

import java.util.*;

/**
 * Caches breed fetch results to reduce repeated calls.
 */
public class CachingBreedFetcher implements BreedFetcher {
    private final BreedFetcher delegate;
    private final Map<String, List<String>> cache = new HashMap<>();
    private int callsMade = 0;

    public CachingBreedFetcher(BreedFetcher fetcher) {
        this.delegate = Objects.requireNonNull(fetcher);
    }

    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        if (cache.containsKey(breed)) {
            return cache.get(breed);
        }
        callsMade++;
        List<String> result = delegate.getSubBreeds(breed);
        List<String> immutable = Collections.unmodifiableList(new ArrayList<>(result));
        cache.put(breed, immutable);
        return immutable;
    }

    public int getCallsMade() {
        return callsMade;
    }
}
