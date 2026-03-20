package zovauto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.company.Company;
import zovauto.person.Engineer;
import zovauto.person.Pilot;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты экономики компании: покупка, продажа, найм, увольнение.
 * Покрывает требование ЛР2 п.1 — Корректность покупки и найма.
 */
@DisplayName("Компания — покупка, найм, сборка")
class CompanyTest {

    private Company rich;
    private Company poor;

    @BeforeEach
    void setUp() {
        // Перед каждым тестом создаём чистые компании
        rich = TestFactory.richCompany();
        poor = TestFactory.poorCompany();
    }

    // =================== ПОКУПКА КОМПОНЕНТОВ ===================

    @Nested
    @DisplayName("Покупка компонентов")
    class BuyingComponents {

        @Test
        @DisplayName("Успешная покупка уменьшает бюджет и добавляет в инвентарь")
        void buySuccessDeductsBudgetAndAddsToInventory() {
            Engine engine = TestFactory.atmosphericBudgetEngine();
            int price = engine.getPrice();
            double budgetBefore = rich.getBudget();

            assertTrue(rich.buyComponent(engine));
            assertEquals(budgetBefore - price, rich.getBudget(), 0.01,
                    "Бюджет должен уменьшиться на цену компонента");
            assertTrue(rich.getInventory().contains(engine),
                    "Компонент должен появиться в инвентаре");
        }

        @Test
        @DisplayName("Покупка при недостаточном бюджете отклоняется")
        void buyFailsWithInsufficientBudget() {
            Engine engine = TestFactory.hybridPremiumEngine();
            // Бюджет poor = 100, цена HYBRID PREMIUM >> 100

            assertFalse(poor.buyComponent(engine),
                    "Покупка при нехватке средств должна вернуть false");
            assertFalse(poor.getInventory().contains(engine),
                    "Компонент не должен появиться в инвентаре");
        }

        @Test
        @DisplayName("Покупка null компонента отклоняется")
        void buyNullFails() {
            assertFalse(rich.buyComponent(null));
        }
    }

    // =================== НАЙМ ПИЛОТОВ ===================

    @Nested
    @DisplayName("Найм пилотов")
    class HiringPilots {

        @Test
        @DisplayName("Успешный найм добавляет пилота и списывает зарплату")
        void hireDeductsSalary() {
            Pilot pilot = TestFactory.cheapPilot(); // зарплата 100
            double before = rich.getBudget();

            assertTrue(rich.hirePilot(pilot));
            assertEquals(before - pilot.getSalary(), rich.getBudget(), 0.01);
            assertTrue(rich.getPilots().contains(pilot));
        }

        @Test
        @DisplayName("Найм при нехватке средств отклоняется")
        void hireFailsWithNoBudget() {
            Pilot pilot = TestFactory.speedPilot(); // зарплата 50000

            assertFalse(poor.hirePilot(pilot),
                    "Найм при нехватке средств должен вернуть false");
            assertTrue(poor.getPilots().isEmpty());
        }

        @Test
        @DisplayName("Увольнение удаляет пилота из списка")
        void firePilotRemoves() {
            Pilot pilot = TestFactory.cheapPilot();
            rich.hirePilot(pilot);

            assertTrue(rich.firePilot(pilot));
            assertFalse(rich.getPilots().contains(pilot));
        }
    }

    // =================== НАЙМ ИНЖЕНЕРОВ ===================

    @Nested
    @DisplayName("Найм инженеров")
    class HiringEngineers {

        @Test
        @DisplayName("Успешный найм инженера")
        void hireEngineerSuccess() {
            Engineer eng = TestFactory.cheapEngineer();
            assertTrue(rich.hireEngineer(eng));
            assertTrue(rich.getEngineers().contains(eng));
        }

        @Test
        @DisplayName("Увольнение инженера")
        void fireEngineerRemoves() {
            Engineer eng = TestFactory.cheapEngineer();
            rich.hireEngineer(eng);
            assertTrue(rich.fireEngineer(eng));
            assertFalse(rich.getEngineers().contains(eng));
        }
    }

