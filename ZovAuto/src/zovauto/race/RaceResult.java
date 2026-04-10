package zovauto.race;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RaceResult implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String teamName;
    private String pilotName;
    private double totalTime;     // секунды
    private boolean finished;     // false = сход (DNF)
    private boolean sacrificed;   // пилот поглощён Ктулху
    private List<Double> lapTimes;
    private List<String> events;
    private int position;

    public RaceResult(String teamName, String pilotName) {
        this.teamName = teamName;
        this.pilotName = pilotName;
        this.totalTime = 0;
        this.finished = true;
        this.sacrificed = false;
        this.lapTimes = new ArrayList<>();
        this.events = new ArrayList<>();
        this.position = 0;
    }

    public void addLapTime(double time)  { lapTimes.add(time); totalTime += time; }
    public void addEvent(String event)   { events.add(event); }
    public void setFinished(boolean f)   { this.finished = f; }
    public void setSacrificed(boolean s)   { this.sacrificed = s; }
    public void setPosition(int pos)     { this.position = pos; }

    public String getTeamName()       { return teamName; }
    public String getPilotName()      { return pilotName; }
    public double getTotalTime()      { return totalTime; }
    public boolean isFinished()       { return finished; }
    public boolean isSacrificed()     { return sacrificed; }
    public List<Double> getLapTimes() { return lapTimes; }
    public List<String> getEvents()   { return events; }
    public int getPosition()          { return position; }

    public String formatTime(double seconds) {
        int min = (int) (seconds / 60);
        double sec = seconds % 60;
        return String.format("%d:%06.3f", min, sec);
    }

    @Override
    public String toString() {
        String status = sacrificed ? "КТУЛХУ" : (finished ? formatTime(totalTime) : "DNF");
        String pos = position > 0 ? "P" + position : "—";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s | %-20s | %-18s | %s", pos, teamName, pilotName, status));
        if (!events.isEmpty()) {
            sb.append(" | События: ").append(String.join("; ", events));
        }
        return sb.toString();
    }
}