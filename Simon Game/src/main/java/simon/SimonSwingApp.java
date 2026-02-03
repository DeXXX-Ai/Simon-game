package simon;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.nio.file.Path;
import java.nio.file.Paths;

import simon.Color;

/**
 * Minimal Swing front-end for the Simon game.
 */
public final class SimonSwingApp {

    private static final int FLASH_MS = 320;
    private static final int GAP_MS = 140;
    private static final int PAD_SIZE = 150;

    private static final java.awt.Color BG = new java.awt.Color(18, 19, 32);
    private static final java.awt.Color CARD = new java.awt.Color(30, 34, 48);
    private static final java.awt.Color TEXT = new java.awt.Color(234, 239, 255);
    private static final java.awt.Color MUTED = new java.awt.Color(178, 186, 206);
    private static final java.awt.Color ACCENT = new java.awt.Color(94, 201, 122);

    private static final int FREQ_GREEN = 415;
    private static final int FREQ_RED = 310;
    private static final int FREQ_YELLOW = 252;
    private static final int FREQ_BLUE = 466;

    private final Leaderboard leaderboard = new Leaderboard(defaultStoragePath());
    private final SimonGame game = new SimonGame();
    private final JFrame frame = new JFrame("Simon");
    private final JButton startButton = new JButton("Start");
    private final JButton leaderboardButton = new JButton("Leaderboard");
    private final JLabel statusLabel = new JLabel("Press Start", SwingConstants.CENTER);
    private final JLabel levelLabel = new JLabel("Level 0", SwingConstants.LEFT);
    private final JLabel bestLabel = new JLabel("Best 0", SwingConstants.RIGHT);
    private final List<JButton> pads = new ArrayList<>();

    private boolean acceptingInput;
    private int stepIndex;
    private int bestScore;

    public SimonSwingApp() {
        this.bestScore = leaderboard.getEntries().stream().mapToInt(ScoreEntry::score).max().orElse(0);
        buildUi();
        updateLevelLabels(0);
    }

    private void buildUi() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JLabel title = new JLabel("SIMON", SwingConstants.LEFT);
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        JPanel scoreboard = new JPanel(new GridLayout(1, 2, 8, 0));
        scoreboard.setOpaque(false);
        levelLabel.setForeground(MUTED);
        levelLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bestLabel.setForeground(MUTED);
        bestLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        scoreboard.add(levelLabel);
        scoreboard.add(bestLabel);
        header.add(scoreboard, BorderLayout.CENTER);

        stylePrimaryButton(startButton);
        startButton.addActionListener(e -> start());

        styleGhostButton(leaderboardButton);
        leaderboardButton.addActionListener(e -> showLeaderboard());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(leaderboardButton);
        controls.add(startButton);
        header.add(controls, BorderLayout.EAST);

