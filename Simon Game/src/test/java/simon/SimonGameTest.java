package simon;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SimonGameTest {

    private SimonGame game;

    @BeforeEach
    void setUp() {
        game = new SimonGame(new FixedRandom());
    }

    @Test
    void extendSequenceAddsColor() {
        assertEquals(0, game.getSequence().size());
        game.extendSequence();
        assertEquals(1, game.getSequence().size());
    }

    @Test
    void validateAttemptSucceedsOnExactMatch() {
        game.extendSequence();
        game.extendSequence();
        List<Color> attempt = game.getSequence();
        assertTrue(game.validateAttempt(attempt));
        assertEquals(2, game.getScore());
    }

    @Test
    void validateAttemptFailsOnMismatch() {
        game.extendSequence();
        List<Color> attempt = Arrays.asList(Color.GREEN, Color.RED);
        assertFalse(game.validateAttempt(attempt));
        assertEquals(0, game.getScore());
    }

    private static class FixedRandom extends Random {
        private static final long serialVersionUID = 1L;
        private int index = 0;

        @Override
        public int nextInt(int bound) {
            int[] values = {0, 1, 2, 3};
            int result = values[index % values.length];
            index++;
            return result;
        }
    }
}
