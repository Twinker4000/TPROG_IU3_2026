package zovauto.race;

import zovauto.auto.utils.WeatherType;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Track implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String name;
    private List<TrackSection> sections;
    private int laps;
    private WeatherType weather;

    public Track(String name, List<TrackSection> sections, int laps, WeatherType weather) {
        this.name = name;
        this.sections = new ArrayList<>(sections);
        this.laps = laps;
        this.weather = weather;
    }

    public String getName()    { return name; }
    public int getLaps()       { return laps; }
    public WeatherType getWeather() { return weather; }
    public void setWeather(WeatherType weather) { this.weather = weather; }

    public List<TrackSection> getSections() {
        return Collections.unmodifiableList(sections);
    }

    public double getTotalLength() {
        return sections.stream().mapToDouble(TrackSection::getLength).sum();
    }

    public double getAverageDifficulty() {
        return sections.stream().mapToDouble(TrackSection::getDifficulty).average().orElse(5.0);
    }

    public int getSectionCount() {
        return sections.size();
    }

    @Override
    public String toString() {
        return String.format("%s | %.0fм | %d кругов | %s | сложность: %.1f",
                name, getTotalLength(), laps, weather, getAverageDifficulty());
    }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder(toString()).append("\nСекции:\n");
        for (int i = 0; i < sections.size(); i++) {
            sb.append("  ").append(i + 1).append(") ").append(sections.get(i)).append("\n");
        }
        return sb.toString();
    }
}