/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.junit.Test;

public class ExtractTest {

    /*
     * Testing strategy for getTimespan(List<Tweet> tweets):
     * Partitions:
     * - Number of tweets: 0 (empty list), 1 (single tweet), >1 (multiple tweets)
     * - Timestamp ordering: chronological, reverse chronological, identical timestamps
     * - Input validity: null list, non-null list
     * Test cases:
     * - Empty list: Throws IllegalArgumentException (underdetermined spec)
     * - Single tweet: Start and end are the same timestamp
     * - Multiple tweets: Start is earliest, end is latest
     * - Identical timestamps: Start equals end
     * - Null list: Throws IllegalArgumentException
     *
     * Testing strategy for getMentionedUsers(List<Tweet> tweets):
     * Partitions:
     * - Number of mentions: 0 (no mentions), 1 (single mention), >1 (multiple mentions)
     * - Username case: same case, mixed case (case-insensitive)
     * - Mention validity: valid (@[A-Za-z0-9_]+), invalid (@, @123, @alice!)
     * - Input validity: null list, empty list, non-empty list
     * Test cases:
     * - No mentions: Returns empty set
     * - Single mention: Returns set with one username
     * - Multiple mentions: Returns set with unique usernames, case-insensitive
     * - Invalid mentions: Ignores invalid patterns
     * - Empty list: Returns empty set
     * - Null list: Throws IllegalArgumentException
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T10:00:00Z"); // Same as d1

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "Talking to @bob", d1);
    private static final Tweet tweet4 = new Tweet(4, "bbitdiddle", "Hi @Alice @bob", d2);
    private static final Tweet tweet5 = new Tweet(5, "charlie", "Invalid @123 @ mentions", d3);
    private static final Tweet tweet6 = new Tweet(6, "alyssa", "Same time @david", d3);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // Tests for getTimespan
    @Test
    public void testGetTimespanTwoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    @Test
    public void testGetTimespanSingleTweet() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d1, timespan.getEnd());
    }

    @Test
    public void testGetTimespanSameTimestamps() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet6));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d1, timespan.getEnd());
    }

    @Test
    public void testGetTimespanReverseOrder() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1));
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetTimespanEmptyList() {
        Extract.getTimespan(Arrays.asList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetTimespanNullList() {
        Extract.getTimespan(null);
    }

    // Tests for getMentionedUsers
    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    @Test
    public void testGetMentionedUsersSingleMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3));
        assertEquals("expected single user", new HashSet<>(Arrays.asList("bob")), mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersMultipleMentions() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3, tweet4));
        assertEquals("expected multiple users",
                new HashSet<>(Arrays.asList("bob", "alice")),
                mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersCaseInsensitive() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet4));
        assertEquals("expected case-insensitive users",
                new HashSet<>(Arrays.asList("alice", "bob")),
                mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersInvalidMentions() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet5));
        assertTrue("expected empty set for invalid mentions", mentionedUsers.isEmpty());
    }

    @Test
    public void testGetMentionedUsersEmptyList() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList());
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetMentionedUsersNullList() {
        Extract.getMentionedUsers(null);
    }
}