/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;
import org.junit.Test;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public class FilterTest {

    /*
     * Testing strategy for writtenBy(List<Tweet> tweets, String username):
     * Partitions:
     * - Number of matching tweets: 0 (no matches), 1 (single match), >1 (multiple matches)
     * - Username case: same case, mixed case (case-insensitive)
     * - Input validity: null list, empty list, null username
     * Test cases:
     * - No matching tweets: Returns empty list
     * - Single matching tweet: Returns list with one tweet
     * - Multiple matching tweets: Returns list with all matches in order
     * - Case-insensitive match: Matches username regardless of case
     * - Empty list: Returns empty list
     * - Null list: Throws IllegalArgumentException
     * - Null username: Throws IllegalArgumentException
     *
     * Testing strategy for inTimespan(List<Tweet> tweets, Timespan timespan):
     * Partitions:
     * - Timestamp position: before timespan, at start, within, at end, after
     * - Number of tweets: 0 (empty), 1 (single), >1 (multiple)
     * - Input validity: null list, null timespan, empty list
     * Test cases:
     * - Tweet within timespan: Include
     * - Tweet at start: Include
     * - Tweet at end: Exclude (end-exclusive)
     * - Multiple tweets in timespan: Include all in order
     * - No tweets in timespan: Empty list
     * - Empty list: Empty list
     * - Null list: Throws IllegalArgumentException
     * - Null timespan: Throws IllegalArgumentException
     *
     * Testing strategy for containing(List<Tweet> tweets, List<String> words):
     * Partitions:
     * - Word presence: 0 (no matches), 1 (single word match), >1 (multiple word matches)
     * - Word case: same case, mixed case (case-insensitive)
     * - Word boundary: whole word match, partial word (no match)
     * - Input validity: null tweet list, null words list, empty tweet list, empty words list
     * Test cases:
     * - Single word match: Include tweets with word
     * - Multiple word matches: Include tweets with any word
     * - Case-insensitive match: Matches regardless of case
     * - No match: Empty list
     * - Partial word match: Exclude
     * - Empty tweet list: Empty list
     * - Empty words list: Empty list
     * - Null tweet list: Throws IllegalArgumentException
     * - Null words list: Throws IllegalArgumentException
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T09:00:00Z");
    private static final Instant d4 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "Alyssa", "Hello world", d1);
    private static final Tweet tweet4 = new Tweet(4, "bbitdiddle", "World of code", d2);
    private static final Tweet tweet5 = new Tweet(5, "charlie", "Category cat", d3);
    private static final Tweet tweet6 = new Tweet(6, "alyssa", "Late tweet", d4);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // Ensure assertions are enabled with VM argument: -ea
    }

    // Tests for writtenBy
    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "charlie");
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test
    public void testWrittenBySingleMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        assertEquals("expected single tweet", Arrays.asList(tweet1), result);
    }

    @Test
    public void testWrittenByMultipleMatches() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alyssa");
        assertEquals("expected multiple tweets in order", Arrays.asList(tweet1, tweet3), result);
    }

    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet3), "Alyssa");
        assertEquals("expected case-insensitive match", Arrays.asList(tweet1, tweet3), result);
    }

    @Test
    public void testWrittenByEmptyList() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(), "alyssa");
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrittenByNullList() {
        Filter.writtenBy(null, "alyssa");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWrittenByNullUsername() {
        Filter.writtenBy(Arrays.asList(tweet1), null);
    }

    // Tests for inTimespan
    @Test
    public void testInTimespanWithinRange() {
        Timespan timespan = new Timespan(d3, d2); // 09:00 to 11:00
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet6), timespan);
        assertEquals("expected tweets in range", Arrays.asList(tweet1), result);
    }

    @Test
    public void testInTimespanAtStart() {
        Timespan timespan = new Timespan(d1, d2); // 10:00 to 11:00
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1), timespan);
        assertEquals("expected tweet at start", Arrays.asList(tweet1), result);
    }

    @Test
    public void testInTimespanAtEnd() {
        Timespan timespan = new Timespan(d1, d2); // 10:00 to 11:00
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet2), timespan);
        assertTrue("expected empty list at end", result.isEmpty());
    }

    @Test
    public void testInTimespanMultipleTweets() {
        Timespan timespan = new Timespan(d3, d4); // 09:00 to 12:00
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet6), timespan);
        assertEquals("expected multiple tweets in order", Arrays.asList(tweet1, tweet2), result);
    }

    @Test
    public void testInTimespanNoMatch() {
        Timespan timespan = new Timespan(d3, d1); // 09:00 to 10:00
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet2, tweet6), timespan);
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test
    public void testInTimespanEmptyList() {
        Timespan timespan = new Timespan(d1, d2);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(), timespan);
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInTimespanNullList() {
        Filter.inTimespan(null, new Timespan(d1, d2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInTimespanNullTimespan() {
        Filter.inTimespan(Arrays.asList(tweet1), null);
    }

    // Tests for containing
    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        assertEquals("expected tweets with word", Arrays.asList(tweet1, tweet2), result);
    }

    @Test
    public void testContainingMultipleWords() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet3, tweet4), Arrays.asList("world", "talk"));
        assertEquals("expected tweets with any word", Arrays.asList(tweet1, tweet3, tweet4), result);
    }

    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet3, tweet4), Arrays.asList("WORLD"));
        assertEquals("expected case-insensitive match", Arrays.asList(tweet3, tweet4), result);
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("code"));
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test
    public void testContainingPartialWord() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet5), Arrays.asList("cat"));
        assertTrue("expected no match for partial word", result.isEmpty());
    }

    @Test
    public void testContainingEmptyTweetList() {
        List<Tweet> result = Filter.containing(Arrays.asList(), Arrays.asList("talk"));
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test
    public void testContainingEmptyWordsList() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1), Arrays.asList());
        assertTrue("expected empty list", result.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testContainingNullTweetList() {
        Filter.containing(null, Arrays.asList("talk"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testContainingNullWordsList() {
        Filter.containing(Arrays.asList(tweet1), null);
    }
}