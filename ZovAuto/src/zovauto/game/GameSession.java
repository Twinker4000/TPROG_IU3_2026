package zovauto.game;

import zovauto.race.Track;
import zovauto.survival.ArmedCar;
import zovauto.weapon.Weapon;

import java.util.ArrayList;
import java.util.List;

/**
 * Данные текущей игровой сессии.
 * Передаётся в GameMenu при старте или загрузке.
 */
public class GameSession {

    private final String playerName;
    private final Track selectedTrack;
    private final List<ArmedCar> armedCars;
    private final List<Weapon> weaponInventory;
    private final int racesCompleted;

    private GameSession(Builder b) {
        this.playerName      = b.playerName;
        this.selectedTrack   = b.selectedTrack;
        this.armedCars       = new ArrayList<>(b.armedCars);
        this.weaponInventory = new ArrayList<>(b.weaponInventory);
        this.racesCompleted  = b.racesCompleted;
    }

    public String getPlayerName()          { return playerName; }
    public Track getSelectedTrack()        { return selectedTrack; }
    public List<ArmedCar> getArmedCars()   { return armedCars; }
    public List<Weapon> getWeaponInventory(){ return weaponInventory; }
    public int getRacesCompleted()         { return racesCompleted; }

    public static class Builder {
        private String playerName       = "Player";
        private Track selectedTrack     = null;
        private List<ArmedCar> armedCars          = new ArrayList<>();
        private List<Weapon> weaponInventory       = new ArrayList<>();
        private int racesCompleted      = 0;

        public Builder playerName(String v)          { playerName = v;      return this; }
        public Builder selectedTrack(Track v)        { selectedTrack = v;   return this; }
        public Builder armedCars(List<ArmedCar> v)   { armedCars = v;       return this; }
        public Builder weaponInventory(List<Weapon> v){ weaponInventory = v; return this; }
        public Builder racesCompleted(int v)         { racesCompleted = v;  return this; }

        public GameSession build() { return new GameSession(this); }
    }
}