package zovauto.tests;

import org.junit.jupiter.api.*;
import zovauto.auto.CarAssembler;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.survival.*;
import zovauto.weapon.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Режим выживания")
class SurvivalTest {

    private CarAssembler car;
    private Pilot pilot;
    private Engineer engineer;
    private SurvivalService survivalService;

    @BeforeEach
    void setUp() {
        car           = TestFactory.assembledCar();
        pilot         = TestFactory.averagePilot();
        engineer      = TestFactory.cheapEngineer();
        survivalService = new SurvivalService();
    }

    // ======================= ARMED CAR =======================

    @Nested
    @DisplayName("Вооружённый болид (ArmedCar)")
    class ArmedCarTests {

        @Test
        @DisplayName("Создание ArmedCar с полным болидом")
        void createArmedCarSuccess() {
            ArmedCar armedCar = new ArmedCar(car);
            assertNotNull(armedCar);
            assertFalse(armedCar.hasAnyWeapon(), "Новый ArmedCar не должен иметь оружия");
        }

        @Test
        @DisplayName("Создание ArmedCar с null бросает исключение")
        void createArmedCarNullThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> new ArmedCar(null));
        }

        @Test
        @DisplayName("Создание ArmedCar с неполным болидом бросает исключение")
        void createArmedCarIncompleteCar() {
            CarAssembler incomplete = new CarAssembler();
            assertThrows(IllegalArgumentException.class,
                    () -> new ArmedCar(incomplete));
        }

        @Test
        @DisplayName("Можно установить до 2 единиц ближнего оружия")
        void canAddTwoMeleeWeapons() {
            ArmedCar armedCar = new ArmedCar(car);

            ArmedCar.WeaponAddResult r1 = armedCar.addWeapon(new MeleeWeapon());
            ArmedCar.WeaponAddResult r2 = armedCar.addWeapon(new MeleeWeapon());

            assertEquals(ArmedCar.WeaponAddResult.OK, r1);
            assertEquals(ArmedCar.WeaponAddResult.OK, r2);
            assertEquals(2, armedCar.getMeleeWeapons().size());
        }

        @Test
        @DisplayName("Третье ближнее оружие отклоняется — слот заполнен")
        void thirdMeleeWeaponRejected() {
            ArmedCar armedCar = new ArmedCar(car);
            armedCar.addWeapon(new MeleeWeapon());
            armedCar.addWeapon(new MeleeWeapon());

            ArmedCar.WeaponAddResult r3 = armedCar.addWeapon(new MeleeWeapon());
            assertEquals(ArmedCar.WeaponAddResult.SLOT_FULL, r3);
            assertEquals(2, armedCar.getMeleeWeapons().size());
        }

        @Test
        @DisplayName("Можно установить 1 единицу дальнего оружия")
        void canAddOneRangedWeapon() {
            ArmedCar armedCar = new ArmedCar(car);
            ArmedCar.WeaponAddResult r = armedCar.addWeapon(new RangedWeapon());

            assertEquals(ArmedCar.WeaponAddResult.OK, r);
            assertNotNull(armedCar.getRangedWeapon());
        }

        @Test
        @DisplayName("Второе дальнее оружие отклоняется — слот заполнен")
        void secondRangedWeaponRejected() {
            ArmedCar armedCar = new ArmedCar(car);
            armedCar.addWeapon(new RangedWeapon());

            ArmedCar.WeaponAddResult r2 = armedCar.addWeapon(new RangedWeapon());
            assertEquals(ArmedCar.WeaponAddResult.SLOT_FULL, r2);
        }

        @Test
        @DisplayName("getAttackCount возвращает суммарное количество оружия")
        void attackCountCorrect() {
            ArmedCar armedCar = new ArmedCar(car);
            assertEquals(0, armedCar.getAttackCount());

            armedCar.addWeapon(new MeleeWeapon());
            assertEquals(1, armedCar.getAttackCount());

            armedCar.addWeapon(new RangedWeapon());
            assertEquals(2, armedCar.getAttackCount());
        }

        @Test
        @DisplayName("getAllWeapons возвращает все установленные единицы оружия")
        void getAllWeaponsReturnsAll() {
            ArmedCar armedCar = new ArmedCar(car);
            MeleeWeapon melee = new MeleeWeapon();
            RangedWeapon ranged = new RangedWeapon();

            armedCar.addWeapon(melee);
            armedCar.addWeapon(ranged);

            List<Weapon> all = armedCar.getAllWeapons();
            assertEquals(2, all.size());
            assertTrue(all.contains(melee));
            assertTrue(all.contains(ranged));
        }

        @Test
        @DisplayName("removeWeapon удаляет ближнее оружие")
        void removeMeleeWeapon() {
            ArmedCar armedCar = new ArmedCar(car);
            MeleeWeapon melee = new MeleeWeapon();
            armedCar.addWeapon(melee);

            boolean removed = armedCar.removeWeapon(melee);
            assertTrue(removed);
            assertTrue(armedCar.getMeleeWeapons().isEmpty());
        }

        @Test
        @DisplayName("removeWeapon удаляет дальнее оружие")
        void removeRangedWeapon() {
            ArmedCar armedCar = new ArmedCar(car);
            RangedWeapon ranged = new RangedWeapon();
            armedCar.addWeapon(ranged);

            boolean removed = armedCar.removeWeapon(ranged);
            assertTrue(removed);
            assertNull(armedCar.getRangedWeapon());
        }

        @Test
        @DisplayName("addWeapon с null возвращает NULL_WEAPON")
        void addNullWeaponReturnsNullResult() {
            ArmedCar armedCar = new ArmedCar(car);
            assertEquals(ArmedCar.WeaponAddResult.NULL_WEAPON, armedCar.addWeapon(null));
        }

        @Test
        @DisplayName("Вес болида увеличивается после установки оружия")
        void weightIncreasesWithWeapon() {
            ArmedCar armedCar = new ArmedCar(car);
            double weightBefore = armedCar.getTotalWeight();

            armedCar.addWeapon(new MeleeWeapon());
            assertTrue(armedCar.getTotalWeight() > weightBefore,
                    "Вес болида должен увеличиться после установки оружия");
        }

        @Test
        @DisplayName("WeaponAddResult.isOk() корректен")
        void weaponAddResultIsOk() {
            assertTrue(ArmedCar.WeaponAddResult.OK.isOk());
            assertFalse(ArmedCar.WeaponAddResult.SLOT_FULL.isOk());
            assertFalse(ArmedCar.WeaponAddResult.TOO_HEAVY.isOk());
            assertFalse(ArmedCar.WeaponAddResult.NULL_WEAPON.isOk());
            assertFalse(ArmedCar.WeaponAddResult.UNKNOWN_TYPE.isOk());
        }
    }

    // ======================= SURVIVAL ENTRY =======================

    @Nested
    @DisplayName("Участник гонки выживания (SurvivalEntry)")
    class SurvivalEntryTests {

        @Test
        @DisplayName("Новый участник жив")
        void newEntryIsAlive() {
            ArmedCar armedCar = new ArmedCar(car);
            SurvivalEntry entry = new SurvivalEntry("Team", armedCar, pilot, engineer);

            assertTrue(entry.isAlive());
            assertFalse(entry.isEliminated());
        }

        @Test
        @DisplayName("eliminate() выводит участника из гонки")
        void eliminateEntry() {
            ArmedCar armedCar = new ArmedCar(car);
            SurvivalEntry entry = new SurvivalEntry("Team", armedCar, pilot, engineer);

            entry.eliminate();
            assertFalse(entry.isAlive());
            assertTrue(entry.isEliminated());
        }

        @Test
        @DisplayName("toString содержит ВЫБЫЛ для выбывшего участника")
        void toStringShowsEliminated() {
            ArmedCar armedCar = new ArmedCar(car);
            SurvivalEntry entry = new SurvivalEntry("MyTeam", armedCar, pilot, engineer);
            entry.eliminate();

            assertTrue(entry.toString().contains("ВЫБЫЛ"));
        }
    }

    // ======================= SURVIVAL RACE =======================

    @Nested
    @DisplayName("Гонка выживания (SurvivalRace)")
    class SurvivalRaceTests {

        private SurvivalRace buildRace(int botCount) {
            List<SurvivalEntry> entries = new ArrayList<>();

            ArmedCar playerCar = new ArmedCar(TestFactory.assembledCar());
            entries.add(new SurvivalEntry("Player", playerCar,
                    TestFactory.averagePilot(), TestFactory.cheapEngineer()));

            for (int i = 0; i < botCount; i++) {
                ArmedCar botCar = new ArmedCar(TestFactory.assembledCar());
                entries.add(new SurvivalEntry("Bot" + i, botCar,
                        TestFactory.averagePilot(), TestFactory.cheapEngineer()));
            }

            return new SurvivalRace(entries, "Player");
        }

        @Test
        @DisplayName("Начальный ход = 0")
        void initialTurnIsZero() {
            SurvivalRace race = buildRace(2);
            assertEquals(0, race.getTurnNumber());
        }

        @Test
        @DisplayName("incrementTurn увеличивает номер хода")
        void incrementTurnWorks() {
            SurvivalRace race = buildRace(2);
            race.incrementTurn();
            race.incrementTurn();
            assertEquals(2, race.getTurnNumber());
        }

        @Test
        @DisplayName("Начальный прогресс всех участников = 0")
        void initialProgressIsZero() {
            SurvivalRace race = buildRace(2);
            assertEquals(0, race.getProgress("Player"));
            assertEquals(0, race.getProgress("Bot0"));
        }

        @Test
        @DisplayName("advanceProgress корректно накапливает прогресс")
        void advanceProgressAccumulates() {
            SurvivalRace race = buildRace(2);
            race.advanceProgress("Player", 300);
            race.advanceProgress("Player", 200);
            assertEquals(500, race.getProgress("Player"));
        }

        @Test
        @DisplayName("getStandings сортирует по прогрессу (лидер первый)")
        void standingsSortedByProgress() {
            SurvivalRace race = buildRace(2);
            race.advanceProgress("Bot0", 1000);
            race.advanceProgress("Player", 500);
            race.advanceProgress("Bot1", 200);

            List<SurvivalEntry> standings = race.getStandings();
            assertEquals("Bot0", standings.get(0).getTeamName());
            assertEquals("Player", standings.get(1).getTeamName());
            assertEquals("Bot1", standings.get(2).getTeamName());
        }

        @Test
        @DisplayName("isPlayerAlive = true в начале гонки")
        void playerAliveAtStart() {
            SurvivalRace race = buildRace(2);
            assertTrue(race.isPlayerAlive());
        }

        @Test
        @DisplayName("isPlayerAlive = false после выбывания игрока")
        void playerNotAliveAfterElimination() {
            SurvivalRace race = buildRace(2);
            race.getPlayerEntry().eliminate();
            assertFalse(race.isPlayerAlive());
        }

        @Test
        @DisplayName("playerFinished = true когда прогресс >= длина трассы")
        void playerFinishedWhenProgressFull() {
            SurvivalRace race = buildRace(1);
            assertFalse(race.playerFinished());

            race.advanceProgress("Player", race.getTrackLength());
            assertTrue(race.playerFinished());
        }

        @Test
        @DisplayName("allBotsEliminated = true когда все боты выбыли")
        void allBotsEliminatedWhenAllGone() {
            SurvivalRace race = buildRace(2);
            assertFalse(race.allBotsEliminated());

            race.getStandings().stream()
                    .filter(e -> !e.getTeamName().equals("Player"))
                    .forEach(SurvivalEntry::eliminate);

            assertTrue(race.allBotsEliminated());
        }

        @Test
        @DisplayName("isFinished = true когда достигнут лимит ходов")
        void finishedWhenMaxTurnsReached() {
            SurvivalRace race = buildRace(1);
            for (int i = 0; i < race.getMaxTurns(); i++) {
                race.incrementTurn();
            }
            assertTrue(race.isFinished());
        }

        @Test
        @DisplayName("isFinished = true когда игрок выбыл")
        void finishedWhenPlayerEliminated() {
            SurvivalRace race = buildRace(2);
            race.getPlayerEntry().eliminate();
            assertTrue(race.isFinished());
        }

        @Test
        @DisplayName("isFinished = true когда все боты выбыли")
        void finishedWhenAllBotsEliminated() {
            SurvivalRace race = buildRace(1);
            race.getAlive().stream()
                    .filter(e -> !e.getTeamName().equals("Player"))
                    .forEach(SurvivalEntry::eliminate);
            assertTrue(race.isFinished());
        }

        @Test
        @DisplayName("playerWon = true когда игрок финишировал")
        void playerWonWhenFinished() {
            SurvivalRace race = buildRace(1);
            race.advanceProgress("Player", race.getTrackLength());
            assertTrue(race.playerWon());
        }

        @Test
        @DisplayName("playerWon = true когда все боты выбыли")
        void playerWonWhenBotsEliminated() {
            SurvivalRace race = buildRace(1);
            race.getAlive().stream()
                    .filter(e -> !e.getTeamName().equals("Player"))
                    .forEach(SurvivalEntry::eliminate);
            assertTrue(race.playerWon());
        }

        @Test
        @DisplayName("playerWon = false когда игрок выбыл")
        void playerNotWonWhenEliminated() {
            SurvivalRace race = buildRace(1);
            race.getPlayerEntry().eliminate();
            assertFalse(race.playerWon());
        }

        @Test
        @DisplayName("getPlayerPosition возвращает корректную позицию")
        void playerPositionCorrect() {
            SurvivalRace race = buildRace(2);

            // Игрок в хвосте
            race.advanceProgress("Bot0", 1000);
            race.advanceProgress("Bot1", 500);
            race.advanceProgress("Player", 100);

            assertEquals(3, race.getPlayerPosition());
        }

        @Test
        @DisplayName("getAlive не включает выбывших участников")
        void getAliveExcludesEliminated() {
            SurvivalRace race = buildRace(2);
            int totalBefore = race.getAlive().size();

            race.getStandings().getFirst().eliminate();

            assertEquals(totalBefore - 1, race.getAlive().size());
        }
    }

    // ======================= SURVIVAL SERVICE =======================

    @Nested
    @DisplayName("Сервис выживания (SurvivalService)")
    class SurvivalServiceTests {

        private SurvivalRace buildRace() {
            List<SurvivalEntry> entries = new ArrayList<>();
            ArmedCar playerCar = new ArmedCar(TestFactory.assembledCar());
            entries.add(new SurvivalEntry("Player", playerCar,
                    TestFactory.averagePilot(), TestFactory.cheapEngineer()));

            for (int i = 0; i < 3; i++) {
                ArmedCar botCar = new ArmedCar(TestFactory.assembledCar());
                entries.add(new SurvivalEntry("Bot" + i, botCar,
                        TestFactory.averagePilot(), TestFactory.cheapEngineer()));
            }
            return new SurvivalRace(entries, "Player");
        }

        // --- ОБГОН ---

        @Test
        @DisplayName("attemptOvertake возвращает ненулевой прогресс")
        void overtakeReturnsProgress() {
            SurvivalRace race = buildRace();
            SurvivalEntry player = race.getPlayerEntry();

            SurvivalService.OvertakeResult result = survivalService.attemptOvertake(player);

            assertTrue(result.progress() >= 0,
                    "Прогресс за обгон не может быть отрицательным");
        }

        @Test
        @DisplayName("Успешный обгон даёт больше прогресса чем неудачный")
        void successfulOvertakeMoreProgress() {
            // За 100 попыток сравниваем суммарный прогресс успешных и неудачных
            SurvivalRace race = buildRace();
            SurvivalEntry player = race.getPlayerEntry();

            int successProgress = 0, failProgress = 0;
            int successCount = 0, failCount = 0;

            for (int i = 0; i < 100; i++) {
                SurvivalService.OvertakeResult r = survivalService.attemptOvertake(player);
                if (r.success()) {
                    successProgress += r.progress();
                    successCount++;
                } else {
                    failProgress += r.progress();
                    failCount++;
                }
            }

            if (successCount > 0 && failCount > 0) {
                double avgSuccess = (double) successProgress / successCount;
                double avgFail    = (double) failProgress / failCount;
                assertTrue(avgSuccess > avgFail,
                        "Успешный обгон должен давать больше прогресса в среднем");
            }
        }

        @Test
        @DisplayName("applyBaseProgress увеличивает прогресс команды")
        void baseProgressIncreases() {
            SurvivalRace race = buildRace();
            int before = race.getProgress("Player");

            survivalService.applyBaseProgress(race, "Player");

            assertTrue(race.getProgress("Player") > before,
                    "Базовый прогресс должен увеличивать продвижение");
        }

        // --- АТАКА ---

        @Test
        @DisplayName("Атака на null цель возвращает промах")
        void attackNullTargetReturnsMiss() {
            SurvivalRace race = buildRace();
            SurvivalEntry attacker = race.getPlayerEntry();
            ArmedCar armedCar = attacker.getArmedCar();
            armedCar.addWeapon(new MeleeWeapon());

            AttackResult result = survivalService.attack(
                    attacker, null, armedCar.getAllWeapons().getFirst(), race);

            assertFalse(result.hit(), "Атака на null не должна попадать");
            assertFalse(result.targetEliminated());
        }

        @Test
        @DisplayName("Атака на выбывшего возвращает промах")
        void attackEliminatedTargetReturnsMiss() {
            SurvivalRace race = buildRace();
            SurvivalEntry attacker = race.getPlayerEntry();
            SurvivalEntry target = race.getAlive().stream()
                    .filter(e -> !e.getTeamName().equals("Player"))
                    .findFirst().orElseThrow();

            target.eliminate();

            ArmedCar armedCar = attacker.getArmedCar();
            armedCar.addWeapon(new MeleeWeapon());

            AttackResult result = survivalService.attack(
                    attacker, target, armedCar.getAllWeapons().getFirst(), race);

            assertFalse(result.hit());
        }

        @Test
        @DisplayName("Попадание выводит цель из гонки")
        void hitEliminatesTarget() {
            // Используем оружие с accuracy=1.0 — гарантированное попадание
            SurvivalRace race = buildRace();
            SurvivalEntry attacker = race.getPlayerEntry();
            SurvivalEntry target = race.getAlive().stream()
                    .filter(e -> !e.getTeamName().equals("Player"))
                    .findFirst().orElseThrow();

            // Создаём оружие с гарантированным попаданием через анонимный класс
            Weapon guaranteedHit = new MeleeWeapon() {
                @Override public double getAccuracy() { return 1.0; }
            };

            AttackResult result = survivalService.attack(attacker, target, guaranteedHit, race);

            assertTrue(result.hit(), "Оружие с accuracy=1.0 должно попадать");
            assertTrue(result.targetEliminated(), "Попадание должно выводить цель");
            assertFalse(target.isAlive(), "Цель должна быть выведена из гонки");
        }

        @Test
        @DisplayName("За 50 атак с реальным оружием бывают и попадания и промахи")
        void attackHasBothHitsAndMisses() {
            int hits = 0, misses = 0;

            for (int i = 0; i < 50; i++) {
                SurvivalRace race = buildRace();
                SurvivalEntry attacker = race.getPlayerEntry();
                SurvivalEntry target = race.getAlive().stream()
                        .filter(e -> !e.getTeamName().equals("Player"))
                        .findFirst().orElseThrow();

                ArmedCar armedCar = attacker.getArmedCar();
                MeleeWeapon weapon = new MeleeWeapon();
                armedCar.addWeapon(weapon);

                AttackResult result = survivalService.attack(attacker, target, weapon, race);
                if (result.hit()) hits++; else misses++;
            }

            assertTrue(hits > 0,   "За 50 атак должно быть хотя бы 1 попадание");
            assertTrue(misses > 0, "За 50 атак должно быть хотя бы 1 промах");
        }

        // --- ХОДЫ БОТОВ ---

        @Test
        @DisplayName("processBotTurns возвращает события для каждого живого бота")
        void botTurnsReturnEvents() {
            SurvivalRace race = buildRace();

            List<SurvivalService.TurnEvent> events = survivalService.processBotTurns(race);

            // Должно быть 3 события (3 бота)
            assertEquals(3, events.size(),
                    "Каждый живой бот должен произвести событие");
        }

        @Test
        @DisplayName("processBotTurns не обрабатывает выбывших ботов")
        void eliminatedBotsSkipped() {
            SurvivalRace race = buildRace();

            // Выводим одного бота
            race.getAlive().stream()
                    .filter(e -> !e.getTeamName().equals("Player"))
                    .findFirst().ifPresent(SurvivalEntry::eliminate);

            List<SurvivalService.TurnEvent> events = survivalService.processBotTurns(race);

            assertEquals(2, events.size(),
                    "Выбывший бот не должен производить событий");
        }

        @Test
        @DisplayName("processBotTurns увеличивает прогресс ботов")
        void botTurnsIncreaseProgress() {
            SurvivalRace race = buildRace();
            int botProgressBefore = race.getProgress("Bot0");

            survivalService.processBotTurns(race);

            assertTrue(race.getProgress("Bot0") > botProgressBefore,
                    "Боты должны продвигаться вперёд за ход");
        }
    }

    // ======================= BOT AI =======================

    @Nested
    @DisplayName("Искусственный интеллект ботов (BotAI)")
    class BotAITests {

        private SurvivalRace buildRaceWithWeapons() {
            List<SurvivalEntry> entries = new ArrayList<>();

            ArmedCar playerCar = new ArmedCar(TestFactory.assembledCar());
            entries.add(new SurvivalEntry("Player", playerCar,
                    TestFactory.averagePilot(), TestFactory.cheapEngineer()));

            ArmedCar botCar = new ArmedCar(TestFactory.assembledCar());
            botCar.addWeapon(new MeleeWeapon());
            botCar.addWeapon(new RangedWeapon());
            entries.add(new SurvivalEntry("Bot0", botCar,
                    TestFactory.averagePilot(), TestFactory.cheapEngineer()));

            return new SurvivalRace(entries, "Player");
        }

        @Test
        @DisplayName("Бот без оружия всегда выбирает обгон")
        void botWithoutWeaponAlwaysOvertakes() {
            SurvivalRace race = buildRaceWithWeapons();
            SurvivalEntry bot = race.getAlive().stream()
                    .filter(e -> e.getTeamName().equals("Bot0"))
                    .findFirst().orElseThrow();

            // Удаляем всё оружие
            bot.getArmedCar().getAllWeapons()
                    .forEach(w -> bot.getArmedCar().removeWeapon(w));

            TurnAction action = BotAI.chooseAction(bot, race);
            assertEquals(TurnAction.OVERTAKE, action,
                    "Бот без оружия должен всегда выбирать обгон");
        }

        @Test
        @DisplayName("BotAI.chooseTarget возвращает null если нет живых целей")
        void chooseTargetNoTargets() {
            SurvivalRace race = buildRaceWithWeapons();
            SurvivalEntry bot = race.getAlive().stream()
                    .filter(e -> e.getTeamName().equals("Bot0"))
                    .findFirst().orElseThrow();

            // Выводим игрока
            race.getPlayerEntry().eliminate();

            Weapon weapon = bot.getArmedCar().getRangedWeapon();
            SurvivalEntry target = BotAI.chooseTarget(bot, weapon, race);

            assertNull(target, "Нет живых целей — цель должна быть null");
        }

        @Test
        @DisplayName("BotAI с дальним оружием может выбрать игрока как приоритетную цель")
        void botPrioritizesPlayerWithRanged() {
            SurvivalRace race = buildRaceWithWeapons();
            SurvivalEntry bot = race.getAlive().stream()
                    .filter(e -> e.getTeamName().equals("Bot0"))
                    .findFirst().orElseThrow();

            Weapon ranged = bot.getArmedCar().getRangedWeapon();
            SurvivalEntry target = BotAI.chooseTarget(bot, ranged, race);

            assertNotNull(target, "Бот с дальним оружием должен найти цель");
            assertEquals("Player", target.getTeamName(),
                    "С дальним оружием бот должен приоритизировать игрока");
        }
    }

    // ======================= ATTACK RESULT =======================

    @Nested
    @DisplayName("Результат атаки (AttackResult)")
    class AttackResultTests {

        @Test
        @DisplayName("toString попадания содержит ПОПАДАНИЕ")
        void toStringHitContainsHit() {
            Weapon w = new MeleeWeapon();
            AttackResult hit = new AttackResult("A", "B", w, true, false);
            assertTrue(hit.toString().contains("ПОПАДАНИЕ"));
        }

        @Test
        @DisplayName("toString с уничтожением цели содержит ВЫБЫЛ")
        void toStringEliminatedContainsEliminated() {
            Weapon w = new MeleeWeapon();
            AttackResult hit = new AttackResult("A", "B", w, true, true);
            assertTrue(hit.toString().contains("ВЫБЫЛ"));
        }

        @Test
        @DisplayName("toString промаха содержит ПРОМАХ")
        void toStringMissContainsMiss() {
            Weapon w = new MeleeWeapon();
            AttackResult miss = new AttackResult("A", "B", w, false, false);
            assertTrue(miss.toString().contains("ПРОМАХ"));
        }
    }

    // ======================= WEAPON =======================

    @Nested
    @DisplayName("Оружие")
    class WeaponTests {

        @Test
        @DisplayName("MeleeWeapon имеет тип MELEE")
        void meleeWeaponType() {
            assertEquals(WeaponType.MELEE, new MeleeWeapon().getType());
        }

        @Test
        @DisplayName("RangedWeapon имеет тип RANGED")
        void rangedWeaponType() {
            assertEquals(WeaponType.RANGED, new RangedWeapon().getType());
        }

        @Test
        @DisplayName("Каждое оружие имеет уникальный ID")
        void weaponsHaveUniqueIds() {
            assertNotEquals(new MeleeWeapon().getId(), new MeleeWeapon().getId());
            assertNotEquals(new RangedWeapon().getId(), new RangedWeapon().getId());
        }

        @Test
        @DisplayName("Точность оружия в диапазоне 0.0–1.0")
        void accuracyInRange() {
            for (int i = 0; i < 20; i++) {
                Weapon melee  = new MeleeWeapon();
                Weapon ranged = new RangedWeapon();
                assertTrue(melee.getAccuracy()  >= 0 && melee.getAccuracy()  <= 1);
                assertTrue(ranged.getAccuracy() >= 0 && ranged.getAccuracy() <= 1);
            }
        }

        @Test
        @DisplayName("Вес оружия положительный")
        void weaponWeightPositive() {
            assertTrue(new MeleeWeapon().getWeight()  > 0);
            assertTrue(new RangedWeapon().getWeight() > 0);
        }

        @Test
        @DisplayName("Цена оружия положительная")
        void weaponPricePositive() {
            assertTrue(new MeleeWeapon().getPrice()  > 0);
            assertTrue(new RangedWeapon().getPrice() > 0);
        }

        @Test
        @DisplayName("RangedWeapon.getHitChance уменьшается с расстоянием")
        void rangedHitChanceDecreasesWithDistance() {
            RangedWeapon ranged = new RangedWeapon();
            double close  = ranged.getHitChance(1);
            double medium = ranged.getHitChance(3);
            double far    = ranged.getHitChance(5);

            assertTrue(close >= medium,
                    "Шанс попадания должен уменьшаться с расстоянием");
            assertTrue(medium >= far);
        }

        @Test
        @DisplayName("RangedWeapon.getHitChance не опускается ниже 5%")
        void rangedHitChanceMinimum() {
            RangedWeapon ranged = new RangedWeapon();
            // На очень большом расстоянии
            double hitChance = ranged.getHitChance(100);
            assertTrue(hitChance >= 0.05,
                    "Минимальный шанс попадания должен быть не менее 5%");
        }

        @Test
        @DisplayName("toDetailedString не null и не пустой")
        void toDetailedStringNotEmpty() {
            assertNotNull(new MeleeWeapon().toDetailedString());
            assertNotNull(new RangedWeapon().toDetailedString());
            assertFalse(new MeleeWeapon().toDetailedString().isBlank());
            assertFalse(new RangedWeapon().toDetailedString().isBlank());
        }
    }
}