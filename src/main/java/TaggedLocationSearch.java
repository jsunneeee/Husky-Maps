import java.util.Collection;
import java.util.List;

public interface TaggedLocationSearch {

    /**
     * Adds a location with its name and associated tags.
     *
     * @param name the location name
     * @param tags the tags associated with this location
     */
    void addLocation(String name, List<String> tags);

    /**
     * Returns all location names that start with the given prefix.
     *
     * @param prefix the search query
     * @return list of location names starting with the given prefix
     */
    List<String> searchByPrefix(String prefix);

    /**
     * Returns all location names that have the given tag.
     *
     * @param tag the tag to search for
     * @return list of location names associated with the given tag
     */
    List<String> searchByTag(String tag);

    /**
     * Returns true if and only if the given term starts with the given prefix.
     *
     * @param prefix the prefix to check
     * @param term the term to check against the prefix
     * @return true if and only if term starts with prefix
     */
    static boolean isPrefixOf(String prefix, String term) {
        return term.startsWith(prefix);
    }
}