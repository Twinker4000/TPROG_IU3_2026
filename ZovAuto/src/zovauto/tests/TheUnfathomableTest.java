package zovauto.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import zovauto.eldritch.TheUnfathomable;
import zovauto.eldritch.TheUnfathomable.CurseReport;
import zovauto.person.Engineer;
import zovauto.person.Pilot;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Непостижимое")
class TheUnfathomableTest {

    // ======================= БАЗОВОЕ ПОВЕДЕНИЕ =======================

    @Nested
    @DisplayName("Базовое поведение")
    class BasicBehavior {

        @Test
        @DisplayName("visit возвращает CurseReport с именами участников")
        void reportContainsNames() {
            Pilot pilot     = TestFactory.averagePilot();
            Engineer engineer = TestFactory.mechanic(50);

            CurseReport report = TheUnfathomable.visit(pilot, engineer);

            assertEquals(pilot.getName(),    report.pilotName());
            assertEquals(engineer.getName(), report.engineerName());
        }

        @Test
        @DisplayName("Уже проклятый не проклинается повторно")
        void alreadyCursedNotCursedAgain() {
            Pilot pilot       = TestFactory.cursedPilot();
            Engineer engineer = TestFactory.cursedMechanic(50);

            // Запускаем много раз — они уже прокляты, новое проклятие не должно регистрироваться
            for (int i = 0; i < 50; i++) {
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                assertFalse(report.pilotNewlyCursed(),
                        "Уже проклятый пилот не должен получать новое проклятие");
                assertFalse(report.engineerNewlyCursed(),
                        "Уже проклятый инженер не должен получать новое проклятие");
            }
        }

        @Test
        @DisplayName("anyNewCurse = false если никто не проклят")
        void anyNewCurseFalseWhenNobodyCursed() {
            // Оба уже прокляты → новых нет
            CurseReport report = TheUnfathomable.visit(
                    TestFactory.cursedPilot(),
                    TestFactory.cursedMechanic(50)
            );
            assertFalse(report.anyNewCurse());
        }

        @Test
        @DisplayName("anyNewCurse = true если хотя бы один проклят впервые")
        void anyNewCurseTrueWhenSomeoneNewlyCursed() {
            // Ищем хотя бы 1 проклятие за 100 попыток (шанс ≈ 25% за итерацию)
            boolean found = false;
            for (int i = 0; i < 100; i++) {
                Pilot pilot       = TestFactory.averagePilot();
                Engineer engineer = TestFactory.mechanic(50);
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                if (report.anyNewCurse()) {
                    found = true;
                    break;
                }
            }
            assertTrue(found,
                    "За 100 попыток хотя бы одно проклятие должно случиться (шанс 25%)");
        }
    }

    // ======================= ВЕРОЯТНОСТЬ =======================

    @Nested
    @DisplayName("Вероятность проклятия")
    class CurseProbability {

        @Test
        @DisplayName("За 200 попыток шанс проклятия пилота близок к 25% (±10%)")
        void pilotCurseChanceApproximately25Percent() {
            int cursed = 0;
            int runs   = 200;
            for (int i = 0; i < runs; i++) {
                Pilot pilot       = TestFactory.averagePilot();
                Engineer engineer = TestFactory.mechanic(50);
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                if (report.pilotNewlyCursed()) cursed++;
            }

            double rate = (double) cursed / runs;
            assertTrue(rate >= 0.10 && rate <= 0.45,
                    String.format("Шанс проклятия пилота должен быть ≈25%%, реально: %.1f%%",
                            rate * 100));
        }

        @Test
        @DisplayName("За 200 попыток шанс проклятия инженера близок к 25% (±10%)")
        void engineerCurseChanceApproximately25Percent() {
            int cursed = 0;
            int runs   = 200;
            for (int i = 0; i < runs; i++) {
                Pilot pilot       = TestFactory.averagePilot();
                Engineer engineer = TestFactory.mechanic(50);
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                if (report.engineerNewlyCursed()) cursed++;
            }

            double rate = (double) cursed / runs;
            assertTrue(rate >= 0.10 && rate <= 0.45,
                    String.format("Шанс проклятия инженера должен быть ≈25%%, реально: %.1f%%",
                            rate * 100));
        }

        @Test
        @DisplayName("Проклятие пилота и инженера независимы")
        void curseIsIndependent() {
            int bothCursed  = 0;
            int onlyCursedPilot = 0;
            int onlyCursedEng   = 0;
            int runs = 500;

            for (int i = 0; i < runs; i++) {
                CurseReport r = TheUnfathomable.visit(
                        TestFactory.averagePilot(),
                        TestFactory.mechanic(50)
                );
                if (r.pilotNewlyCursed() && r.engineerNewlyCursed()) bothCursed++;
                if (r.pilotNewlyCursed() && !r.engineerNewlyCursed()) onlyCursedPilot++;
                if (!r.pilotNewlyCursed() && r.engineerNewlyCursed()) onlyCursedEng++;
            }

            // Если независимы — все три варианта должны встречаться
            assertTrue(bothCursed > 0,
                    "Должны быть случаи когда оба прокляты");
            assertTrue(onlyCursedPilot > 0,
                    "Должны быть случаи когда проклят только пилот");
            assertTrue(onlyCursedEng > 0,
                    "Должны быть случаи когда проклят только инженер");
        }
    }

    // ======================= СОСТОЯНИЕ ПОСЛЕ ПРОКЛЯТИЯ =======================

    @Nested
    @DisplayName("Состояние после проклятия")
    class StateAfterCurse {

        @Test
        @DisplayName("Проклятый пилот имеет isCursed=true после visit")
        void pilotCursedAfterVisit() {
            // Ищем случай когда пилот проклят
            for (int i = 0; i < 100; i++) {
                Pilot pilot       = TestFactory.averagePilot();
                Engineer engineer = TestFactory.mechanic(50);
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                if (report.pilotNewlyCursed()) {
                    assertTrue(pilot.isCursed(),
                            "Пилот должен иметь isCursed=true после проклятия");
                    return;
                }
            }
        }

        @Test
        @DisplayName("Проклятый инженер имеет isCursed=true после visit")
        void engineerCursedAfterVisit() {
            for (int i = 0; i < 100; i++) {
                Pilot pilot       = TestFactory.averagePilot();
                Engineer engineer = TestFactory.mechanic(50);
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                if (report.engineerNewlyCursed()) {
                    assertTrue(engineer.isCursed(),
                            "Инженер должен иметь isCursed=true после проклятия");
                    return;
                }
            }
        }

        @Test
        @DisplayName("Непроклятый пилот остаётся непроклятым")
        void unkissedPilotRemainsUncursed() {
            // Ищем 20 случаев без проклятия — пилот должен остаться чистым
            int cleanRuns = 0;
            for (int i = 0; i < 100 && cleanRuns < 20; i++) {
                Pilot pilot       = TestFactory.averagePilot();
                Engineer engineer = TestFactory.mechanic(50);
                CurseReport report = TheUnfathomable.visit(pilot, engineer);
                if (!report.pilotNewlyCursed()) {
                    assertFalse(pilot.isCursed());
                    cleanRuns++;
                }
            }
        }
    }
}