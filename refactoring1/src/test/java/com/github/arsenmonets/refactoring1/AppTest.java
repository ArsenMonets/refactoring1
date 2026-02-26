package com.github.arsenmonets.refactoring1;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class AppTest {
    private Game game;
    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();
    private final PrintStream standardOut = System.out;

    @BeforeEach
    void setUp() {
        game = new Game();
        System.setOut(new PrintStream(outputStreamCaptor)); 
    }

    @AfterEach
    void tearDown() {
        System.setOut(standardOut); 
    }

    @Test
    void testPlayerAddition() {
        game.add("Chet");
        assertEquals(1, game.howManyPlayers(), "Player count should be 1");
        assertEquals("Chet", game.players.get(0), "First player name should match");
    }
    
    @Test
    void testIsPlayableWithTwoPlayers() {
        game.add("Chet");
        assertFalse(game.isPlayable(), "Game should not be playable with 1 player");
        game.add("Pat");
        assertTrue(game.isPlayable(), "Game should be playable with 2 players");
    }

    @Test
    void testInitialPositionIsZero() {
        assertEquals(0, game.places[0], "Initial position should be 0");
    }

    @Test
    void testStandardMovement() {
        game.add("Chet");
        game.roll(3);
        assertEquals(3, game.places[0], "Position should be 3 after rolling 3");
    }

    @Test
    void testBoardCircularMovement() {
        game.add("Chet");
        game.add("Pat");

        game.roll(10); 
        game.wasCorrectlyAnswered(); 

        game.roll(1); 
        game.wasCorrectlyAnswered(); 

        game.roll(4); 
        assertEquals(2, game.places[0], "Position should wrap around board to 2");
    }

    @Test
    void testPenaltyBoxStatus() {
        game.add("Chet");
        game.roll(1);
        game.wrongAnswer();
        assertTrue(game.inPenaltyBox[0], "Player should be in penalty box after wrong answer");
    }

    @Test
    void testEscapeFromPenaltyBox() {
        game.add("Chet");
        game.add("Pat"); 
        
        game.roll(1);
        game.wrongAnswer(); 
        
        game.roll(1);
        game.wasCorrectlyAnswered(); 
        
        game.roll(3); 
        
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("is getting out of the penalty box"), "Output should confirm escape"); 
        assertFalse(game.inPenaltyBox[0], "Status in array should be false");
    }

    @Test
    void testStayInPenaltyBox() {
        game.add("Chet");
        game.add("Pat");
        
        game.roll(1);
        game.wrongAnswer(); 
        
        game.roll(1);
        game.wasCorrectlyAnswered(); 
        
        game.roll(4); 
        
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("is not getting out of the penalty box"), "Output should confirm stay"); 
        assertTrue(game.inPenaltyBox[0], "Status in array should remain true");
    }

    @Test
    void testCoinsAwarded() {
        game.add("Chet");
        game.roll(2);
        game.wasCorrectlyAnswered();
        assertEquals(1, game.purses[0], "Player should have 1 coin after correct answer");
    }

    @Test
    void testCategoryComparisonThroughOutput() {
        game.add("Chet");
        game.roll(1); 
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("The category is Science"), "Category on cell 1 should be Science");
    }

    @Test
    void testVictoryCondition() {
        game.add("Chet");
        game.add("Pat");
        for(int i = 0; i < 5; i++) {
            game.roll(1);
            game.wasCorrectlyAnswered(); 
            game.roll(1);
            game.wasCorrectlyAnswered(); 
        }
        game.roll(1);
        boolean gameContinues = game.wasCorrectlyAnswered();
        assertFalse(gameContinues, "Game should end when player reaches 6 coins");
    }
    
    @Test
    void testQuestionsLimit() {
        game.add("Chet");
        game.add("Pat");
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 50; i++) {
                game.roll(0); 
                game.wasCorrectlyAnswered();
                game.roll(0);
                game.wasCorrectlyAnswered(); 
            }
        }, "Game should not throw exception when questions run out");
    }
}