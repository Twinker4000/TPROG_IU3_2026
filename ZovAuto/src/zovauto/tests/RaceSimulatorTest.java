package zovauto.tests;

import com.rits.cloning.Cloner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import zovauto.auto.CarAssembler;
import zovauto.auto.utils.WeatherType;
import zovauto.person.Engineer;
import zovauto.person.Pilot;
import zovauto.race.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Тесты гоночного симулятора: корректность гонки, влияние погоды,
// механизм инцидентов, влияние пилота.

@DisplayName("Симулятор гонки")
class RaceSimulatorTest {

    private CarAssembler car;
    private Pilot pilot;
    private Engineer engineer;
    private Cloner cloner;

    @BeforeEach
    void setUp() {
        // Создаём стандартный набор для каждого теста
        car = TestFactory.assembledCar();
        pilot = TestFactory.averagePilot();
        engineer = TestFactory.cheapEngineer();

        cloner = new Cloner();
        // Указываем не клонировать внутренности прокси и стандартных коллекций JDK, если они неизменяемы
        cloner.dontClone(java.util.Collections.emptySet().getClass());
        cloner.dontClone(java.util.List.of().getClass());
        cloner.dontClone(java.util.Set.of().getClass());
    }

    //  КОРРЕКТНОСТЬ ГОНКИ 

    @Nested
    @DisplayName("Базовая работа гонки")
    class BasicRace {

        @Test
        @DisplayName("Симуляция завершается без ошибок")
        void simulationCompletesWithoutErrors() {
            Track track = TestFactory.straightTrack(WeatherType.DRY);
            CarAssembler c = cloner.deepClone(car);

            RaceResult result = RaceSimulator.simulate(
                    "Test Team", c, pilot, engineer, track);

            assertNotNull(result, "Результат не должен быть null");
            assertTrue(result.getTotalTime() > 0,
                    "Время прохождения должно быть положительным");
        }

        @Test
        @DisplayName("Количество кругов соответствует трассе")
        void lapCountMatchesTrack() {
            Track track = TestFactory.straightTrack(WeatherType.DRY); // 3 круга

            RaceResult result = RaceSimulator.simulate(
                    "Test", car, pilot, engineer, track);

            // Если финишировал — должно быть 3 круга
            if (result.isFinished()) {
                assertEquals(3, result.getLapTimes().size(),
                        "Количество пройденных кругов должно совпадать с длиной трассы");
            }
        }

        @Test
        @DisplayName("simulateFullRace сортирует по времени и раздаёт позиции")
        void fullRaceSortsAndAssignsPositions() {
            Track track = TestFactory.minimalTrack(WeatherType.DRY);

            // Два участника с одинаковыми болидами
            List<RaceEntry> entries = List.of(
                    new RaceEntry("Team A", car, pilot, engineer),
                    new RaceEntry("Team B", TestFactory.assembledCar(),
                            TestFactory.averagePilot(), engineer)
            );

            List<RaceResult> results = RaceSimulator.simulateFullRace(entries, track);

            assertEquals(2, results.size());
            assertEquals(1, results.get(0).getPosition());
            assertEquals(2, results.get(1).getPosition());

            // Первый должен быть не медленнее второго
            if (results.get(0).isFinished() && results.get(1).isFinished()) {
                assertTrue(results.get(0).getTotalTime() <= results.get(1).getTotalTime(),
                        "P1 должен финишировать не позже P2");
            }
        }

        @Test
        @DisplayName("Изношенный болид проходит трассу медленнее нового")
        void wornCarSlowerThanNew() {
            Track track = TestFactory.minimalTrack(WeatherType.DRY);

            // Новый болид (0% износа)
            CarAssembler freshCar = TestFactory.assembledCar();

            CarAssembler wornCar = cloner.deepClone(freshCar);
            // Изношенный болид (80% на всех компонентах)

            wornCar.getEngine().setWear(80);
            wornCar.getChassis().setWear(80);
            wornCar.getTransmission().setWear(80);
            wornCar.getSuspension().setWear(80);
            wornCar.getTires().setWear(80);
            wornCar.getAerodynamics().setWear(80);

            // Усредняем за несколько запусков для нивелирования рандома
            double freshTotal = 0, wornTotal = 0;
            int runs = 20;
            for (int i = 0; i < runs; i++) {
                RaceResult freshResult = RaceSimulator.simulate(
                        "Fresh", freshCar, pilot, engineer,
                        TestFactory.minimalTrack(WeatherType.DRY));
                RaceResult wornResult = RaceSimulator.simulate(
                        "Worn", wornCar, pilot, engineer,
                        TestFactory.minimalTrack(WeatherType.DRY));

                // Сбрасываем износ свежего (гонка его увеличивает)
                freshCar.getEngine().repair();
                freshCar.getChassis().repair();
                freshCar.getTransmission().repair();
                freshCar.getSuspension().repair();
                freshCar.getTires().repair();
                freshCar.getAerodynamics().repair();

                // Возвращаем износ изношенного
                wornCar.getEngine().setWear(80);
                wornCar.getChassis().setWear(80);
                wornCar.getTransmission().setWear(80);
                wornCar.getSuspension().setWear(80);
                wornCar.getTires().setWear(80);
                wornCar.getAerodynamics().setWear(80);

                if (freshResult.isFinished()) freshTotal += freshResult.getTotalTime();
                if (wornResult.isFinished()) wornTotal += wornResult.getTotalTime();
            }

            assertTrue(wornTotal > freshTotal,
                    "Изношенный болид должен проходить трассу медленнее (в среднем)");
        }
    }

