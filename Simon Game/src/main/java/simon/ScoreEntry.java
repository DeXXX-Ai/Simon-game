package simon;

import java.util.Objects;

/**
 * Immutable score entry for leaderboard.
 */
public record ScoreEntry(String player, int score) implements Comparable<ScoreEntry> {
    public ScoreEntry {
        Objects.requireNonNull(player, "player");
        if (player.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank");
        }
        if (score < 0) {
            throw new IllegalArgumentException("Score must be non-negative");
        }
    }

    @Override
    public int compareTo(ScoreEntry other) {
        int scoreCompare = Integer.compare(other.score, this.score);
        if (scoreCompare != 0) {
            return scoreCompare;
        }
        return this.player.compareToIgnoreCase(other.player);
    }

    public static ScoreEntry parse(String line) {
        String[] parts = line.split("\\|", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid score line: " + line);
        }
        String name = parts[0].trim();
        int parsedScore = Integer.parseInt(parts[1].trim());
        return new ScoreEntry(name, parsedScore);
    }

    public String toLine() {
        return player + "|" + score;
    }
}
