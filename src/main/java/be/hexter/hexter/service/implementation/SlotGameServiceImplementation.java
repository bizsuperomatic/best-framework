package be.hexter.hexter.service.implementation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import be.hexter.hexter.model.SlotGameSpinResult;
import be.hexter.hexter.model.SlotGameVersion;
import be.hexter.hexter.service.SlotGameService;

@Service
public class SlotGameServiceImplementation implements SlotGameService {

    private static final Map<String, SlotGameVersion> GAME_VERSIONS = new HashMap<>();

    static {
        GAME_VERSIONS.put("classic", SlotGameVersion.builder()
                .id("classic")
                .name("Classic Reel")
                .description("A balanced 3x3 slot with classic fruits and lucky seven symbols.")
                .icon("🎰")
                .rows(3)
                .columns(3)
                .symbols(Arrays.asList("🍒", "7", "🍋", "BAR", "💎", "⭐"))
                .payouts(Map.of("🍒", 3, "7", 5, "🍋", 4, "BAR", 7, "💎", 10, "⭐", 12))
                .build());

        GAME_VERSIONS.put("lucky", SlotGameVersion.builder()
                .id("lucky")
                .name("Lucky Gold")
                .description("Higher volatility and bigger wins with premium symbols.")
                .icon("💰")
                .rows(3)
                .columns(3)
                .symbols(Arrays.asList("💰", "7", "👑", "⭐", "💎", "BAR"))
                .payouts(Map.of("💰", 4, "7", 6, "👑", 9, "⭐", 11, "💎", 15, "BAR", 8))
                .build());

        GAME_VERSIONS.put("neon", SlotGameVersion.builder()
                .id("neon")
                .name("Neon Rush")
                .description("Fast glowing reels with a bright neon payout table.")
                .icon("✨")
                .rows(3)
                .columns(3)
                .symbols(Arrays.asList("✨", "💎", "7", "⚡", "🍒", "BAR"))
                .payouts(Map.of("✨", 5, "💎", 12, "7", 7, "⚡", 9, "🍒", 4, "BAR", 6))
                .build());
    }

    @Override
    public List<SlotGameVersion> getAvailableVersions() {
        return new ArrayList<>(GAME_VERSIONS.values().stream()
                .sorted(Comparator.comparing(SlotGameVersion::getName))
                .toList());
    }

    @Override
    public SlotGameSpinResult spin(String versionId, int bet) {
        if (bet <= 0) {
            throw new IllegalArgumentException("Bet must be greater than zero.");
        }
        final SlotGameVersion version = GAME_VERSIONS.get(versionId);
        if (version == null) {
            throw new IllegalArgumentException("Unsupported slot version.");
        }

        final List<String> board = new ArrayList<>();
        for (int index = 0; index < version.getRows() * version.getColumns(); index++) {
            final String symbol = version.getSymbols().get(ThreadLocalRandom.current()
                    .nextInt(version.getSymbols().size()));
            board.add(symbol);
        }

        final int payout = calculatePayout(board, version, bet);
        return SlotGameSpinResult.builder()
                .versionId(version.getId())
                .versionName(version.getName())
                .board(board)
                .win(payout > 0)
                .bet(bet)
                .payout(payout)
                .message(payout > 0 ? "You won!" : "No match this round.")
                .build();
    }

    private int calculatePayout(List<String> board, SlotGameVersion version, int bet) {
        final List<List<Integer>> winningLines = buildWinningLines(version.getRows(), version.getColumns());
        int bestPayout = 0;

        for (List<Integer> line : winningLines) {
            final List<String> symbolsInLine = line.stream().map(board::get).toList();
            final String firstValue = symbolsInLine.get(0);
            if (symbolsInLine.stream().allMatch(symbol -> symbol.equals(firstValue))) {
                final Integer multiplier = version.getPayouts().getOrDefault(firstValue, 0);
                final int payoutForLine = bet * multiplier;
                if (payoutForLine > bestPayout) {
                    bestPayout = payoutForLine;
                }
            }
        }

        return bestPayout;
    }

    private List<List<Integer>> buildWinningLines(int rows, int columns) {
        final List<List<Integer>> lines = new ArrayList<>();

        for (int row = 0; row < rows; row++) {
            final List<Integer> rowLine = new ArrayList<>();
            for (int column = 0; column < columns; column++) {
                rowLine.add((row * columns) + column);
            }
            lines.add(rowLine);
        }

        for (int column = 0; column < columns; column++) {
            final List<Integer> columnLine = new ArrayList<>();
            for (int row = 0; row < rows; row++) {
                columnLine.add((row * columns) + column);
            }
            lines.add(columnLine);
        }

        final List<Integer> mainDiagonal = new ArrayList<>();
        final List<Integer> antiDiagonal = new ArrayList<>();
        for (int index = 0; index < rows; index++) {
            mainDiagonal.add((index * columns) + index);
            antiDiagonal.add((index * columns) + (columns - 1 - index));
        }
        lines.add(mainDiagonal);
        lines.add(antiDiagonal);

        return lines;
    }
}
