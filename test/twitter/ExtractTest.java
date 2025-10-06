/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class ExtractTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testGetTimespanTwoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }
    
    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    // ----------- ADDITIONAL TEST CASES BELOW -----------

    @Test
    public void testGetTimespanOneTweet() {
        Timespan timespan = Extract.getTimespan(Collections.singletonList(tweet1));
        assertEquals("start==end for one tweet", d1, timespan.getStart());
        assertEquals("start==end for one tweet", d1, timespan.getEnd());
    }

    @Test
    public void testGetTimespanOutOfOrder() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1));
        assertEquals("earliest", d1, timespan.getStart());
        assertEquals("latest", d2, timespan.getEnd());
    }

    @Test
    public void testGetMentionedUsersOneMention() {
        Tweet tweet = new Tweet(3, "bob", "hello @Alice nice to meet you", d1);
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet));
        assertEquals("expected one mention",
            new HashSet<>(Arrays.asList("alice")), mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersMultipleMentionsSameTweet() {
        Tweet tweet = new Tweet(4, "bob", "@alice @charlie both mentioned", d1);
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet));
        assertEquals("expected two mentions",
            new HashSet<>(Arrays.asList("alice","charlie")), mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersCaseInsensitive() {
        Tweet tweetA = new Tweet(5, "bob", "hi @Alice", d1);
        Tweet tweetB = new Tweet(6, "bob", "hello @alice", d2);
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweetA,tweetB));
        assertEquals("expected one normalized mention",
            new HashSet<>(Arrays.asList("alice")), mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersIgnoresEmails() {
        Tweet tweet = new Tweet(7, "bob", "contact me at bob@example.com or @Support", d1);
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet));
        assertEquals("expected only real mention",
            new HashSet<>(Arrays.asList("support")), mentionedUsers);
    }

    @Test
    public void testGetMentionedUsersAcrossMultipleTweets() {
        Tweet t1 = new Tweet(8, "bob", "@alice hi", d1);
        Tweet t2 = new Tweet(9, "charlie", "hello @bob", d2);
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(t1,t2));
        assertEquals("expected mentions from both tweets",
            new HashSet<>(Arrays.asList("alice","bob")), mentionedUsers);
    }
}
