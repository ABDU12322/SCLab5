/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     * 
     * * Testing strategy:
     *
     * For writtenBy:
     *  - author present in one tweet
     *  - author present in multiple tweets
     *  - author absent
     *  - case-insensitive matching
     *
     * For inTimespan:
     *  - both tweets in timespan
     *  - only one tweet in timespan
     *  - no tweets in timespan
     *  - boundary times inclusive
     *
     * For containing:
     *  - one keyword matches one tweet
     *  - one keyword matches multiple tweets
     *  - multiple keywords match multiple tweets
     *  - no keyword matches
     *  - case-insensitive keyword match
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
    public void testWrittenByMultipleTweetsSingleResult() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet1));
    }
    
    @Test
    public void testInTimespanMultipleTweetsMultipleResults() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(testStart, testEnd));
        
        assertFalse("expected non-empty list", inTimespan.isEmpty());
        assertTrue("expected list to contain tweets", inTimespan.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet1));
    }
    
    @Test
    public void testContaining() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        
        assertFalse("expected non-empty list", containing.isEmpty());
        assertTrue("expected list to contain tweets", containing.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }
    @Test
    public void testWrittenBySingleTweet() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        assertEquals(1, result.size());
        assertTrue(result.contains(tweet1));
    }

    @Test
    public void testWrittenByMultipleTweets() {
        Tweet t3 = new Tweet(3, "alyssa", "second tweet", d2);
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, t3, tweet2), "alyssa");
        assertEquals("expected 2 tweets from alyssa", 2, result.size());
        assertTrue(result.contains(tweet1));
        assertTrue(result.contains(t3));
    }

    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "nobody");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "ALYSSA");
        assertEquals(1, result.size());
        assertTrue(result.contains(tweet1));
    }

    @Test
    public void testInTimespanBothTweets() {
        Instant start = Instant.parse("2016-02-17T09:00:00Z");
        Instant end = Instant.parse("2016-02-17T12:00:00Z");
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(start, end));
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2)));
    }

    @Test
    public void testInTimespanOnlyOneTweet() {
        Instant start = Instant.parse("2016-02-17T10:30:00Z");
        Instant end = Instant.parse("2016-02-17T12:00:00Z");
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(start, end));
        assertEquals(1, result.size());
        assertTrue(result.contains(tweet2));
    }

    @Test
    public void testInTimespanNoTweets() {
        Instant start = Instant.parse("2016-02-17T12:30:00Z");
        Instant end = Instant.parse("2016-02-17T13:00:00Z");
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(start, end));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespanBoundaryInclusive() {
        Instant start = d1; // start exactly at tweet1 time
        Instant end = d2;   // end exactly at tweet2 time
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(start, end));
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2)));
    }

    @Test
    public void testContainingSingleKeywordSingleTweet() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("reasonable"));
        assertEquals(1, result.size());
        assertTrue(result.contains(tweet1));
    }

    @Test
    public void testContainingSingleKeywordMultipleTweets() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2)));
    }

    @Test
    public void testContainingMultipleKeywordsAnyMatch() {
        Tweet t3 = new Tweet(3, "bob", "hello world", d1);
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2, t3), Arrays.asList("hello", "rivest"));
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2, t3)));
    }

    @Test
    public void testContainingNoMatch() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("banana"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingCaseInsensitiveKeyword() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("RIVEST"));
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Arrays.asList(tweet1, tweet2)));
    }


    /*
     * Warning: all the tests you write here must be runnable against any Filter
     * class that follows the spec. It will be run against several staff
     * implementations of Filter, which will be done by overwriting
     * (temporarily) your version of Filter with the staff's version.
     * DO NOT strengthen the spec of Filter or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Filter, because that means you're testing a stronger
     * spec than Filter says. If you need such helper methods, define them in a
     * different class. If you only need them in this test class, then keep them
     * in this test class.
     */

}
