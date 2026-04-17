import zovauto.game.GameMenu;
import zovauto.game.GameSession;
import zovauto.game.TrackEditorMenu;
import zovauto.game.ui.GameUI;
import zovauto.save.GameState;
import zovauto.save.SaveManager;
import zovauto.save.SaveSlot;
import zovauto.track.TrackEditor;
import zovauto.track.TrackStorage;

import java.util.List;
import java.util.Scanner;

void main() {
    Scanner scanner           = new Scanner(System.in);
    GameUI ui                 = new GameUI(scanner);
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
    ensureTrackList(ui, trackEditor, scanner);

    // 4. Новая игра
    GameSession session = new GameSession.Builder()
            .playerName(playerName)
            .build();

    new GameMenu(session, scanner, saveManager, trackEditor).start();
}

private static void ensureTrackList(GameUI ui, TrackEditor trackEditor, Scanner scanner) {
    if (trackEditor.getAllTracks().size() < trackEditor.getMinTracks()) {
        // Треков не хватает — редактор обязателен, выйти нельзя
        ui.println("\n  ╔══════════════════════════════════════════╗");
        ui.println("  ║  Список треков пуст или недостаточен.   ║");
        ui.println("  ║  Добавьте минимум " + trackEditor.getMinTracks()
                + " трека чтобы начать игру. ║");
        ui.println("  ╚══════════════════════════════════════════╝");
        new TrackEditorMenu(ui, trackEditor).run();
    } else if (ui.confirm("Открыть редактор треков?")) {
        new TrackEditorMenu(ui, trackEditor).run();
    }
}