/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Extract consists of methods that extract information from a list of tweets.
 * 
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */
public class Extract {

    /**
     * Get the time period spanned by tweets.
     * 
     * @param tweets
     *            list of tweets with distinct ids, not modified by this method.
     * @return a minimum-length time interval that contains the timestamp of
     *         every tweet in the list.
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
        if (tweets == null || tweets.isEmpty()) {
            // Could either throw or return an empty timespan; 
            // MIT spec expects: undefined for empty input, but we can return null
            return null;
        }

        Instant earliest = tweets.get(0).getTimestamp();
        Instant latest = earliest;

        for (Tweet tweet : tweets) {
            Instant timestamp = tweet.getTimestamp();
            if (timestamp.isBefore(earliest)) {
                earliest = timestamp;
            }
            if (timestamp.isAfter(latest)) {
                latest = timestamp;
            }
        }

        return new Timespan(earliest, latest);
    }

    /**
     * Get usernames mentioned in a list of tweets.
     * 
     * @param tweets
     *            list of tweets with distinct ids, not modified by this method.
     * @return the set of usernames who are mentioned in the text of the tweets.
     *         A username-mention is "@" followed by a Twitter username (as
     *         defined by Tweet.getAuthor()'s spec).
     *         The username-mention cannot be immediately preceded or followed by any
     *         character valid in a Twitter username.
     *         For this reason, an email address like bitdiddle@mit.edu does NOT 
     *         contain a mention of the username mit.
     *         Twitter usernames are case-insensitive, and the returned set may
     *         include a username at most once.
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        Set<String> mentionedUsers = new HashSet<>();
        if (tweets == null || tweets.isEmpty()) {
            return mentionedUsers;
        }

        for (Tweet tweet : tweets) {
            String text = tweet.getText();
            int n = text.length();

            for (int i = 0; i < n; i++) {
                if (text.charAt(i) == '@') {
                    // Check preceding char validity
                    if (i > 0) {
                        char prev = text.charAt(i - 1);
                        if (Character.isLetterOrDigit(prev) || prev == '_') {
                            continue; // skip if invalid mention (like inside email)
                        }
                    }

                    // Collect username characters after @
                    int j = i + 1;
                    StringBuilder username = new StringBuilder();
                    while (j < n) {
                        char c = text.charAt(j);
                        if (Character.isLetterOrDigit(c) || c == '_') {
                            username.append(c);
                            j++;
                        } else {
                            break;
                        }
                    }

                    // Add if we found a non-empty username
                    if (username.length() > 0) {
                        mentionedUsers.add(username.toString().toLowerCase());
                    }

                    // Move index to end of username to avoid overlapping
                    i = j - 1;
                }
            }
        }

        return mentionedUsers;
    }

}
