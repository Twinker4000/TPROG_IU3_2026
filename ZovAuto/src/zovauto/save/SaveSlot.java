package zovauto.save;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SaveSlot implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final String playerName;
    private final String fileName;
    private final String displayName;
    private final SaveType type;
    private final LocalDateTime savedAt;
    private final int racesCompleted;
    private final double budget;

    public SaveSlot(String playerName, String fileName, String displayName,
                    SaveType type, LocalDateTime savedAt,
                    int racesCompleted, double budget) {
        this.playerName     = playerName;
        this.fileName       = fileName;
        this.displayName    = displayName;
        this.type           = type;
        this.savedAt        = savedAt;
        this.racesCompleted = racesCompleted;
        this.budget         = budget;
    }

    public String getPlayerName()  { return playerName; }
    public String getFileName()    { return fileName; }
    public String getDisplayName() { return displayName; }
    public SaveType getType()      { return type; }
    public LocalDateTime getSavedAt() { return savedAt; }
    public int getRacesCompleted() { return racesCompleted; }
    public double getBudget()      { return budget; }

    @Override
    public String toString() {
        String typeLabel = switch (type) {
            case MANUAL       -> "[Ручное]  ";
            case AUTO_RACE    -> "[Авто/гонка] ";
            case AUTO_ASSEMBLY -> "[Авто/болид] ";
            case SURVIVAL     -> "[Выживание]  ";
        };
        return String.format("%s %-20s | Гонок: %2d | Бюджет: %,.0f$ | %s",
                typeLabel, displayName, racesCompleted, budget,
                savedAt.format(FMT));
    }
}