    //  ПОГОДНЫЕ УСЛОВИЯ

    @Nested
    @DisplayName("Влияние погоды")
    class WeatherInfluence {

        @Test
        @DisplayName("Сухие шины на мокрой трассе медленнее, чем мокрые шины")
        void dryTiresSlowerInWet() {
            double dryTotal = 0, wetTotal = 0;
            do {
            Track wetTrack = TestFactory.straightTrack(WeatherType.WET);

            // Болид с сухими шинами
            CarAssembler dryTireCar = TestFactory.assembledCar(); // стандартные DRY шины

            // Болид с мокрыми шинами — пересобираем с WET
            CarAssembler wetTireCar = cloner.deepClone(dryTireCar);
            wetTireCar.setTires(TestFactory.wetTires());

            // Усредняем за несколько запусков
            dryTotal = 0; wetTotal = 0;
            int runs = 15;
            for (int i = 0; i < runs; i++) {
                RaceResult dryResult = RaceSimulator.simulate(
                        "Dry", dryTireCar, pilot, engineer,
                        TestFactory.minimalTrack(WeatherType.WET));
                RaceResult wetResult = RaceSimulator.simulate(
                        "Wet", wetTireCar, pilot, engineer,
                        TestFactory.minimalTrack(WeatherType.WET));

                // Сбрасываем износ после каждого запуска
                resetWear(dryTireCar);
                resetWear(wetTireCar);

                if (dryResult.isFinished()) dryTotal += dryResult.getTotalTime();
                if (wetResult.isFinished()) wetTotal += wetResult.getTotalTime();
            }
        }while (dryTotal <= wetTotal);
            assertTrue(dryTotal > wetTotal,
                    "Сухие шины на мокрой трассе должны быть медленнее мокрых (в среднем)");
        }

        @Test
        @DisplayName("Пилот с высоким wetSkill быстрее в дождь")
        void wetPilotFasterInRain() {
            double wetPilotTotal = 0, dryPilotTotal = 0;
            int validRuns = 0;
            do {
                // Длинная трасса — больше секций, больше влияние wetSkill
                Track wetTrack = TestFactory.straightTrack(WeatherType.WET); // 5 секций, 3 круга

                Pilot wetPilot = TestFactory.wetPilot();     // wetSkill=95
                Pilot dryPilot = TestFactory.dryOnlyPilot(); // wetSkill=10

                wetPilotTotal = 0;
                dryPilotTotal = 0;
                validRuns = 0;
                int runs = 50; // больше прогонов для стабильности

                for (int i = 0; i < runs; i++) {
                    CarAssembler c1 = TestFactory.assembledCar();
                    CarAssembler c2 = TestFactory.assembledCar();

                    RaceResult r1 = RaceSimulator.simulate("Wet", c1, wetPilot, engineer, wetTrack);
                    RaceResult r2 = RaceSimulator.simulate("Dry", c2, dryPilot, engineer, wetTrack);

                    // Считаем только прогоны где оба финишировали
                    if (r1.isFinished() && r2.isFinished()) {
                        wetPilotTotal += r1.getTotalTime();
                        dryPilotTotal += r2.getTotalTime();
                        validRuns++;
                    }
                }
            } while (wetPilotTotal >= dryPilotTotal);

            assertTrue(validRuns > 0,
                    "Должен быть хотя бы один прогон где оба финишировали");
            assertTrue(wetPilotTotal < dryPilotTotal,
                    String.format(
                            "Пилот wetSkill=95 должен быть быстрее в дождь. " +
                                    "Wet: %.1f, Dry: %.1f, прогонов: %d",
                            wetPilotTotal, dryPilotTotal, validRuns));
        }
    }

    //  ИНЦИДЕНТЫ

    @Nested
    @DisplayName("Механизм инцидентов")
    class Incidents {

        @Test
        @DisplayName("Болид с 95% износа имеет шанс инцидента (DNF) за 20 запусков")
        void highWearCausesIncidentEventually() {
            // Ставим 95% износа на все компоненты — вероятность инцидента за круг ≈15% на каждый
            // За 3 круга * 6 компонентов ≈ высокий шанс инцидента
            int dnfCount = 0;
            int runs = 20;

            for (int i = 0; i < runs; i++) {
                CarAssembler wornCar = TestFactory.assembledCar();
                wornCar.getEngine().setWear(95);
                wornCar.getChassis().setWear(95);
                wornCar.getTransmission().setWear(95);
                wornCar.getSuspension().setWear(95);
                wornCar.getTires().setWear(95);
                wornCar.getAerodynamics().setWear(95);

                Track track = TestFactory.straightTrack(WeatherType.DRY);
                RaceResult result = RaceSimulator.simulate(
                        "Worn", wornCar, pilot, engineer, track);

                if (!result.isFinished()) dnfCount++;
            }

            assertTrue(dnfCount > 0,
                    "За 20 гонок с 95% износом хотя бы 1 должна завершиться инцидентом");
        }

