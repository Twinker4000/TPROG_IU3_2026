package zovauto.save;

import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.race.RaceResult;
import zovauto.race.Track;
import zovauto.survival.ArmedCar;
import zovauto.survival.SurvivalRace;
import zovauto.weapon.Weapon;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameState implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    // Мета
    private final String playerName;
    private final LocalDateTime savedAt;
    private final SaveType saveType;
    private final String slotDisplayName;

    // Основная игра
    private final Company player;
    private final List<BotCompany> bots;
    private final List<List<RaceResult>> raceHistory;
    private final int racesCompleted;

    // Болиды с оружием
    private final List<ArmedCar> armedCars;
    private final List<Weapon> weaponInventory;

    // Трек сессии
    private final Track selectedTrack;

    // Survival (null если нет активной)
    private final SurvivalRace survivalRace;

    private GameState(Builder b) {
        this.playerName       = b.playerName;
        this.savedAt          = LocalDateTime.now();
        this.saveType         = b.saveType;
        this.slotDisplayName  = b.slotDisplayName;
        this.player           = b.player;
        this.bots             = new ArrayList<>(b.bots);
        this.raceHistory      = new ArrayList<>(b.raceHistory);
        this.racesCompleted   = b.racesCompleted;
        this.armedCars        = new ArrayList<>(b.armedCars);
        this.weaponInventory  = new ArrayList<>(b.weaponInventory);
        this.selectedTrack    = b.selectedTrack;
        this.survivalRace     = b.survivalRace;
    }

    // ======================= ГЕТТЕРЫ =======================

    public String getPlayerName()              { return playerName; }
    public LocalDateTime getSavedAt()          { return savedAt; }
    public SaveType getSaveType()              { return saveType; }
    public String getSlotDisplayName()         { return slotDisplayName; }
    public Company getPlayer()                 { return player; }
    public List<BotCompany> getBots()          { return bots; }
    public List<List<RaceResult>> getRaceHistory() { return raceHistory; }
    public int getRacesCompleted()             { return racesCompleted; }
    public List<ArmedCar> getArmedCars()       { return armedCars; }
    public List<Weapon> getWeaponInventory()   { return weaponInventory; }
    public Track getSelectedTrack()            { return selectedTrack; }
    public SurvivalRace getSurvivalRace()      { return survivalRace; }

    public SaveSlot toSlot(String fileName) {
        return new SaveSlot(playerName, fileName, slotDisplayName,
                saveType, savedAt, racesCompleted, player.getBudget());
    }

    // ======================= BUILDER =======================

    public static class Builder {
        private String playerName;
        private SaveType saveType;
        private String slotDisplayName;
        private Company player;
        private List<BotCompany> bots             = new ArrayList<>();
        private List<List<RaceResult>> raceHistory = new ArrayList<>();
        private int racesCompleted;
        private List<ArmedCar> armedCars          = new ArrayList<>();
        private List<Weapon> weaponInventory       = new ArrayList<>();
        private Track selectedTrack;
        private SurvivalRace survivalRace;

        public Builder playerName(String v)              { playerName = v; return this; }
        public Builder saveType(SaveType v)              { saveType = v; return this; }
        public Builder slotDisplayName(String v)         { slotDisplayName = v; return this; }
        public Builder player(Company v)                 { player = v; return this; }
        public Builder bots(List<BotCompany> v)          { bots = v; return this; }
        public Builder raceHistory(List<List<RaceResult>> v) { raceHistory = v; return this; }
        public Builder racesCompleted(int v)             { racesCompleted = v; return this; }
        public Builder armedCars(List<ArmedCar> v)       { armedCars = v; return this; }
        public Builder weaponInventory(List<Weapon> v)   { weaponInventory = v; return this; }
        public Builder selectedTrack(Track v)            { selectedTrack = v; return this; }
        public Builder survivalRace(SurvivalRace v)      { survivalRace = v; return this; }

        public GameState build() { return new GameState(this); }
    }
}