        JPanel centerCard = new JPanel(new BorderLayout());
        centerCard.setBackground(CARD);
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(52, 58, 76), 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JPanel center = new JPanel(new GridLayout(2, 2, 10, 10));
        center.setOpaque(false);
        pads.add(makePad(new java.awt.Color(74, 201, 148), Color.GREEN));
        pads.add(makePad(new java.awt.Color(234, 87, 104), Color.RED));
        pads.add(makePad(new java.awt.Color(255, 210, 95), Color.YELLOW));
        pads.add(makePad(new java.awt.Color(86, 163, 255), Color.BLUE));
        pads.forEach(center::add);
        centerCard.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        statusLabel.setForeground(TEXT);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 8, 2, 8));
        footer.add(statusLabel, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(centerCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setMinimumSize(new Dimension(520, 580));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JButton makePad(java.awt.Color base, Color color) {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(PAD_SIZE, PAD_SIZE));
        button.setBackground(base);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(base.darker(), 2, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.addActionListener(e -> handlePad(color));
        return button;
    }

    private void start() {
        acceptingInput = false;
        stepIndex = 0;
        game.reset();
        game.extendSequence();
        startButton.setText("Restart");
        updateLevelLabels(1);
        updateStatus("Watch the pattern");
        playSequence();
    }

    private void playSequence() {
        startButton.setEnabled(false);
        List<Color> sequence = game.getSequence();
        Timer timer = new Timer(FLASH_MS + GAP_MS, null);
        timer.addActionListener(e -> {
            int i = stepIndex;
            if (i >= sequence.size()) {
                timer.stop();
                stepIndex = 0;
                acceptingInput = true;
                startButton.setEnabled(true);
                updateStatus("Your turn");
                return;
            }
            flash(sequence.get(i));
            stepIndex++;
        });
        stepIndex = 0;
        timer.setInitialDelay(0);
        timer.start();
    }

    private void flash(Color color) {
        JButton pad = padFor(color);
        if (pad == null) {
            return;
        }
        java.awt.Color original = pad.getBackground();
        pad.setBackground(original.brighter());
        playColorSound(color);
        Timer t = new Timer(FLASH_MS, evt -> {
            pad.setBackground(original);
            ((Timer) evt.getSource()).stop();
        });
        t.setRepeats(false);
        t.start();
    }

    private void handlePad(Color color) {
        if (!acceptingInput) {
            return;
        }
        playColorSound(color);
        List<Color> sequence = game.getSequence();
        if (stepIndex >= sequence.size() || color != sequence.get(stepIndex)) {
            int score = Math.max(0, sequence.size() - 1);
            bestScore = Math.max(bestScore, score);
            updateLevelLabels(sequence.size());
            updateStatus("Missed. Score " + score + " | Best " + bestScore + " (Start to retry)");
            playErrorSound();
            acceptingInput = false;
            startButton.setEnabled(true);
            recordScore(score);
            return;
        }
        stepIndex++;
        if (stepIndex == sequence.size()) {
            bestScore = Math.max(bestScore, sequence.size());
            updateLevelLabels(sequence.size());
            acceptingInput = false;
            game.extendSequence();
            updateStatus("Nice! Level " + (sequence.size()));
            startButton.setEnabled(false);
            Timer t = new Timer(450, evt -> {
                ((Timer) evt.getSource()).stop();
                stepIndex = 0;
                playSequence();
            });
            t.setRepeats(false);
            t.start();
        }
    }

    private JButton padFor(Color color) {
        if (color == Color.GREEN) {
            return pads.get(0);
        }
        if (color == Color.RED) {
            return pads.get(1);
        }
        if (color == Color.YELLOW) {
            return pads.get(2);
        }
        return pads.get(3);
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void updateLevelLabels(int level) {
        levelLabel.setText("Level " + level);
        bestLabel.setText("Best " + bestScore);
    }

    private void recordScore(int score) {
        if (score <= 0) {
            return;
        }
        String suggested = System.getProperty("user.name", "Player");
        String input = JOptionPane.showInputDialog(frame,
                "Enter your name for score " + score,
                suggested);
        if (input == null) {
            return;
        }
        String name = input.trim();
        if (name.isEmpty()) {
            return;
        }
        leaderboard.addScore(new ScoreEntry(name, score));
        bestScore = Math.max(bestScore, score);
        updateLevelLabels(Math.max(stepIndex, 1));
    }

    private void playColorSound(Color color) {
        int freq = switch (color) {
            case GREEN ->
                FREQ_GREEN;
            case RED ->
                FREQ_RED;
            case YELLOW ->
                FREQ_YELLOW;
            case BLUE ->
                FREQ_BLUE;
        };
        playTone(freq, FLASH_MS, 0.35f);
    }

    private void playErrorSound() {
        playTone(180, 260, 0.45f);
    }

    private void stylePrimaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(ACCENT);
        button.setForeground(java.awt.Color.BLACK);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT.darker(), 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setOpaque(true);
    }

    private void styleGhostButton(JButton button) {
        button.setFocusPainted(false);
        button.setForeground(TEXT);
        button.setBackground(new java.awt.Color(52, 58, 76));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(74, 82, 104), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setOpaque(true);
    }

    private void playTone(int freqHz, int durationMs, float volume) {
        Runnable task = () -> {
            try {
                byte[] data = buildSineWave(freqHz, durationMs, volume);
                AudioFormat format = new AudioFormat(44100, 16, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format, data.length);
                    line.start();
                    line.write(data, 0, data.length);
                    line.drain();
                }
            } catch (Exception ignored) {
                // ignore audio failures to keep gameplay responsive
            }
        };
        Thread t = new Thread(task, "simon-tone");
        t.setDaemon(true);
        t.start();
    }

    private void showLeaderboard() {
        List<ScoreEntry> entries = leaderboard.getEntries();
        if (entries.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No scores yet. Play a round to add one!",
                    "Leaderboard", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry e = entries.get(i);
            sb.append(String.format("%2d. %-12s %d%n", i + 1, truncate(e.player(), 12), e.score()));
        }
        JOptionPane.showMessageDialog(frame, new JScrollPane(new JTextArea(sb.toString()) {
            {
                setEditable(false);
                setFont(new Font("Monospaced", Font.PLAIN, 13));
                setBackground(java.awt.Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            }
        }), "Leaderboard", JOptionPane.PLAIN_MESSAGE);
    }

    private static String truncate(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 3) + "...";
    }

    private static byte[] buildSineWave(int freqHz, int durationMs, float volume) {
        int sampleRate = 44100;
        int totalSamples = (int) ((durationMs / 1000.0) * sampleRate);
        byte[] data = new byte[totalSamples * 2]; // 16-bit mono
        double twoPiF = 2 * Math.PI * freqHz;
        for (int i = 0; i < totalSamples; i++) {
            double time = i / (double) sampleRate;
            short sample = (short) (Math.sin(twoPiF * time) * 32767 * volume);
            data[2 * i] = (byte) (sample & 0xff);
            data[2 * i + 1] = (byte) ((sample >> 8) & 0xff);
        }
        return data;
    }

    private static Path defaultStoragePath() {
        return Paths.get(System.getProperty("user.home"), ".simon-scores.jsonl");
    }
}
