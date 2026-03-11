import java.util.ArrayList;
import java.util.List;

public class SimpleTaggedLocationSearch implements TaggedLocationSearch {

    private static class Location {
        String name;
        List<String> tags;

        Location(String name, List<String> tags) {
            this.name = name;
            this.tags = new ArrayList<>(tags);
        }
    }

    private List<Location> locations;

    public SimpleTaggedLocationSearch() {
        this.locations = new ArrayList<>();
    }

    @Override
    public void addLocation(String name, List<String> tags) {
        locations.add(new Location(name, tags));
    }

    @Override
    public List<String> searchByPrefix(String prefix) {
        List<String> results = new ArrayList<>();
        for (Location loc : locations) {
            if (TaggedLocationSearch.isPrefixOf(prefix, loc.name)) {
                results.add(loc.name);
            }
        }
        return results;
    }

    @Override
    public List<String> searchByTag(String tag) {
        List<String> results = new ArrayList<>();
        for (Location loc : locations) {
            if (loc.tags.contains(tag)) {
                results.add(loc.name);
            }
        }
        return results;
    }
}