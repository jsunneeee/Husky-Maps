import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class SimpleTaggedLocationSearchTest {

    private SimpleTaggedLocationSearch search;

    @BeforeEach
    void setUp() {
        search = new SimpleTaggedLocationSearch();
        search.addLocation("Starbucks", List.of("coffee", "food", "open-late"));
        search.addLocation("UW Library", List.of("study", "quiet"));
        search.addLocation("Seattle Coffee", List.of("coffee", "study"));
        search.addLocation("Subway", List.of("food", "fast-food"));
        search.addLocation("Stan's Diner", List.of("food", "open-late"));
    }

    // ---------- addLocation tests ----------

    @Test
    void addLocation_singleLocation_canBeFound() {
        SimpleTaggedLocationSearch s = new SimpleTaggedLocationSearch();
        s.addLocation("TestPlace", List.of("tag1"));
        assertEquals(List.of("TestPlace"), s.searchByTag("tag1"));
    }

    @Test
    void addLocation_emptyTags_locationStillAdded() {
        SimpleTaggedLocationSearch s = new SimpleTaggedLocationSearch();
        s.addLocation("NoTagPlace", List.of());
        assertEquals(List.of("NoTagPlace"), s.searchByPrefix("No"));
    }

    @Test
    void addLocation_duplicateName_bothStored() {
        SimpleTaggedLocationSearch s = new SimpleTaggedLocationSearch();
        s.addLocation("Place", List.of("tag1"));
        s.addLocation("Place", List.of("tag2"));
        assertEquals(2, s.searchByPrefix("Place").size());
    }

    // ---------- searchByPrefix tests ----------

    @Test
    void searchByPrefix_matchingPrefix_returnsCorrectLocations() {
        List<String> results = search.searchByPrefix("S");
        assertTrue(results.contains("Starbucks"));
        assertTrue(results.contains("Seattle Coffee"));
        assertTrue(results.contains("Subway"));
        assertTrue(results.contains("Stan's Diner"));
        assertFalse(results.contains("UW Library"));
    }

    @Test
    void searchByPrefix_exactMatch_returnsLocation() {
        List<String> results = search.searchByPrefix("Starbucks");
        assertEquals(List.of("Starbucks"), results);
    }

    @Test
    void searchByPrefix_noMatch_returnsEmpty() {
        List<String> results = search.searchByPrefix("XYZ");
        assertTrue(results.isEmpty());
    }

    @Test
    void searchByPrefix_emptyPrefix_returnsAll() {
        List<String> results = search.searchByPrefix("");
        assertEquals(5, results.size());
    }

    @Test
    void searchByPrefix_caseSensitive_noMatch() {
        List<String> results = search.searchByPrefix("starbucks");
        assertTrue(results.isEmpty());
    }

    // ---------- searchByTag tests ----------

    @Test
    void searchByTag_existingTag_returnsCorrectLocations() {
        List<String> results = search.searchByTag("coffee");
        assertTrue(results.contains("Starbucks"));
        assertTrue(results.contains("Seattle Coffee"));
        assertFalse(results.contains("Subway"));
    }

    @Test
    void searchByTag_tagWithOneMatch_returnsSingleLocation() {
        List<String> results = search.searchByTag("quiet");
        assertEquals(List.of("UW Library"), results);
    }

    @Test
    void searchByTag_nonExistentTag_returnsEmpty() {
        List<String> results = search.searchByTag("nonexistent");
        assertTrue(results.isEmpty());
    }

    @Test
    void searchByTag_multipleLocationsWithTag_returnsAll() {
        List<String> results = search.searchByTag("food");
        assertTrue(results.contains("Starbucks"));
        assertTrue(results.contains("Subway"));
        assertTrue(results.contains("Stan's Diner"));
        assertEquals(3, results.size());
    }

    @Test
    void searchByTag_emptySearch_returnsEmpty() {
        SimpleTaggedLocationSearch s = new SimpleTaggedLocationSearch();
        assertTrue(s.searchByTag("coffee").isEmpty());
    }

    // ---------- isPrefixOf static method tests ----------

    @Test
    void isPrefixOf_validPrefix_returnsTrue() {
        assertTrue(TaggedLocationSearch.isPrefixOf("Star", "Starbucks"));
    }

    @Test
    void isPrefixOf_notAPrefix_returnsFalse() {
        assertFalse(TaggedLocationSearch.isPrefixOf("bucks", "Starbucks"));
    }

    @Test
    void isPrefixOf_emptyPrefix_returnsTrue() {
        assertTrue(TaggedLocationSearch.isPrefixOf("", "Starbucks"));
    }

    @Test
    void isPrefixOf_prefixLongerThanTerm_returnsFalse() {
        assertFalse(TaggedLocationSearch.isPrefixOf("Starbucks Extra", "Starbucks"));
    }

    @Test
    void isPrefixOf_exactMatch_returnsTrue() {
        assertTrue(TaggedLocationSearch.isPrefixOf("Starbucks", "Starbucks"));
    }
}