import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HashMapTaggedLocationSearch implements TaggedLocationSearch {

    // Inverted index: tag -> list of location names
    private final Map<String, List<String>> tagIndex;

    // Sorted list of all location names for binary-search prefix lookup
    private final List<String> sortedNames;

    public HashMapTaggedLocationSearch() {
        this.tagIndex = new HashMap<>();
        this.sortedNames = new ArrayList<>();
    }

    @Override
    public void addLocation(String name, List<String> tags) {
        // Insert name into sorted list, maintaining sort order
        int insertionPoint = Collections.binarySearch(sortedNames, name);
        if (insertionPoint < 0) {
            sortedNames.add(-insertionPoint - 1, name);
        } else {
            sortedNames.add(insertionPoint, name);
        }

        // Add name to each tag's bucket in the inverted index
        for (String tag : tags) {
            tagIndex.computeIfAbsent(tag, k -> new ArrayList<>()).add(name);
        }
    }

    @Override
    public List<String> searchByPrefix(String prefix) {
        List<String> results = new ArrayList<>();

        // Find the first position where a name >= prefix could appear
        int start = Collections.binarySearch(sortedNames, prefix);
        if (start < 0) {
            start = -start - 1;
        }

        // Collect all names starting from that position that begin with prefix
        for (int i = start; i < sortedNames.size(); i++) {
            String name = sortedNames.get(i);
            if (!TaggedLocationSearch.isPrefixOf(prefix, name)) {
                break;
            }
            results.add(name);
        }

        return results;
    }

    @Override
    public List<String> searchByTag(String tag) {
        List<String> bucket = tagIndex.get(tag);
        if (bucket == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(bucket);
    }
}
