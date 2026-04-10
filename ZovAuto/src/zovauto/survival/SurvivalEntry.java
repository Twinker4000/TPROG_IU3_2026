package zovauto.survival;

import zovauto.person.Engineer;
import zovauto.person.Pilot;

import java.io.Serial;
import java.io.Serializable;

public class SurvivalEntry implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private final String teamName;
    private final ArmedCar armedCar;
    private final Pilot pilot;
    private final Engineer engineer;
    private boolean eliminated;

    public SurvivalEntry(String teamName, ArmedCar armedCar,
                         Pilot pilot, Engineer engineer) {
        this.teamName  = teamName;
        this.armedCar  = armedCar;
        this.pilot     = pilot;
        this.engineer  = engineer;
        this.eliminated = false;
    }

    public void eliminate()           { this.eliminated = true; }

    public String getTeamName()       { return teamName; }
    public ArmedCar getArmedCar()     { return armedCar; }
    public Pilot getPilot()           { return pilot; }
    public Engineer getEngineer()     { return engineer; }
    public boolean isEliminated()     { return eliminated; }
    public boolean isAlive()          { return !eliminated; }

    @Override
    public String toString() {
        String status = eliminated ? " [ВЫБЫЛ]" : "";
        return String.format("%-22s | %s%s", teamName, armedCar.getCar(), status);
    }
}