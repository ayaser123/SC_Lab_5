package twitter;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extract provides methods to extract information from a list of tweets.
 */
public class Extract {

    /**
     * Get the time period spanned by tweets.
     * @param tweets list of tweets with distinct timestamps, not null
     * @return a Timespan containing the earliest and latest timestamps
     * @throws IllegalArgumentException if the list is null or empty
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
        if (tweets == null || tweets.isEmpty()) {
            throw new IllegalArgumentException("Tweet list cannot be null or empty");
        }
        Instant start = tweets.get(0).getTimestamp();
        Instant end = start;
        for (Tweet tweet : tweets) {
            Instant timestamp = tweet.getTimestamp();
            if (timestamp.isBefore(start)) {
                start = timestamp;
            }
            if (timestamp.isAfter(end)) {
                end = timestamp;
            }
        }
        return new Timespan(start, end);
    }

    /**
     * Get usernames mentioned in a list of tweets.
     * @param tweets list of tweets, not null
     * @return a set of usernames mentioned in the tweets (without @, case-insensitive)
     * @throws IllegalArgumentException if the list is null
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        if (tweets == null) {
            throw new IllegalArgumentException("Tweet list cannot be null");
        }
        Set<String> users = new HashSet<>();
        // Updated regex: Starts with letter/underscore, followed by alphanumeric/underscore
        // Ignores invalid like @123 (starts with digit) and @ (standalone)
        Pattern pattern = Pattern.compile("@([a-zA-Z_][a-zA-Z0-9_]*)");
        for (Tweet tweet : tweets) {
            Matcher matcher = pattern.matcher(tweet.getText());
            while (matcher.find()) {
                users.add(matcher.group(1).toLowerCase());
            }
        }
        return users;
    }
}