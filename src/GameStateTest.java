/* ECE422C Mastermind Multiplayer Lab
 * Unit Tests
 * 
 * This file contains unit tests for the GameState class.
 * Writing good tests is a crucial software engineering skill!
 * 
 * LEARNING OBJECTIVES:
 * - Writing comprehensive unit tests
 * - Testing edge cases
 * - Test-driven development principles
 * 
 * ESTIMATED TIME: 2-3 hours
 * 
 * To run tests: ./run-tests.sh
 */

public class GameStateTest {
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   GameState Unit Tests");
        System.out.println("========================================\n");

        runAllTests();

        System.out.println("\n========================================");
        System.out.println("   Test Results");
        System.out.println("========================================");
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("Total Tests:  " + (testsPassed + testsFailed));
        
        if (testsFailed == 0) {
            System.out.println("\n✓ All tests passed!");
        } else {
            System.out.println("\n✗ Some tests failed.");
            System.exit(1);
        }
    }

    private static void runAllTests() {
        testAllCorrect();
        testNoMatches();
        testSomeCorrectPosition();
        testSomeCorrectColor();
        testMixedMatches();
        testDuplicateColorsInGuess();
        testDuplicateColorsInCode();
        testComplexDuplicates();
        testAllSameColor();
        testEdgeCases();
    }

    /**
     * TODO 1: Test Perfect Match (15 minutes)
     * 
     * Test when guess exactly matches the secret code.
     * 
     * Steps:
     * 1. Create a GameState with secretCode "BGRP"
     * 2. Evaluate guess "BGRP"
     * 3. Assert result[0] (black pegs) == 4
     * 4. Assert result[1] (white pegs) == 0
     * 
     * This tests the winning condition!
     */
    private static void testAllCorrect() {
        System.out.println("Test: All positions correct (perfect match)");
        
        // TODO: Create GameState with a known code
        GameState gameState = new GameState("BGRP");
        
        // TODO: Evaluate matching guess
        int[] result = gameState.evaluateGuess("BGRP");
        
        // TODO: Assert 4 black pegs, 0 white pegs
        // TODO: Call assertResult with your values
        assertResult("Perfect match", result, 4, 0);
    }

    /**
     * TODO 2: Test No Matches (15 minutes)
     * 
     * Test when guess has no colors in common with secret code.
     * 
     * Steps:
     * 1. Create GameState with secretCode "BGRP"
     * 2. Evaluate guess "YYOO" (no matching colors)
     * 3. Assert result[0] == 0 (no black pegs)
     * 4. Assert result[1] == 0 (no white pegs)
     */
    private static void testNoMatches() {
        System.out.println("Test: No color matches");
        
        // TODO: Test case where no colors match at all
        GameState gameState = new GameState("BGRP");
        int[] result = gameState.evaluateGuess("YYOO");
        assertResult("No matches", result, 0, 0);
    }

    /**
     * TODO 3: Test Correct Positions Only (20 minutes)
     * 
     * Test when some colors are in correct positions.
     * 
     * Steps:
     * 1. Create GameState with secretCode "BGRP"
     * 2. Evaluate guess "BYRY" (B and R are correct positions)
     * 3. Assert result[0] == 2 (two black pegs)
     * 4. Assert result[1] == 0 (no white pegs)
     * 
     * This tests exact position matching without any color-only matches.
     */
    private static void testSomeCorrectPosition() {
        System.out.println("Test: Some correct positions, no wrong positions");
        
        // TODO: Test partial correct positions
        GameState gameState = new GameState("BGRP");
        int[] result = gameState.evaluateGuess("BYRY");
        assertResult("Some correct positions", result, 2, 0);
    }

    /**
     * TODO 4: Test Correct Colors, Wrong Positions (20 minutes)
     * 
     * Test when colors match but are all in wrong positions.
     * 
     * Steps:
     * 1. Create GameState with secretCode "BGRP"
     * 2. Evaluate guess "PRBG" (all colors present, all wrong positions)
     * 3. Assert result[0] == 0 (no black pegs)
     * 4. Assert result[1] == 4 (four white pegs)
     * 
     * This is a tricky case - all colors right but positions wrong!
     */
    private static void testSomeCorrectColor() {
        System.out.println("Test: Correct colors in wrong positions");
        
        // TODO: Test all colors present but wrong positions
        GameState gameState = new GameState("BGRP");
        int[] result = gameState.evaluateGuess("PRBG");
        assertResult("Correct colors, wrong positions", result, 0, 4);
    }

    /**
     * TODO 5: Test Mixed Results (25 minutes)
     * 
     * Test when there are both correct positions and correct colors.
     * 
     * Steps:
     * 1. Create GameState with secretCode "BGRP"
     * 2. Evaluate guess "BGYO" where:
     *    - B is correct position (black peg)
     *    - G is correct position (black peg)
     *    - Y doesn't match anything
     *    - O doesn't match anything
     * 3. Assert result[0] == 2 (two black pegs)
     * 4. Assert result[1] == 0 (no white pegs)
     * 
     * Then test another case:
     * 1. Use secretCode "BGRP"
     * 2. Evaluate guess "RBYO" where:
     *    - R is in code but wrong position (white peg)
     *    - B is in code but wrong position (white peg)
     *    - Y doesn't match
     *    - O doesn't match
     * 3. Assert result[0] == 0
     * 4. Assert result[1] == 2
     */
    private static void testMixedMatches() {
        System.out.println("Test: Mixed correct positions and colors");
        
        // TODO: Test mix of black and white pegs
        GameState gameState1 = new GameState("BGRP");
        int[] result1 = gameState1.evaluateGuess("BGYO");
        assertResult("Mixed case 1", result1, 2, 0);
        
        GameState gameState2 = new GameState("BGRP");
        int[] result2 = gameState2.evaluateGuess("RBYO");
        assertResult("Mixed case 2", result2, 0, 2);
    }

    /**
     * TODO 6: Test Duplicate Colors in Guess (30 minutes)
     * 
     * Important edge case: What if guess has duplicate colors?
     * 
     * Example:
     * - Secret: "BGRP"
     * - Guess:  "BBBB"
     * - Only the first B should match (1 black peg)
     * - The other B's don't match anything (0 white pegs for them)
     * 
     * Steps:
     * 1. Create GameState with secretCode "BGRP"
     * 2. Evaluate guess "BBBB"
     * 3. Assert result[0] == 1 (only one B matches)
     * 4. Assert result[1] == 0 (other B's don't count)
     * 
     * Test another case:
     * 1. Use secretCode "BGRP"
     * 2. Evaluate guess "GGGG"
     * 3. Should get 1 black, 0 white
     */
    private static void testDuplicateColorsInGuess() {
        System.out.println("Test: Duplicate colors in guess");
        
        // TODO: Test when guess has repeated colors
        GameState gameState1 = new GameState("BGRP");
        int[] result1 = gameState1.evaluateGuess("BBBB");
        assertResult("Duplicate B in guess", result1, 1, 0);
        
        GameState gameState2 = new GameState("BGRP");
        int[] result2 = gameState2.evaluateGuess("GGGG");
        assertResult("Duplicate G in guess", result2, 1, 0);
    }

    /**
     * TODO 7: Test Duplicate Colors in Secret Code (30 minutes)
     * 
     * Another edge case: What if the secret code has duplicates?
     * 
     * Example:
     * - Secret: "BBGR"
     * - Guess:  "BOPY"
     * - First B matches (1 black peg)
     * - Second B in code doesn't match anything in guess
     * - O doesn't match, P doesn't match, Y doesn't match
     * - Result: 1 black, 0 white
     * 
     * Steps:
     * 1. Create GameState with secretCode "BBGR"
     * 2. Evaluate guess "BOPY"
     * 3. Assert result[0] == 1
     * 4. Assert result[1] == 0
     * 
     * Test another case with white pegs:
     * 1. Use secretCode "BBGR"
     * 2. Evaluate guess "OPBY"
     * 3. Should get 0 black (no exact matches), 2 white (B and G in wrong positions)
     */
    private static void testDuplicateColorsInCode() {
        System.out.println("Test: Duplicate colors in secret code");
        
        // TODO: Test when secret code has repeated colors
        GameState gameState1 = new GameState("BBGR");
        int[] result1 = gameState1.evaluateGuess("BOPY");
        assertResult("Duplicate B in code", result1, 1, 0);
        
        GameState gameState2 = new GameState("BBGR");
        int[] result2 = gameState2.evaluateGuess("OPBY");
        // Secret: BBGR, Guess: OPBY
        // B at position 2 in guess matches B at position 0 or 1 in code (1 white)
        // No other matches
        assertResult("Duplicate B in code with white pegs", result2, 0, 1);
    }

    /**
     * TODO 8: Test Complex Duplicate Scenario (30 minutes)
     * 
     * Most complex case: Duplicates in both guess and code!
     * 
     * Example:
     * - Secret: "BBRR"
     * - Guess:  "RBBR"
     * - Position 0: R vs B - wrong (check for white later)
     * - Position 1: B vs B - correct! (1 black)
     * - Position 2: B vs R - wrong (check for white later)
     * - Position 3: R vs R - correct! (1 black)
     * - Now check colors in wrong positions:
     *   * R at position 0 matches B at position 0 in code? No, that's matched
     *   * R at position 0 matches R at position 2 in code? Yes! (1 white)
     *   * B at position 2 matches B at position 1 in code? No, already matched
     *   * B at position 2 matches B at position 0 in code? Yes! (1 white)
     * - Wait, that's not right! Each code position can only be matched once
     * - Correct answer: 2 black (positions 1 and 3), 2 white (the unmatched B and R)
     * 
     * Steps:
     * 1. Create GameState with "BBRR"
     * 2. Evaluate guess "RBBR"
     * 3. Figure out the correct answer by hand first!
     * 4. Assert the result matches your calculation
     */
    private static void testComplexDuplicates() {
        System.out.println("Test: Complex duplicate scenario");
        
        // TODO: Test the most complex case with duplicates in both
        // Hint: Work out the answer by hand first!
        // Secret: "BBRR", Guess: "RBBR"
        // Position 0: R vs B - no match (check white later)
        // Position 1: B vs B - match! (1 black)
        // Position 2: B vs R - no match (check white later)
        // Position 3: R vs R - match! (1 black)
        // White pegs: R at pos 0 matches R at pos 2 in code (1 white)
        //            B at pos 2 matches B at pos 0 in code (1 white)
        // Expected: 2 black, 2 white
        GameState gameState = new GameState("BBRR");
        int[] result = gameState.evaluateGuess("RBBR");
        assertResult("Complex duplicates", result, 2, 2);
    }

    /**
     * TODO 9: Test All Same Color (15 minutes)
     * 
     * Edge case: What if everything is the same color?
     * 
     * Steps:
     * 1. Create GameState with "BBBB"
     * 2. Evaluate guess "BBBB"
     * 3. Assert result[0] == 4, result[1] == 0 (perfect match)
     * 
     * Also test:
     * 1. Use "BBBB" as secret
     * 2. Evaluate "GGGG" as guess
     * 3. Assert result[0] == 0, result[1] == 0 (no matches)
     */
    private static void testAllSameColor() {
        System.out.println("Test: All same color");
        
        // TODO: Test monochrome cases
        GameState gameState1 = new GameState("BBBB");
        int[] result1 = gameState1.evaluateGuess("BBBB");
        assertResult("All same color match", result1, 4, 0);
        
        GameState gameState2 = new GameState("BBBB");
        int[] result2 = gameState2.evaluateGuess("GGGG");
        assertResult("All same color no match", result2, 0, 0);
    }

    /**
     * TODO 10: Test Additional Edge Cases (20 minutes)
     * 
     * Think of other edge cases to test:
     * - What if the code is "RGBP" and guess is "PRGB"? (all colors, rotated)
     * - What about "BYRG" vs "RGYB"? (some matches)
     * - Test with all 6 available colors
     * 
     * Add at least 2 more test cases you think are important!
     */
    private static void testEdgeCases() {
        System.out.println("Test: Additional edge cases");
        
        // TODO: Add your own creative test cases!
        // Test 1: All colors rotated
        GameState gameState1 = new GameState("RGBP");
        int[] result1 = gameState1.evaluateGuess("PRGB");
        assertResult("All colors rotated", result1, 0, 4);
        
        // Test 2: Some matches with different colors
        GameState gameState2 = new GameState("BYRG");
        int[] result2 = gameState2.evaluateGuess("RGYB");
        assertResult("Mixed rotation", result2, 0, 4);
        
        // Test 3: Two correct positions, two wrong positions
        GameState gameState3 = new GameState("BGRP");
        int[] result3 = gameState3.evaluateGuess("BPRG");
        // Secret: BGRP, Guess: BPRG
        // Position 0: B vs B - match (1 black)
        // Position 2: R vs R - match (1 black)
        // White: G at pos 1 in code matches G at pos 3 in guess (1 white)
        //        P at pos 3 in code matches P at pos 1 in guess (1 white)
        assertResult("Two correct, two wrong positions", result3, 2, 2);
    }

    /**
     * Helper method to assert test results
     */
    private static void assertResult(String testName, int[] result, int expectedBlack, int expectedWhite) {
        if (result[0] == expectedBlack && result[1] == expectedWhite) {
            System.out.println("  ✓ PASS: " + testName);
            System.out.println("    Expected: " + expectedBlack + " black, " + expectedWhite + " white");
            System.out.println("    Got:      " + result[0] + " black, " + result[1] + " white\n");
            testsPassed++;
        } else {
            System.out.println("  ✗ FAIL: " + testName);
            System.out.println("    Expected: " + expectedBlack + " black, " + expectedWhite + " white");
            System.out.println("    Got:      " + result[0] + " black, " + result[1] + " white\n");
            testsFailed++;
        }
    }
}
