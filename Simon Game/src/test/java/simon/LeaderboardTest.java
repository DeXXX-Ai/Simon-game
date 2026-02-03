package simon;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LeaderboardTest {

    @TempDir
    Path tempDir;

    @Test
    void keepsTopTenDescending() throws IOException {
        Path file = tempDir.resolve("scores.txt");
        Leaderboard lb = new Leaderboard(file);
        for (int i = 0; i < 12; i++) {
            lb.addScore(new ScoreEntry("P" + i, i));
        }
        List<ScoreEntry> entries = lb.getEntries();
        assertEquals(10, entries.size());
        assertEquals(11, entries.get(0).score());
        assertEquals(2, entries.get(9).score());
    }

    @Test
    void persistsAndReloads() throws IOException {
        Path file = tempDir.resolve("scores.txt");
        Leaderboard first = new Leaderboard(file);
        first.addScore(new ScoreEntry("Alice", 5));
        first.addScore(new ScoreEntry("Bob", 7));

        Leaderboard reloaded = new Leaderboard(file);
        List<ScoreEntry> entries = reloaded.getEntries();
        assertEquals(2, entries.size());
        assertEquals("Bob", entries.get(0).player());
        assertEquals(7, entries.get(0).score());
        assertEquals("Alice", entries.get(1).player());
    }
}
