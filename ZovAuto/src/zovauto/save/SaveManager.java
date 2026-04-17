package zovauto.save;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SaveManager {

    private static final Path SAVES_ROOT = Path.of("saves");
    private static final String EXTENSION = ".sav";

    // ======================= СОХРАНЕНИЕ =======================

    public void saveManual(GameState state, String slotDisplayName) {
        String fileName = sanitize(state.getPlayerName())
                + "_manual_"
                + state.getSavedAt().toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
                + EXTENSION;
        writeState(state, fileName);
    }

    public void saveAuto(GameState state, String trigger) {
        // Автосохранение перезаписывает — всегда один файл на триггер
        String fileName = sanitize(state.getPlayerName())
                + "_auto_" + trigger + EXTENSION;
        writeState(state, fileName);
    }

    // ======================= ЗАГРУЗКА =======================

    public GameState load(SaveSlot slot) {
        Path file = playerDir(slot.getPlayerName()).resolve(slot.getFileName());
        return readState(file);
    }

    // ======================= СПИСОК СЛОТОВ =======================

    /**
     * Возвращает только слоты данного игрока.
     */
    public List<SaveSlot> listSlots(String playerName) {
        Path dir = playerDir(playerName);
        if (!Files.exists(dir)) return new ArrayList<>();

        List<SaveSlot> slots = new ArrayList<>();
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(p -> p.toString().endsWith(EXTENSION))
                    .forEach(p -> {
                        GameState state = readState(p);
                        if (state != null) {
                            slots.add(state.toSlot(p.getFileName().toString()));
                        }
                    });
        } catch (IOException e) {
            System.err.println("Ошибка чтения сохранений: " + e.getMessage());
        }

        // Сортируем по дате (новые сначала)
        slots.sort((a, b) -> b.getSavedAt().compareTo(a.getSavedAt()));
        return slots;
    }

    public boolean playerHasSaves(String playerName) {
        return !listSlots(playerName).isEmpty();
    }

    // ======================= УДАЛЕНИЕ =======================

    public boolean deleteSave(SaveSlot slot) {
        Path file = playerDir(slot.getPlayerName()).resolve(slot.getFileName());
        try {
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }

    // ======================= УТИЛИТЫ =======================

    private void writeState(GameState state, String fileName) {
        Path dir = playerDir(state.getPlayerName());
        try {
            Files.createDirectories(dir);
            Path file = dir.resolve(fileName);
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(file.toFile()))) {
                oos.writeObject(state);
            }
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private GameState readState(Path file) {
        // Файл не существует — это нормально, не печатаем ошибку
        if (!Files.exists(file)) return null;

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(file.toFile()))) {
            return (GameState) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка загрузки " + file + ": " + e.getMessage());
            return null;
        }
    }

    private Path playerDir(String playerName) {
        return SAVES_ROOT.resolve(sanitize(playerName));
    }

    private String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9_\\-а-яА-Я]", "_");
    }
}