package zovauto.track;

import zovauto.auto.utils.WeatherType;
import zovauto.race.RandomTrack;
import zovauto.race.Track;
import zovauto.race.TrackSection;

import java.util.List;

public class TrackEditor {

    private final TrackStorage storage;

    public TrackEditor(TrackStorage storage) {
        this.storage = storage;
    }

    public Track createTrack(String name, WeatherType weather,
                             int laps, List<TrackSection> sections) {
        Track track = new Track(name, sections, laps, weather);
        storage.addTrack(track);
        return track;
    }

    public Track generateRandomTrack() {
        Track track = RandomTrack.generate();
        storage.addTrack(track);
        return track;
    }

    public Track editTrack(Track original, String newName, WeatherType newWeather,
                           int newLaps, List<TrackSection> newSections) {
        Track updated = new Track(newName, newSections, newLaps, newWeather);
        storage.updateTrack(original, updated);
        return updated;
    }

    /**
     * Возвращает false если треков меньше или равно минимуму.
     */
    public boolean deleteTrack(Track track) {
        return storage.deleteTrack(track);
    }

    public List<Track> getAllTracks() {
        return storage.getTracks();
    }

    public boolean hasCustomTracks() {
        return !storage.isEmpty();
    }

    public int getMinTracks() {
        return storage.getMinTracks();
    }

    public ValidationResult validate(String name, int laps,
                                     List<TrackSection> sections) {
        if (name == null || name.isBlank()) {
            return new ValidationResult(false, "Название не может быть пустым");
        }
        if (laps < 1 || laps > 20) {
            return new ValidationResult(false, "Количество кругов: 1–20");
        }
        if (sections.isEmpty()) {
            return new ValidationResult(false, "Трек должен содержать хотя бы одну секцию");
        }
        if (sections.size() > 20) {
            return new ValidationResult(false, "Максимум 20 секций");
        }
        return new ValidationResult(true, "OK");
    }

    public record ValidationResult(boolean valid, String message) {}
}