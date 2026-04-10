import zovauto.game.GameMenu;
import zovauto.game.GameSession;
import zovauto.game.TrackEditorMenu;
import zovauto.game.ui.GameUI;
import zovauto.race.RandomTrack;
import zovauto.race.Track;
import zovauto.save.GameState;
import zovauto.save.SaveManager;
import zovauto.save.SaveSlot;
import zovauto.track.TrackEditor;
import zovauto.track.TrackStorage;

import java.util.List;
import java.util.Scanner;

void main() {
    Scanner scanner       = new Scanner(System.in);
    GameUI ui             = new GameUI(scanner);
    SaveManager saveManager   = new SaveManager();
    TrackStorage trackStorage = new TrackStorage();
    TrackEditor trackEditor   = new TrackEditor(trackStorage);

    // 1. Имя игрока
    String playerName = ui.readPlayerName();

    // 2. Загрузка сохранения
    if (saveManager.playerHasSaves(playerName)) {
        List<SaveSlot> slots = saveManager.listSlots(playerName);
        ui.printSaveSlots(slots);
        int choice = ui.readInt(
                "Загрузить сохранение? (номер / 0 — новая игра): ", 0, slots.size());
        if (choice > 0) {
            GameState state = saveManager.load(slots.get(choice - 1));
            if (state != null) {
                GameMenu game = GameMenu.fromState(state, scanner, saveManager, trackEditor);
                game.start();
                return;
            }
            ui.printError("Не удалось загрузить. Начинаем новую игру.");
        }
    }

    // 3. Редактор треков
    if (ui.confirm("Открыть редактор треков?")) {
        new TrackEditorMenu(ui, trackEditor).run();
    }

    // 4. Выбор трека сессии
    Track selectedTrack = selectStartTrack(ui, trackEditor);

    // 5. Новая игра
    GameSession session = new GameSession.Builder()
            .playerName(playerName)
            .selectedTrack(selectedTrack)
            .build();

    new GameMenu(session, scanner, saveManager, trackEditor).start();
}

private static Track selectStartTrack(GameUI ui, TrackEditor trackEditor) {
    if (trackEditor.hasCustomTracks()) {
        System.out.println("\n  Выберите тип трека:");
        System.out.println("  1) Случайный стандартный");
        System.out.println("  2) Пользовательский");
        if (ui.readInt("Выбор: ", 1, 2) == 2) {
            Track selected = ui.selectFromList(
                    "Выберите трек:", trackEditor.getAllTracks());
            if (selected != null) return selected;
        }
    }
    return RandomTrack.generate();
}