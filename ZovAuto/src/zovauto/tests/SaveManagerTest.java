package zovauto.tests;

import org.junit.jupiter.api.*;
import zovauto.auto.CarAssembler;
import zovauto.company.BotCompany;
import zovauto.company.Company;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.race.RaceResult;
import zovauto.race.Track;
import zovauto.save.*;
import zovauto.survival.ArmedCar;
import zovauto.weapon.MeleeWeapon;
import zovauto.weapon.Weapon;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Механика сохранений")
class SaveManagerTest {

    private SaveManager saveManager;
    private static final String TEST_PLAYER = "TestPlayer_SaveTest";

    @BeforeEach
    void setUp() {
        saveManager = new SaveManager();
    }

    @AfterEach
    void tearDown() throws IOException {
        // Удаляем тестовые сохранения после каждого теста
        Path dir = Path.of("saves", sanitize(TEST_PLAYER));
        if (Files.exists(dir)) {
            Files.walk(dir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); }
                        catch (IOException ignored) {}
                    });
        }
    }

    // ======================= ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =======================

    private GameState buildMinimalState(SaveType type, String displayName) {
        Company player = TestFactory.richCompany();
        return new GameState.Builder()
                .playerName(TEST_PLAYER)
                .saveType(type)
                .slotDisplayName(displayName)
                .player(player)
                .bots(new ArrayList<>())
                .raceHistory(new ArrayList<>())
                .racesCompleted(0)
                .armedCars(new ArrayList<>())
                .weaponInventory(new ArrayList<>())
                .survivalRace(null)
                .build();
    }

    private GameState buildFullState(int racesCompleted, double budget) {
        Company player = new Company(TEST_PLAYER + " Racing", budget);

        // Добавляем компонент в инвентарь
        player.addBudget(999_999_999);
        player.buyComponent(TestFactory.atmosphericBudgetEngine());

        // Нанимаем пилота и инженера
        Pilot pilot = TestFactory.cheapPilot();
        player.addBudget(pilot.getSalary());
        player.hirePilot(pilot);

        Engineer engineer = TestFactory.cheapEngineer();
        player.addBudget(engineer.getSalary());
        player.hireEngineer(engineer);

        // История гонок
        List<List<RaceResult>> history = new ArrayList<>();
        List<RaceResult> race1 = new ArrayList<>();
        RaceResult r = new RaceResult("Team A", "Pilot A");
        r.addLapTime(60.5);
        r.setPosition(1);
        race1.add(r);
        history.add(race1);

        // Оружие
        List<Weapon> weapons = new ArrayList<>();
        weapons.add(new MeleeWeapon());

        return new GameState.Builder()
                .playerName(TEST_PLAYER)
                .saveType(SaveType.MANUAL)
                .slotDisplayName("FullSave")
                .player(player)
                .bots(new ArrayList<>())
                .raceHistory(history)
                .racesCompleted(racesCompleted)
                .armedCars(new ArrayList<>())
                .weaponInventory(weapons)
                .survivalRace(null)
                .build();
    }

    private String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9_\\-а-яА-Я]", "_");
    }

    // ======================= СОХРАНЕНИЕ =======================

    @Nested
    @DisplayName("Сохранение")
    class Saving {

        @Test
        @DisplayName("saveManual создаёт файл сохранения")
        void saveManualCreatesFile() {
            GameState state = buildMinimalState(SaveType.MANUAL, "TestSlot");

            saveManager.saveManual(state, "TestSlot");

            assertTrue(saveManager.playerHasSaves(TEST_PLAYER),
                    "После ручного сохранения должны появиться слоты");
        }

        @Test
        @DisplayName("saveAuto создаёт файл автосохранения")
        void saveAutoCreatesFile() {
            GameState state = buildMinimalState(SaveType.AUTO_RACE, "авто");

            saveManager.saveAuto(state, "after_race");

            assertTrue(saveManager.playerHasSaves(TEST_PLAYER),
                    "После автосохранения должны появиться слоты");
        }

        @Test
        @DisplayName("saveAuto перезаписывает файл при повторном вызове с тем же триггером")
        void saveAutoOverwritesSameTrigger() {
            GameState state1 = buildMinimalState(SaveType.AUTO_RACE, "авто");
            GameState state2 = buildMinimalState(SaveType.AUTO_RACE, "авто");

            saveManager.saveAuto(state1, "after_race");
            saveManager.saveAuto(state2, "after_race");

            // Должен быть только один файл автосохранения с этим триггером
            List<SaveSlot> slots = saveManager.listSlots(TEST_PLAYER);
            long autoCount = slots.stream()
                    .filter(s -> s.getType() == SaveType.AUTO_RACE)
                    .count();
            assertEquals(1, autoCount,
                    "Повторное автосохранение должно перезаписывать файл");
        }

        @Test
        @DisplayName("Несколько ручных сохранений создают отдельные слоты")
        void multipleManualSavesCreateSeparateSlots() throws InterruptedException {
            // Делаем паузу между сохранениями чтобы toEpochSecond дал разные имена файлов
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "Slot1"), "Slot1");
            Thread.sleep(1100);
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "Slot2"), "Slot2");
            Thread.sleep(1100);
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "Slot3"), "Slot3");

            List<SaveSlot> slots = saveManager.listSlots(TEST_PLAYER);
            assertTrue(slots.size() >= 3,
                    "Три ручных сохранения должны дать минимум 3 слота, реально: " + slots.size());
        }


    }

    // ======================= ЗАГРУЗКА =======================

    @Nested
    @DisplayName("Загрузка")
    class Loading {

        @Test
        @DisplayName("Загруженное состояние совпадает с сохранённым")
        void loadedStateMatchesSaved() {
            GameState original = buildFullState(5, 1_234_567);
            saveManager.saveManual(original, "FullSave");

            List<SaveSlot> slots = saveManager.listSlots(TEST_PLAYER);
            assertFalse(slots.isEmpty(), "Должен быть хотя бы один слот");

            GameState loaded = saveManager.load(slots.getFirst());
            assertNotNull(loaded, "Загрузка не должна вернуть null");

            assertEquals(TEST_PLAYER, loaded.getPlayerName(),
                    "Имя игрока должно совпадать");
            assertEquals(5, loaded.getRacesCompleted(),
                    "Количество гонок должно совпадать");
            assertEquals(SaveType.MANUAL, loaded.getSaveType(),
                    "Тип сохранения должен совпадать");
        }

        @Test
        @DisplayName("Загруженное состояние содержит историю гонок")
        void loadedStateHasRaceHistory() {
            GameState original = buildFullState(3, 500_000);
            saveManager.saveManual(original, "WithHistory");

            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();
            GameState loaded = saveManager.load(slot);

            assertNotNull(loaded);
            assertEquals(1, loaded.getRaceHistory().size(),
                    "История гонок должна сохраняться");
            assertEquals(1, loaded.getRaceHistory().getFirst().size(),
                    "В гонке должен быть 1 результат");
        }

        @Test
        @DisplayName("Загруженное состояние содержит оружие")
        void loadedStateHasWeapons() {
            GameState original = buildFullState(0, 500_000);
            saveManager.saveManual(original, "WithWeapon");

            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();
            GameState loaded = saveManager.load(slot);

            assertNotNull(loaded);
            assertFalse(loaded.getWeaponInventory().isEmpty(),
                    "Инвентарь оружия должен сохраняться");
        }

        @Test
        @DisplayName("load несуществующего файла возвращает null (через невалидный слот)")
        void loadInvalidSlotReturnsNull() {
            SaveSlot fakeSlot = new SaveSlot(
                    TEST_PLAYER, "nonexistent_file.sav", "Fake",
                    SaveType.MANUAL,
                    java.time.LocalDateTime.now(), 0, 0);

            GameState result = saveManager.load(fakeSlot);
            assertNull(result, "Загрузка несуществующего файла должна вернуть null");
        }

        @Test
        @DisplayName("Слоты сортируются по дате — новые первые")
        void slotsAreSortedByDateDescending() throws InterruptedException {
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "First"), "First");
            Thread.sleep(1100); // ждём следующую секунду — имя файла и дата будут другими
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "Second"), "Second");

            List<SaveSlot> slots = saveManager.listSlots(TEST_PLAYER);
            assertEquals(2, slots.size(), "Должно быть ровно 2 слота");

            assertTrue(
                    !slots.get(0).getSavedAt().isBefore(slots.get(1).getSavedAt()),
                    "Новое сохранение должно быть первым в списке. " +
                            "First: " + slots.get(0).getSavedAt() +
                            " Second: " + slots.get(1).getSavedAt());
        }
    }

    // ======================= СПИСОК СЛОТОВ =======================

    @Nested
    @DisplayName("Список слотов")
    class SlotListing {

        @Test
        @DisplayName("playerHasSaves = false для нового игрока")
        void newPlayerHasNoSaves() {
            assertFalse(saveManager.playerHasSaves("NonExistentPlayer_XYZ_12345"),
                    "У нового игрока не должно быть сохранений");
        }

        @Test
        @DisplayName("listSlots пустой список для игрока без сохранений")
        void listSlotsEmptyForNewPlayer() {
            List<SaveSlot> slots = saveManager.listSlots("NonExistentPlayer_XYZ_12345");
            assertTrue(slots.isEmpty());
        }

        @Test
        @DisplayName("SaveSlot содержит корректные метаданные")
        void saveSlotHasCorrectMetadata() {
            GameState state = buildFullState(7, 999_999);
            saveManager.saveManual(state, "MetaTest");

            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();

            assertEquals(TEST_PLAYER, slot.getPlayerName());
            assertEquals(SaveType.MANUAL, slot.getType());
            assertEquals(7, slot.getRacesCompleted());
            assertNotNull(slot.getSavedAt());
            assertNotNull(slot.getFileName());
        }

        @Test
        @DisplayName("toSlot создаёт корректный SaveSlot из GameState")
        void toSlotCreatesCorrectSlot() {
            GameState state = buildFullState(3, 500_000);
            SaveSlot slot = state.toSlot("test_file.sav");

            assertEquals(TEST_PLAYER, slot.getPlayerName());
            assertEquals("test_file.sav", slot.getFileName());
            assertEquals("FullSave", slot.getDisplayName());
            assertEquals(SaveType.MANUAL, slot.getType());
            assertEquals(3, slot.getRacesCompleted());
        }
    }

    // ======================= УДАЛЕНИЕ =======================

    @Nested
    @DisplayName("Удаление сохранений")
    class Deletion {

        @Test
        @DisplayName("deleteSave удаляет файл и слот исчезает из списка")
        void deleteSaveRemovesSlot() {
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "ToDelete"), "ToDelete");

            List<SaveSlot> before = saveManager.listSlots(TEST_PLAYER);
            assertFalse(before.isEmpty());

            boolean deleted = saveManager.deleteSave(before.getFirst());
            assertTrue(deleted, "Удаление должно вернуть true");

            List<SaveSlot> after = saveManager.listSlots(TEST_PLAYER);
            assertTrue(after.isEmpty(), "После удаления слот не должен отображаться");
        }

        @Test
        @DisplayName("После удаления playerHasSaves = false")
        void afterDeletionNoSaves() {
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "Last"), "Last");

            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();
            saveManager.deleteSave(slot);

            assertFalse(saveManager.playerHasSaves(TEST_PLAYER));
        }
    }

    // ======================= SAVE TYPE =======================

    @Nested
    @DisplayName("Типы сохранений")
    class SaveTypes {

        @Test
        @DisplayName("Ручное сохранение имеет тип MANUAL")
        void manualSaveHasCorrectType() {
            saveManager.saveManual(buildMinimalState(SaveType.MANUAL, "M"), "M");
            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();
            assertEquals(SaveType.MANUAL, slot.getType());
        }

        @Test
        @DisplayName("Автосохранение после гонки имеет тип AUTO_RACE")
        void autoRaceSaveHasCorrectType() {
            saveManager.saveAuto(buildMinimalState(SaveType.AUTO_RACE, "авто"), "after_race");
            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();
            assertEquals(SaveType.AUTO_RACE, slot.getType());
        }

        @Test
        @DisplayName("Автосохранение после сборки имеет тип AUTO_ASSEMBLY")
        void autoAssemblySaveHasCorrectType() {
            saveManager.saveAuto(
                    buildMinimalState(SaveType.AUTO_ASSEMBLY, "авто"), "after_assembly");
            SaveSlot slot = saveManager.listSlots(TEST_PLAYER).getFirst();
            assertEquals(SaveType.AUTO_ASSEMBLY, slot.getType());
        }

        @Test
        @DisplayName("Все 4 типа сохранений имеют корректный вывод toString")
        void allSaveTypesToStringCorrect() {
            SaveSlot manual   = makeSlot(SaveType.MANUAL);
            SaveSlot autoRace = makeSlot(SaveType.AUTO_RACE);
            SaveSlot autoAsm  = makeSlot(SaveType.AUTO_ASSEMBLY);
            SaveSlot survival = makeSlot(SaveType.SURVIVAL);

            assertTrue(manual.toString().contains("[Ручное]"));
            assertTrue(autoRace.toString().contains("[Авто/гонка]"));
            assertTrue(autoAsm.toString().contains("[Авто/болид]"));
            assertTrue(survival.toString().contains("[Выживание]"));
        }

        private SaveSlot makeSlot(SaveType type) {
            return new SaveSlot(TEST_PLAYER, "file.sav", "Name",
                    type, java.time.LocalDateTime.now(), 0, 0);
        }
    }
}