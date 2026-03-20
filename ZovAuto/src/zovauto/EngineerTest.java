package zovauto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import zovauto.auto.CarAssembler;
import zovauto.auto.component.Engine;
import zovauto.auto.utils.EngineerSpec;
import zovauto.auto.utils.SectionType;
import zovauto.auto.utils.WeatherType;
import zovauto.person.Engineer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты работы инженеров: ремонт, бонусы по специализациям.
 * Покрывает требование ЛР2 п.6 — Корректность работы всего персонала.
 */
@DisplayName("Инженеры — ремонт и бонусы")
class EngineerTest {

    // =================== РЕМОНТ (MECHANIC) ===================

    @Nested
    @DisplayName("Механик — ремонт")
    class MechanicRepair {

        @Test
        @DisplayName("Механик снижает износ компонента")
        void mechanicReducesWear() {
            Engineer mechanic = TestFactory.mechanic(80); // skill=80
            Engine engine = TestFactory.atmosphericBudgetEngine();
            engine.setWear(60);

            int repaired = mechanic.repairComponent(engine);

            assertTrue(repaired > 0,
                    "Механик должен восстановить часть износа");
            assertTrue(engine.getWear() < 60,
                    "Износ после ремонта должен уменьшиться");
        }

        @Test
        @DisplayName("Механик с skill=100 восстанавливает до 50 единиц износа")
        void maxRepairAmount() {
            Engineer mechanic = TestFactory.mechanic(100);
            Engine engine = TestFactory.atmosphericBudgetEngine();
            engine.setWear(70);

            // skill * 0.5 = 50 → должен восстановить 50 единиц: 70 → 20
            mechanic.repairComponent(engine);
            assertEquals(20, engine.getWear(),
                    "Механик skill=100 должен восстановить 50 единиц");
        }

        @Test
        @DisplayName("Механик не может отремонтировать разрушенный компонент")
        void cannotRepairDestroyed() {
            Engineer mechanic = TestFactory.mechanic(100);
            Engine engine = TestFactory.atmosphericBudgetEngine();
            engine.destroy();

            int repaired = mechanic.repairComponent(engine);
            assertEquals(0, repaired,
                    "Разрушенный компонент не подлежит ремонту");
            assertEquals(100, engine.getWear());
        }

        @Test
        @DisplayName("Аэродинамик НЕ может ремонтировать (только механик)")
        void aerodynamicistCannotRepair() {
            Engineer aero = TestFactory.aerodynamicist(100);
            Engine engine = TestFactory.atmosphericBudgetEngine();
            engine.setWear(50);

            int repaired = aero.repairComponent(engine);
            assertEquals(0, repaired,
                    "Аэродинамик не должен уметь ремонтировать");
            assertEquals(50, engine.getWear(),
                    "Износ не должен измениться");
        }
    }

    // =================== СНИЖЕНИЕ РИСКА ИНЦИДЕНТА (MECHANIC) ===================

    @Test
    @DisplayName("Механик снижает шанс инцидента, остальные — нет")
    void incidentReductionOnlyMechanic() {
        Engineer mechanic = TestFactory.mechanic(100);
        Engineer aero = TestFactory.aerodynamicist(100);
        Engineer elec = TestFactory.electrician(100);

        assertTrue(mechanic.getIncidentReductionFactor() > 0,
                "Механик должен снижать шанс инцидента");
        assertEquals(0, aero.getIncidentReductionFactor(),
                "Аэродинамик не влияет на шанс инцидента");
        assertEquals(0, elec.getIncidentReductionFactor(),
                "Электронщик не влияет на шанс инцидента");
    }

    // =================== БОНУСЫ ПО СПЕЦИАЛИЗАЦИЯМ ===================

    @Nested
    @DisplayName("Бонусы к скорости по секциям")
    class SectionBonuses {

        private CarAssembler car;

        @org.junit.jupiter.api.BeforeEach
        void setUp() {
            car = TestFactory.assembledCar();
        }

        @Test
        @DisplayName("Аэродинамик даёт максимальный бонус на TURN секции")
        void aeroMaxOnTurn() {
            Engineer aero = TestFactory.aerodynamicist(80);

            double turnBonus = aero.getRaceBonusForSection(car, SectionType.TURN, WeatherType.DRY);
            double straightBonus = aero.getRaceBonusForSection(car, SectionType.STRAIGHT, WeatherType.DRY);

            assertTrue(turnBonus > straightBonus,
                    "Аэродинамик должен давать больший бонус на повороте, чем на прямой");
        }

        @Test
        @DisplayName("Электронщик даёт максимальный бонус на STRAIGHT секции")
        void electricMaxOnStraight() {
            Engineer elec = TestFactory.electrician(80);

            double straightBonus = elec.getRaceBonusForSection(car, SectionType.STRAIGHT, WeatherType.DRY);
            double turnBonus = elec.getRaceBonusForSection(car, SectionType.TURN, WeatherType.DRY);

            assertTrue(straightBonus > turnBonus,
                    "Электронщик должен давать больший бонус на прямой, чем в повороте");
        }

        @Test
        @DisplayName("Механик даёт бонус на всех секциях (равномерный)")
        void mechanicGivesUniformBonus() {
            Engineer mech = TestFactory.mechanic(80);

            double straightBonus = mech.getRaceBonusForSection(car, SectionType.STRAIGHT, WeatherType.DRY);
            double turnBonus = mech.getRaceBonusForSection(car, SectionType.TURN, WeatherType.DRY);

            // Механик даёт одинаковый бонус на всех секциях
            assertEquals(straightBonus, turnBonus, 0.01,
                    "Механик даёт одинаковый бонус на всех секциях");
        }

        @Test
        @DisplayName("Инженер с skill=0 не даёт бонуса")
        void zeroSkillNoBonus() {
            Engineer eng = new Engineer("Zero", 1000, EngineerSpec.AERODYNAMICIST, 0);

            double bonus = eng.getRaceBonusForSection(car, SectionType.TURN, WeatherType.DRY);
            assertEquals(0, bonus, 0.001,
                    "Инженер с нулевым навыком не должен давать бонуса");
        }

        @Test
        @DisplayName("Механик даёт больший бонус в дождь")
        void mechanicBetterInWet() {
            Engineer mech = TestFactory.mechanic(80);

            double dryBonus = mech.getRaceBonusForSection(car, SectionType.STRAIGHT, WeatherType.DRY);
            double wetBonus = mech.getRaceBonusForSection(car, SectionType.STRAIGHT, WeatherType.WET);

            assertTrue(wetBonus > dryBonus,
                    "Механик должен давать больший бонус в дождь (надёжность важнее)");
        }
    }
}