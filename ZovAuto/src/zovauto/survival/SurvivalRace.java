package zovauto.survival;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SurvivalRace implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private static final int TRACK_LENGTH  = 10_000; // метров
    private static final int MAX_TURNS     = 100;

    private final List<SurvivalEntry> standings; // индекс 0 = лидер
    private final Map<String, Integer> progress; // команда → пройдено метров
    private int turnNumber;
    private boolean finished;
    private String playerTeamName;

    public SurvivalRace(List<SurvivalEntry> entries, String playerTeamName) {
        this.standings      = new ArrayList<>(entries);
        this.progress       = new LinkedHashMap<>();
        this.playerTeamName = playerTeamName;
        this.turnNumber     = 0;
        this.finished       = false;
        entries.forEach(e -> progress.put(e.getTeamName(), 0));
    }

    // ======================= ПРОДВИЖЕНИЕ =======================

    public void advanceProgress(String teamName, int meters) {
        progress.merge(teamName, meters, Integer::sum);
    }

    public int getProgress(String teamName) {
        return progress.getOrDefault(teamName, 0);
    }

    public int getTrackLength() { return TRACK_LENGTH; }

    // ======================= СОСТОЯНИЕ =======================

    public List<SurvivalEntry> getAlive() {
        return standings.stream().filter(SurvivalEntry::isAlive).toList();
    }

    public List<SurvivalEntry> getStandings() {
        // Сортируем по прогрессу (лидер — больше прогресс)
        return standings.stream()
                .filter(SurvivalEntry::isAlive)
                .sorted((a, b) -> Integer.compare(
                        progress.getOrDefault(b.getTeamName(), 0),
                        progress.getOrDefault(a.getTeamName(), 0)))
                .toList();
    }

    public SurvivalEntry getPlayerEntry() {
        return standings.stream()
                .filter(e -> e.getTeamName().equals(playerTeamName))
                .findFirst().orElse(null);
    }

    public int getPlayerPosition() {
        List<SurvivalEntry> sorted = getStandings();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).getTeamName().equals(playerTeamName)) return i + 1;
        }
        return -1;
    }

    public boolean isPlayerAlive() {
        SurvivalEntry entry = getPlayerEntry();
        return entry != null && entry.isAlive();
    }

    public boolean playerFinished() {
        return progress.getOrDefault(playerTeamName, 0) >= TRACK_LENGTH;
    }

    public boolean allBotsEliminated() {
        return standings.stream()
                .filter(e -> !e.getTeamName().equals(playerTeamName))
                .allMatch(SurvivalEntry::isEliminated);
    }

    public boolean isFinished() {
        return !isPlayerAlive()
                || playerFinished()
                || allBotsEliminated()
                || turnNumber >= MAX_TURNS;
    }

    public boolean playerWon() {
        return isPlayerAlive() && (playerFinished() || allBotsEliminated());
    }

    // ======================= ГЕТТЕРЫ =======================

    public int getTurnNumber()            { return turnNumber; }
    public void incrementTurn()           { this.turnNumber++; }
    public String getPlayerTeamName()     { return playerTeamName; }
    public int getMaxTurns()              { return MAX_TURNS; }
}