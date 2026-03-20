package zovauto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import zovauto.auto.component.*;
import zovauto.auto.utils.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты базовой функциональности компонентов:
 * износ, ремонт, разрушение, цена, тип.
 * Покрывает инварианты, не зависящие от рандома.
 */

@DisplayName("Компоненты — базовое поведение")
public class ComponentTest {

    // =================== ИЗНОС ===================

    @Test
    @DisplayName("Новый компонент имеет 0% износа")
    void newComponentHasZeroWear() {
        // Любой новый компонент создаётся с wear=0 (вызов repair() в конструкторе)
        Engine engine = TestFactory.atmosphericBudgetEngine();
        assertEquals(0, engine.getWear(),
                "Новый компонент должен иметь 0% износа");
    }

    @Test
    @DisplayName("increaseWear увеличивает износ, но не выше 100%")
    void increaseWearClampedAt100() {
        Engine engine = TestFactory.atmosphericBudgetEngine();

        // Увеличиваем износ на 30
        engine.increaseWear(30);
        assertEquals(30, engine.getWear());

        // Увеличиваем ещё на 50 → суммарно 80
        engine.increaseWear(50);
        assertEquals(80, engine.getWear());

        // Увеличиваем на 50 → должно быть 100, а не 130
        engine.increaseWear(50);
        assertEquals(100, engine.getWear(),
                "Износ не должен превышать 100%");
    }

    @Test
    @DisplayName("increaseWear с отрицательным значением — берётся модуль")
    void increaseWearNegativeValue() {
        Chassis chassis = TestFactory.heavyPremiumChassis();
        chassis.increaseWear(-25);
        assertEquals(25, chassis.getWear(),
                "Отрицательное значение должно браться по модулю");
    }

    @Test
    @DisplayName("repair() сбрасывает износ до 0")
    void repairResetsWear() {
        Engine engine = TestFactory.turboStandardEngine();
        engine.increaseWear(75);
        assertEquals(75, engine.getWear());

        engine.repair();
        assertEquals(0, engine.getWear(),
                "После ремонта износ должен быть 0");
    }

    @Test
    @DisplayName("setWear устанавливает точное значение износа")
    void setWearSetsExactValue() {
        Tires tires = TestFactory.dryTires();
        tires.setWear(42);
        assertEquals(42, tires.getWear());
    }

    @Test
    @DisplayName("needsMaintenance возвращает true при износе > 50%")
    void needsMaintenanceAbove50() {
        Suspension suspension = TestFactory.mediumSuspension();

        suspension.setWear(50);
        assertFalse(suspension.needsMaintenance(),
                "При 50% износа обслуживание ещё не нужно");

        suspension.setWear(51);
        assertTrue(suspension.needsMaintenance(),
                "При 51% износа обслуживание уже необходимо");
    }

    // =================== РАЗРУШЕНИЕ ===================

    @Test
    @DisplayName("destroy() устанавливает isDestroyed и wear=100")
    void destroyMarksComponent() {
        Aerodynamics aero = TestFactory.balancedAero();
        assertFalse(aero.isDestroyed());

        aero.destroy();
        assertTrue(aero.isDestroyed(),
                "После destroy компонент должен быть отмечен как разрушенный");
        assertEquals(100, aero.getWear(),
                "Разрушенный компонент должен иметь 100% износа");
    }

    // =================== ЦЕНА ===================

    @Test
    @DisplayName("Цена уменьшается с износом")
    void priceDecreasesWithWear() {
        Engine engine = TestFactory.hybridPremiumEngine();
        int priceNew = engine.getPrice();
        assertTrue(priceNew > 0, "Новый компонент должен иметь цену > 0");

        engine.setWear(50);
        int priceWorn = engine.getPrice();
        assertTrue(priceWorn < priceNew,
                "Цена изношенного компонента должна быть меньше нового");

        engine.setWear(100);
        assertEquals(0, engine.getPrice(),
                "При 100% износа цена должна быть 0");
    }

    // =================== ТИП ===================

    @Test
    @DisplayName("getType возвращает правильное имя для каждого компонента")
    void componentTypesCorrect() {
        assertEquals("Engine", TestFactory.atmosphericBudgetEngine().getType());
        assertEquals("Chassis", TestFactory.heavyPremiumChassis().getType());
        assertEquals("Transmission", TestFactory.premiumTransmission().getType());
        assertEquals("Suspension", TestFactory.mediumSuspension().getType());
        assertEquals("Tires", TestFactory.dryTires().getType());
        assertEquals("Aerodynamics", TestFactory.balancedAero().getType());
    }

    // =================== ID ===================

    @Test
    @DisplayName("Каждый компонент имеет уникальный ID")
    void componentsHaveUniqueIds() {
        Engine e1 = TestFactory.atmosphericBudgetEngine();
        Engine e2 = TestFactory.atmosphericBudgetEngine();

        assertNotNull(e1.getId());
        assertNotNull(e2.getId());
        assertNotEquals(e1.getId(), e2.getId(),
                "Два разных компонента должны иметь разные ID");
    }

    // =================== GRADE FACTOR ===================

    @Test
    @DisplayName("Grade factor: BUDGET=0.7, STANDARD=1.0, PREMIUM=1.5")
    void gradeFactorsCorrect() {
        assertEquals(0.7, ComponentGrade.BUDGET.getFactor());
        assertEquals(1.0, ComponentGrade.STANDARD.getFactor());
        assertEquals(1.5, ComponentGrade.PREMIUM.getFactor());
    }

    // =================== ДЕГРАДАЦИЯ ШИН ===================

    @Test
    @DisplayName("Шины SOFT деградируют быстрее, чем HARD")
    void softTiresDegradeFaster() {
        Tires soft = new Tires(ComponentGrade.STANDARD, TireModel.SOFT, WeatherType.DRY);
        Tires hard = new Tires(ComponentGrade.STANDARD, TireModel.HARD, WeatherType.DRY);

        // Деградация за 5 кругов: SOFT = 5*5 = 25, HARD = 2*5 = 10
        soft.degrade(5);
        hard.degrade(5);

        assertTrue(soft.getWear() > hard.getWear(),
                "Мягкие шины должны изнашиваться быстрее жёстких");
    }
}