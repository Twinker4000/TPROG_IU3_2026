package zovauto.track;

import zovauto.auto.utils.SectionType;
import zovauto.auto.utils.WeatherType;
import zovauto.race.Track;
import zovauto.race.TrackSection;

import java.util.ArrayList;
import java.util.List;

public class TrackEditor {

    private final TrackStorage storage;

    public TrackEditor(TrackStorage storage) {
        this.storage = storage;
    }

    // ======================= СОЗДАНИЕ =======================

    /**
     * Создаёт трек из готовых параметров и сохраняет.
     */
    public Track createTrack(String name, WeatherType weather,
                             int laps, List<TrackSection> sections) {
        Track track = new Track(name, sections, laps, weather);
        storage.addTrack(track);
        return track;
    }

    // ======================= РЕДАКТИРОВАНИЕ =======================

    /**
     * Создаёт новую версию трека с изменёнными секциями и сохраняет.
     */
    public Track editTrack(Track original, String newName, WeatherType newWeather,
                           int newLaps, List<TrackSection> newSections) {
        Track updated = new Track(newName, newSections, newLaps, newWeather);
        storage.updateTrack(original, updated);
        return updated;
    }

    // ======================= УДАЛЕНИЕ =======================

    public void deleteTrack(Track track) {
        storage.deleteTrack(track);
    }

    // ======================= СПИСОК =======================

    public List<Track> getAllTracks() {
        return storage.getTracks();
    }

    public boolean hasCustomTracks() {
        return !storage.isEmpty();
    }

    // ======================= ВАЛИДАЦИЯ =======================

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