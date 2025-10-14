package dogapi;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        String breed = "hound";
        BreedFetcher fetcher = new CachingBreedFetcher(new BreedFetcherForLocalTesting());
        try {
            int result = getNumberOfSubBreeds(breed, fetcher);
            System.out.println(breed + " has " + result + " sub breeds");
        } catch (BreedFetcher.BreedNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }

        breed = "cat";
        try {
            int result = getNumberOfSubBreeds(breed, fetcher);
            System.out.println(breed + " has " + result + " sub breeds");
        } catch (BreedFetcher.BreedNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Return the number of sub breeds that the given dog breed has according to the
     * provided fetcher.
     * @param breed the name of the dog breed
     * @param breedFetcher the breedFetcher to use
     * @return the number of sub breeds. Zero should be returned if there are no sub breeds
     * returned by the fetcher
     */
    public static int getNumberOfSubBreeds(String breed, BreedFetcher breedFetcher)
            throws BreedFetcher.BreedNotFoundException {   // ← 声明抛出受检异常
        if (breedFetcher == null) {
            throw new IllegalArgumentException("breedFetcher must not be null");
        }
        List<String> subs = breedFetcher.getSubBreeds(breed); // 现在合法
        return (subs == null) ? 0 : subs.size();
    }
}