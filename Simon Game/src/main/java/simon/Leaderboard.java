package simon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Handles persistent storage of the top 10 scores in JSON-lines format.
 */
public class Leaderboard {

    private static final int LIMIT = 10;
    private static final Pattern LINE = Pattern.compile("\\{\\\"player\\\":\\\"(.*?)\\\",\\\"score\\\":(\\d+)\\}");

    private final Path storagePath;
    private final List<ScoreEntry> entries;

    public Leaderboard(Path storagePath) {
        this.storagePath = storagePath;
        this.entries = new ArrayList<>();
        load();
    }

    public List<ScoreEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void addScore(ScoreEntry entry) {
        entries.add(entry);
        Collections.sort(entries);
        if (entries.size() > LIMIT) {
            entries.subList(LIMIT, entries.size()).clear();
        }
        persist();
    }

    private void load() {
        if (!Files.exists(storagePath)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(storagePath, StandardCharsets.UTF_8);
            entries.clear();
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                parseJsonLine(line).ifPresent(entries::add);
            }
            Collections.sort(entries);
            if (entries.size() > LIMIT) {
                entries.subList(LIMIT, entries.size()).clear();
            }
        } catch (IOException e) {
            // Keep in-memory list empty if load fails
        }
    }

    private void persist() {
        List<String> lines = entries.stream()
                .map(this::toJsonLine)
                .collect(Collectors.toList());
        try {
            Files.write(storagePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Warning: Unable to save leaderboard: " + e.getMessage());
        }
    }

    private Optional<ScoreEntry> parseJsonLine(String line) {
        Matcher m = LINE.matcher(line.trim());
        if (!m.matches()) {
            return Optional.empty();
        }
        String player = m.group(1);
        try {
            int score = Integer.parseInt(m.group(2));
            return Optional.of(new ScoreEntry(player, score));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    private String toJsonLine(ScoreEntry entry) {
        return "{\"player\":\"" + entry.player().replace("\"", "'") + "\",\"score\":" + entry.score() + "}";
    }
}
