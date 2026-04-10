package zovauto.game;

import zovauto.auto.utils.SectionType;
import zovauto.auto.utils.WeatherType;
import zovauto.game.ui.GameUI;
import zovauto.race.Track;
import zovauto.race.TrackSection;
import zovauto.track.TrackEditor;
import zovauto.track.TrackEditor.ValidationResult;

import java.util.ArrayList;
import java.util.List;

public class TrackEditorMenu {

    private final GameUI ui;
    private final TrackEditor editor;

    public TrackEditorMenu(GameUI ui, TrackEditor editor) {
        this.ui     = ui;
        this.editor = editor;
    }

    public void run() {
        while (true) {
            ui.printHeader("РЕДАКТОР ТРЕКОВ");
            ui.printTrackEditorMenu(editor.getAllTracks().size());
            switch (ui.readInt("Выбор: ", 0, 4)) {
                case 0 -> { return; }
                case 1 -> handleCreateTrack();
                case 2 -> handleEditTrack();
                case 3 -> handleDeleteTrack();
                case 4 -> handleViewTrack();
            }
        }
    }

    // ======================= СОЗДАНИЕ =======================

    private void handleCreateTrack() {
        ui.printHeader("СОЗДАТЬ ТРЕК");

        String name = ui.readNonBlankString("Название трека: ");

        WeatherType weather = ui.selectFromList(
                "Выберите погоду:", List.of(WeatherType.values()));
        if (weather == null) return;

        int laps = ui.readInt("Количество кругов (1–20): ", 1, 20);

        List<TrackSection> sections = buildSections();
        if (sections == null) return;

        ValidationResult validation = editor.validate(name, laps, sections);
        if (!validation.valid()) {
            ui.printError(validation.message());
            return;
        }

        Track track = editor.createTrack(name, weather, laps, sections);
        ui.printTrackCreated(track);
    }

    // ======================= РЕДАКТИРОВАНИЕ =======================

    private void handleEditTrack() {
        List<Track> tracks = editor.getAllTracks();
        if (tracks.isEmpty()) { ui.printEmpty(); return; }

        Track original = ui.selectFromList("Выберите трек для редактирования:", tracks);
        if (original == null) return;

        ui.printTrack(original);

        String name = ui.readNonBlankString(
                "Новое название (Enter — оставить '" + original.getName() + "'): ");
        if (name.isBlank()) name = original.getName();

        WeatherType weather = ui.selectFromList(
                "Новая погода:", List.of(WeatherType.values()));
        if (weather == null) weather = original.getWeather();

        int laps = ui.readInt("Новое кол-во кругов (1–20): ", 1, 20);

        ui.println("\n  Текущие секции:");
        ui.printNumbered(original.getSections());
        ui.println("  Создать секции заново? (1 — да / 0 — оставить)");

        List<TrackSection> sections;
        if (ui.readInt("", 0, 1) == 1) {
            sections = buildSections();
            if (sections == null) return;
        } else {
            sections = new ArrayList<>(original.getSections());
        }

        ValidationResult validation = editor.validate(name, laps, sections);
        if (!validation.valid()) { ui.printError(validation.message()); return; }

        Track updated = editor.editTrack(original, name, weather, laps, sections);
        ui.printTrackUpdated(updated);
    }

    // ======================= УДАЛЕНИЕ =======================

    private void handleDeleteTrack() {
        List<Track> tracks = editor.getAllTracks();
        if (tracks.isEmpty()) { ui.printEmpty(); return; }

        Track track = ui.selectFromList("Выберите трек для удаления:", tracks);
        if (track == null) return;

        ui.printTrack(track);
        if (ui.confirm("Удалить этот трек?")) {
            editor.deleteTrack(track);
            ui.printSuccess("Трек удалён.");
        } else {
            ui.printCancelled("Удаление");
        }
    }

    // ======================= ПРОСМОТР =======================

    private void handleViewTrack() {
        List<Track> tracks = editor.getAllTracks();
        if (tracks.isEmpty()) { ui.printEmpty(); return; }

        Track track = ui.selectFromList("Выберите трек:", tracks);
        if (track != null) ui.printTrack(track);
    }

    // ======================= ПОСТРОИТЕЛЬ СЕКЦИЙ =======================

    /**
     * Интерактивное создание секций.
     * Возвращает null если пользователь отменил.
     */
    private List<TrackSection> buildSections() {
        List<TrackSection> sections = new ArrayList<>();
        ui.println("\n  Добавляйте секции (минимум 1, максимум 20).");

        while (sections.size() < 20) {
            ui.printSectionProgress(sections.size());

            SectionType type = ui.selectFromList(
                    "Тип секции:", List.of(SectionType.values()));
            if (type == null) {
                if (sections.isEmpty()) {
                    ui.printError("Нужна хотя бы одна секция.");
                    continue;
                }
                break;
            }

            int length = ui.readInt("Длина секции в метрах (100–2000): ", 100, 2000);
            int diff   = ui.readInt("Сложность (1–10): ", 1, 10);

            sections.add(new TrackSection(type, length, diff));
            ui.printSuccess("Секция добавлена.");

            if (sections.size() >= 20) break;
            if (!ui.confirm("Добавить ещё одну секцию?")) break;
        }

        if (sections.isEmpty()) return null;
        return sections;
    }
}