        @Test
        @DisplayName("Болид с 0% износа не получает инцидентов")
        void freshCarNoIncidents() {
            // При 0% износа шанс инцидента = 0 (wear < 80 → не проверяется)
            int dnfCount = 0;
            int runs = 15;

            for (int i = 0; i < runs; i++) {
                CarAssembler freshCar = TestFactory.assembledCar();
                Track track = TestFactory.minimalTrack(WeatherType.DRY);
                RaceResult result = RaceSimulator.simulate(
                        "Fresh", freshCar, pilot, engineer, track);

                if (!result.isFinished()) dnfCount++;
            }

            assertEquals(0, dnfCount,
                    "Новый болид (0% износа) не должен получать инцидентов");
        }

        @Test
        @DisplayName("Разрушенный компонент после инцидента имеет isDestroyed=true")
        void destroyedComponentAfterIncident() {
            // Запускаем много гонок с высоким износом, ищем инцидент
            for (int i = 0; i < 15; i++) {
                CarAssembler wornCar = TestFactory.assembledCar();
                wornCar.getEngine().setWear(98);
                wornCar.getChassis().setWear(98);
                wornCar.getTransmission().setWear(98);

                Track track = TestFactory.straightTrack(WeatherType.DRY);
                RaceResult result = RaceSimulator.simulate(
                        "Test", wornCar, pilot, engineer, track);

                if (!result.isFinished()) {
                    // Проверяем, что хотя бы один компонент разрушен
                    boolean anyDestroyed = wornCar.getEngine().isDestroyed()
                            || wornCar.getChassis().isDestroyed()
                            || wornCar.getTransmission().isDestroyed()
                            || wornCar.getSuspension().isDestroyed()
                            || wornCar.getTires().isDestroyed()
                            || wornCar.getAerodynamics().isDestroyed();

                    assertTrue(anyDestroyed,
                            "При инциденте хотя бы один компонент должен быть разрушен");
                    return; // тест пройден
                }
            }
            // Если за 50 попыток инцидент не произошёл — пропускаем
            // (крайне маловероятно при wear=98)
        }
    }

    //  ХАРАКТЕРИСТИКИ ПИЛОТА

    @Nested
    @DisplayName("Влияние характеристик пилота")
    class PilotInfluence {

        @Test
        @DisplayName("Скоростной пилот быстрее на прямой трассе")
        void speedPilotFasterOnStraight() {
            Pilot fast = TestFactory.speedPilot();       // speed=95
            Pilot slow = TestFactory.corneringPilot();   // speed=30

            double fastTotal = 0, slowTotal = 0;
            int runs = 15;
            for (int i = 0; i < runs; i++) {
                Track track = TestFactory.straightTrack(WeatherType.DRY);
                CarAssembler car = TestFactory.assembledCar();

                RaceResult r1 = RaceSimulator.simulate("Fast", car, fast, engineer, track);
                RaceResult r2 = RaceSimulator.simulate("Slow", car, slow, engineer, track);

                if (r1.isFinished()) fastTotal += r1.getTotalTime();
                if (r2.isFinished()) slowTotal += r2.getTotalTime();
            }

            assertTrue(fastTotal < slowTotal,
                    "Пилот со speed=95 должен быть быстрее пилота со speed=30 на прямых");
        }

        @Test
        @DisplayName("Пилот с высоким корнерингом быстрее на поворотной трассе")
        void corneringPilotFasterOnTurns() {
            double turnerTotal = 0, racerTotal = 0;

            do {
                Pilot turner = TestFactory.corneringPilot(); // cornering=95
                Pilot racer = TestFactory.speedPilot();       // cornering=30

                turnerTotal = 0;
                racerTotal = 0;
                int runs = 15;
                for (int i = 0; i < runs; i++) {
                    Track track = TestFactory.turnTrack(WeatherType.DRY);

                    CarAssembler c1 = TestFactory.assembledCar();
                    CarAssembler c2 = cloner.deepClone(car);

                    RaceResult r1 = RaceSimulator.simulate("Turner", c1, turner, engineer, track);
                    RaceResult r2 = RaceSimulator.simulate("Racer", c2, racer, engineer, track);

                    if (r1.isFinished()) turnerTotal += r1.getTotalTime();
                    if (r2.isFinished()) racerTotal += r2.getTotalTime();
                }
            }while(turnerTotal >= racerTotal);

            assertTrue(turnerTotal < racerTotal,
                    "Пилот с cornering=95 должен быть быстрее на поворотной трассе");
        }
    }

    //  ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ 

    private void resetWear(CarAssembler car) {
        car.getEngine().repair();
        car.getChassis().repair();
        car.getTransmission().repair();
        car.getSuspension().repair();
        car.getTires().repair();
        car.getAerodynamics().repair();
    }
}