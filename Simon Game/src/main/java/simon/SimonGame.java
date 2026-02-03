package simon;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Core Simon game logic (sequence generation and validation).
 */
public class SimonGame {
    private final Random random;
    private final List<Color> sequence = new ArrayList<>();
    private int score = 0;

    public SimonGame() {
        this(new SecureRandom());
    }

    public SimonGame(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public void reset() {
        sequence.clear();
        score = 0;
    }

    public List<Color> getSequence() {
        return new ArrayList<>(sequence);
    }

    public int getScore() {
        return score;
    }

    public Color extendSequence() {
        Color[] values = Color.values();
        Color next = values[random.nextInt(values.length)];
        sequence.add(next);
        return next;
    }

    public boolean validateAttempt(List<Color> attempt) {
        if (attempt == null || attempt.size() != sequence.size()) {
            return false;
        }
        for (int i = 0; i < sequence.size(); i++) {
            if (sequence.get(i) != attempt.get(i)) {
                return false;
            }
        }
        score = sequence.size();
        return true;
    }
}
