/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.time.Instant;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Filter consists of methods that filter a list of tweets for those matching a condition.
 */
public class Filter {

    /**
     * Find tweets written by a particular user.
     * @param tweets a list of tweets with distinct ids, not modified by this method.
     * @param username Twitter username, required to be a valid Twitter username as
     *                 defined by Tweet.getAuthor()'s spec.
     * @return all and only the tweets in the list whose author is username,
     *         in the same order as in the input list.
     * @throws IllegalArgumentException if tweets or username is null
     */
    public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
        if (tweets == null || username == null) {
            throw new IllegalArgumentException("Inputs cannot be null");
        }
        List<Tweet> result = new ArrayList<>();
        for (Tweet tweet : tweets) {
            if (tweet.getAuthor().equalsIgnoreCase(username)) {
                result.add(tweet);
            }
        }
        return result;
    }

    /**
     * Find tweets that were sent during a particular timespan.
     * @param tweets a list of tweets with distinct ids, not modified by this method.
     * @param timespan timespan
     * @return all and only the tweets in the list that were sent during the timespan,
     *         in the same order as in the input list.
     * @throws IllegalArgumentException if tweets or timespan is null
     */
    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        if (tweets == null || timespan == null) {
            throw new IllegalArgumentException("Inputs cannot be null");
        }
        List<Tweet> result = new ArrayList<>();
        for (Tweet tweet : tweets) {
            Instant timestamp = tweet.getTimestamp();
            if (!timestamp.isBefore(timespan.getStart()) && timestamp.isBefore(timespan.getEnd())) {
                result.add(tweet);
            }
        }
        return result;
    }

    /**
     * Find tweets that contain certain words.
     * @param tweets a list of tweets with distinct ids, not modified by this method.
     * @param words a list of words to search for in the tweets.
     *              A word is a nonempty sequence of nonspace characters.
     * @return all and only the tweets in the list such that the tweet text (when
     *         represented as a sequence of nonempty words bounded by space characters
     *         and the ends of the string) includes *at least one* of the words
     *         found in the words list. Word comparison is not case-sensitive,
     *         so "Obama" is the same as "obama". The returned tweets are in the
     *         same order as in the input list.
     * @throws IllegalArgumentException if tweets or words is null
     */
    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        if (tweets == null || words == null) {
            throw new IllegalArgumentException("Inputs cannot be null");
        }
        List<Tweet> result = new ArrayList<>();
        if (words.isEmpty()) {
            return result; // Empty words list returns empty list
        }
        for (Tweet tweet : tweets) {
            String text = tweet.getText();
            for (String word : words) {
                String regex = "\\b" + Pattern.quote(word) + "\\b";
                Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(text);
                if (matcher.find()) {
                    result.add(tweet);
                    break; // Stop checking words once a match is found
                }
            }
        }
        return result;
    }
}