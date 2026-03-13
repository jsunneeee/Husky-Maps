import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.NotEmpty;
import net.jqwik.api.constraints.Size;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HashMapTaggedLocationSearchTest {

    private HashMapTaggedLocationSearch search;

    @BeforeEach
    void setUp() {
        search = new HashMapTaggedLocationSearch();
        search.addLocation("Starbucks", List.of("coffee", "food", "open-late"));
        search.addLocation("UW Library", List.of("study", "quiet"));
        search.addLocation("Seattle Coffee", List.of("coffee", "study"));
        search.addLocation("Subway", List.of("food", "fast-food"));
        search.addLocation("Stan's Diner", List.of("food", "open-late"));
    }

    // ---------- addLocation tests ----------

    @Test
    void addLocation_singleLocation_canBeFoundByTag() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("TestPlace", List.of("tag1"));
        assertEquals(List.of("TestPlace"), s.searchByTag("tag1"));
    }

    @Test
    void addLocation_singleLocation_canBeFoundByPrefix() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("TestPlace", List.of("tag1"));
        assertEquals(List.of("TestPlace"), s.searchByPrefix("Test"));
    }

    @Test
    void addLocation_emptyTags_locationStillFoundByPrefix() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("NoTagPlace", List.of());
        assertEquals(List.of("NoTagPlace"), s.searchByPrefix("No"));
    }

    @Test
    void addLocation_emptyTags_tagSearchReturnsNothing() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("NoTagPlace", List.of());
        assertTrue(s.searchByTag("anything").isEmpty());
    }

    @Test
    void addLocation_duplicateName_bothStoredForPrefix() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("Place", List.of("tag1"));
        s.addLocation("Place", List.of("tag2"));
        assertEquals(2, s.searchByPrefix("Place").size());
    }

    @Test
    void addLocation_duplicateName_bothStoredInSameTagBucket() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("Place", List.of("tag1"));
        s.addLocation("Place", List.of("tag1"));
        assertEquals(2, s.searchByTag("tag1").size());
    }

    @Test
    void addLocation_multipleLocationsMultipleTags_allIndexed() {
        assertEquals(2, search.searchByTag("coffee").size());
        assertEquals(3, search.searchByTag("food").size());
        assertEquals(2, search.searchByTag("study").size());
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
    void searchByPrefix_exactMatch_returnsJustThatLocation() {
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
    void searchByPrefix_caseSensitive_lowercaseNoMatch() {
        List<String> results = search.searchByPrefix("starbucks");
        assertTrue(results.isEmpty());
    }

    @Test
    void searchByPrefix_caseSensitive_correctCaseMatches() {
        assertFalse(search.searchByPrefix("UW").isEmpty());
        assertTrue(search.searchByPrefix("uw").isEmpty());
    }

    @Test
    void searchByPrefix_partialPrefix_matchesBothExtensions() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation("Alpha", List.of());
        s.addLocation("Alphabet", List.of());
        s.addLocation("Beta", List.of());
        List<String> results = s.searchByPrefix("Alpha");
        assertTrue(results.contains("Alpha"));
        assertTrue(results.contains("Alphabet"));
        assertFalse(results.contains("Beta"));
        assertEquals(2, results.size());
    }

    @Test
    void searchByPrefix_resultsAreLexicographicallySorted() {
        List<String> results = search.searchByPrefix("S");
        List<String> sorted = new ArrayList<>(results);
        Collections.sort(sorted);
        assertEquals(sorted, results);
    }

    @Test
    void searchByPrefix_emptyDataStore_returnsEmpty() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        assertTrue(s.searchByPrefix("Any").isEmpty());
    }

    @Test
    void searchByPrefix_prefixLongerThanAnyName_returnsEmpty() {
        assertTrue(search.searchByPrefix("Starbucks Extended Name").isEmpty());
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
    void searchByTag_nonExistentTag_returnsEmpty() {
        List<String> results = search.searchByTag("nonexistent");
        assertTrue(results.isEmpty());
    }

    @Test
    void searchByTag_tagWithOneMatch_returnsSingleLocation() {
        List<String> results = search.searchByTag("quiet");
        assertEquals(List.of("UW Library"), results);
    }

    @Test
    void searchByTag_multipleLocationsWithSameTag_returnsAll() {
        List<String> results = search.searchByTag("food");
        assertTrue(results.contains("Starbucks"));
        assertTrue(results.contains("Subway"));
        assertTrue(results.contains("Stan's Diner"));
        assertEquals(3, results.size());
    }

    @Test
    void searchByTag_emptyDataStore_returnsEmpty() {
        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        assertTrue(s.searchByTag("coffee").isEmpty());
    }

    @Test
    void searchByTag_emptyTagString_returnsEmpty() {
        assertTrue(search.searchByTag("").isEmpty());
    }

    @Test
    void searchByTag_caseSensitive_wrongCaseReturnsEmpty() {
        assertFalse(search.searchByTag("coffee").isEmpty());
        assertTrue(search.searchByTag("Coffee").isEmpty());
        assertTrue(search.searchByTag("COFFEE").isEmpty());
    }

    @Test
    void searchByTag_returnsDefensiveCopy_mutationDoesNotAffectIndex() {
        List<String> first = search.searchByTag("coffee");
        first.add("MutatedEntry");
        List<String> second = search.searchByTag("coffee");
        assertFalse(second.contains("MutatedEntry"));
        assertEquals(2, second.size());
    }

    // ---------- property-based tests comparing against SimpleTaggedLocationSearch ----------

    /**
     * For any set of locations added with the same tags, searchByTag must return
     * the same set of names as SimpleTaggedLocationSearch (order-independent).
     */
    @Property
    void property_searchByTag_matchesSimpleImpl(
            @ForAll @Size(min = 1, max = 10) List<@NotEmpty String> names,
            @ForAll @Size(min = 0, max = 5) List<@NotEmpty String> tags,
            @ForAll @NotEmpty String queryTag) {

        HashMapTaggedLocationSearch hashMap = new HashMapTaggedLocationSearch();
        SimpleTaggedLocationSearch simple = new SimpleTaggedLocationSearch();

        for (String name : names) {
            hashMap.addLocation(name, tags);
            simple.addLocation(name, tags);
        }

        List<String> hashMapResult = new ArrayList<>(hashMap.searchByTag(queryTag));
        List<String> simpleResult = new ArrayList<>(simple.searchByTag(queryTag));
        Collections.sort(hashMapResult);
        Collections.sort(simpleResult);

        assertEquals(simpleResult, hashMapResult);
    }

    /**
     * For any set of locations, searchByPrefix must return the same set of names
     * as SimpleTaggedLocationSearch (order-independent).
     */
    @Property
    void property_searchByPrefix_matchesSimpleImpl(
            @ForAll @Size(min = 1, max = 10) List<@AlphaChars @NotEmpty String> names,
            @ForAll @Size(min = 0, max = 5) List<@AlphaChars @NotEmpty String> tags,
            @ForAll @AlphaChars String prefix) {

        HashMapTaggedLocationSearch hashMap = new HashMapTaggedLocationSearch();
        SimpleTaggedLocationSearch simple = new SimpleTaggedLocationSearch();

        for (String name : names) {
            hashMap.addLocation(name, tags);
            simple.addLocation(name, tags);
        }

        List<String> hashMapResult = new ArrayList<>(hashMap.searchByPrefix(prefix));
        List<String> simpleResult = new ArrayList<>(simple.searchByPrefix(prefix));
        Collections.sort(hashMapResult);
        Collections.sort(simpleResult);

        assertEquals(simpleResult, hashMapResult);
    }

    /**
     * An empty prefix must return every location that was added (one entry per addLocation call).
     */
    @Property
    void property_emptyPrefix_returnsAllAddedLocations(
            @ForAll @Size(min = 1, max = 15) List<@AlphaChars @NotEmpty String> names,
            @ForAll @Size(min = 0, max = 5) List<@AlphaChars @NotEmpty String> tags) {

        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        for (String name : names) {
            s.addLocation(name, tags);
        }
        assertEquals(names.size(), s.searchByPrefix("").size());
    }

    /**
     * Every location must be findable by its own exact name as a prefix.
     */
    @Property
    void property_addedLocation_alwaysFoundByExactPrefix(
            @ForAll @AlphaChars @NotEmpty String name,
            @ForAll @Size(min = 0, max = 5) List<@AlphaChars @NotEmpty String> tags) {

        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation(name, tags);
        assertTrue(s.searchByPrefix(name).contains(name));
    }

    /**
     * Every location must be findable by each of its own tags.
     */
    @Property
    void property_addedLocation_alwaysFoundByItsOwnTags(
            @ForAll @AlphaChars @NotEmpty String name,
            @ForAll @Size(min = 1, max = 5) List<@AlphaChars @NotEmpty String> tags) {

        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        s.addLocation(name, tags);
        for (String tag : tags) {
            assertTrue(s.searchByTag(tag).contains(name),
                    "Expected '" + name + "' to be found under tag '" + tag + "'");
        }
    }

    /**
     * searchByPrefix results must always be in lexicographic order.
     */
    @Property
    void property_searchByPrefix_resultsAlwaysSorted(
            @ForAll @Size(min = 1, max = 20) List<@AlphaChars @NotEmpty String> names,
            @ForAll @AlphaChars String prefix) {

        HashMapTaggedLocationSearch s = new HashMapTaggedLocationSearch();
        for (String name : names) {
            s.addLocation(name, List.of());
        }

        List<String> results = s.searchByPrefix(prefix);
        List<String> sorted = new ArrayList<>(results);
        Collections.sort(sorted);

        assertEquals(sorted, results, "searchByPrefix results must be in lexicographic order");
    }
}