    // =================== СБОРКА ЧЕРЕЗ КОМПАНИЮ ===================

    @Nested
    @DisplayName("Сборка болида через Company")
    class AssemblyViaCompany {

        @Test
        @DisplayName("Сборка забирает компоненты из инвентаря")
        void assemblyRemovesFromInventory() {
            CarAssembler car = TestFactory.assembleCarForCompany(rich);
            assertNotNull(car, "Сборка совместимого набора должна успешно завершиться");
            assertTrue(rich.getInventory().isEmpty(),
                    "После сборки компоненты не должны оставаться в инвентаре");
            assertEquals(1, rich.getCars().size());
        }

        @Test
        @DisplayName("Сборка из компонентов не в инвентаре отклоняется")
        void assemblyFromOutsideInventoryFails() {
            // Компоненты НЕ куплены
            Chassis ch = TestFactory.heavyPremiumChassis();
            Engine en = TestFactory.atmosphericBudgetEngine();
            Transmission tr = TestFactory.premiumTransmission();
            Suspension su = TestFactory.mediumSuspension();
            Tires ti = TestFactory.dryTires();
            Aerodynamics ae = TestFactory.balancedAero();

            CarAssembler car = rich.assembleCar(ch, en, tr, su, ti, ae);
            assertNull(car, "Сборка без покупки компонентов должна вернуть null");
        }

        @Test
        @DisplayName("Разборка возвращает неповреждённые компоненты в инвентарь")
        void disassemblyReturnsComponents() {
            CarAssembler car = TestFactory.assembleCarForCompany(rich);
            assertNotNull(car);

            rich.disassembleCar(car);
            assertEquals(0, rich.getCars().size());
            assertEquals(6, rich.getInventory().size(),
                    "Все 6 компонентов должны вернуться в инвентарь");
        }

        @Test
        @DisplayName("Разрушенные компоненты НЕ возвращаются при разборке")
        void destroyedComponentsNotReturned() {
            CarAssembler car = TestFactory.assembleCarForCompany(rich);
            assertNotNull(car);

            // Разрушаем двигатель
            car.getEngine().destroy();

            rich.disassembleCar(car);
            assertEquals(5, rich.getInventory().size(),
                    "Разрушенный двигатель не должен вернуться в инвентарь");
        }
    }

    // =================== ГОТОВНОСТЬ К ГОНКЕ ===================

    @Nested
    @DisplayName("Готовность к гонке (canRace)")
    class RaceReadiness {

        @Test
        @DisplayName("canRace = false без болида")
        void cannotRaceWithoutCar() {
            rich.hirePilot(TestFactory.cheapPilot());
            rich.hireEngineer(TestFactory.cheapEngineer());

            assertFalse(rich.canRace(),
                    "Без болида нельзя участвовать в гонке");
        }

        @Test
        @DisplayName("canRace = false без пилота")
        void cannotRaceWithoutPilot() {
            TestFactory.assembleCarForCompany(rich);
            rich.hireEngineer(TestFactory.cheapEngineer());

            assertFalse(rich.canRace(),
                    "Без пилота нельзя участвовать в гонке");
        }

        @Test
        @DisplayName("canRace = false без инженера")
        void cannotRaceWithoutEngineer() {
            TestFactory.assembleCarForCompany(rich);
            rich.hirePilot(TestFactory.cheapPilot());

            assertFalse(rich.canRace(),
                    "Без инженера нельзя участвовать в гонке");
        }

        @Test
        @DisplayName("canRace = true при наличии болида, пилота и инженера")
        void canRaceWhenFullyReady() {
            TestFactory.assembleCarForCompany(rich);
            rich.hirePilot(TestFactory.cheapPilot());
            rich.hireEngineer(TestFactory.cheapEngineer());

            assertTrue(rich.canRace(),
                    "С болидом, пилотом и инженером команда готова к гонке");
        }
    }
}