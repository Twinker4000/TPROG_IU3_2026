package zovauto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.*;

import static org.junit.jupiter.api.Assertions.*;


// Тесты сборки болида и совместимости компонентов.

@DisplayName("Сборка болида и совместимость")
class CarAssemblerTest {

    // =================== СОВМЕСТИМОСТЬ: ШАССИ ↔ ДВИГАТЕЛЬ ===================

    @Nested
    @DisplayName("Совместимость Шасси ↔ Двигатель")
    class ChassisEngineCompatibility {

        @Test
        @DisplayName("LIGHTWEIGHT шасси НЕ поддерживает TURBOCHARGED двигатель")
        void lightweightRejectsTurbo() {
            // LIGHTWEIGHT поддерживает ТОЛЬКО ATMOSPHERIC
            Chassis chassis = TestFactory.lightBudgetChassis();
            Engine engine = TestFactory.turboStandardEngine();

            String result = chassis.canAcceptEngine(engine);
            assertNotEquals("OK", result,
                    "Лёгкое шасси не должно принимать турбо двигатель");
        }

        @Test
        @DisplayName("LIGHTWEIGHT шасси поддерживает ATMOSPHERIC двигатель по типу")
        void lightweightAcceptsAtmosphericType() {
            // LIGHTWEIGHT поддерживает ATMOSPHERIC — проверяем только тип
            Chassis chassis = TestFactory.lightBudgetChassis();
            Engine engine = TestFactory.atmosphericBudgetEngine();

            String result = chassis.canAcceptEngine(engine);
            // Может не быть OK из-за веса, но если не OK — причина должна быть в весе, не типе
            if (!"OK".equals(result)) {
                assertFalse(result.contains("не поддерживает"),
                        "Если не OK, причина должна быть в весе, а не типе");
            }
        }

        @Test
        @DisplayName("HEAVY_DUTY PREMIUM шасси принимает любой двигатель")
        void heavyDutyAcceptsAll() {
            // HEAVY_DUTY поддерживает все типы, макс масса 210–270 > любой двигатель
            Chassis chassis = TestFactory.heavyPremiumChassis();

            // Проверяем все типы двигателей
            for (EngineModel model : EngineModel.values()) {
                Engine engine = new Engine(ComponentGrade.BUDGET, model);
                String result = chassis.canAcceptEngine(engine);
                assertEquals("OK", result,
                        "HEAVY_DUTY PREMIUM должен принимать " + model + " двигатель");
            }
        }

        @Test
        @DisplayName("Двигатель превышающий макс. массу шасси отклоняется")
        void engineTooHeavyRejected() {
            // LIGHTWEIGHT BUDGET: maxEngineWeight = 70–91
            // HYBRID двигатель: weight = 135–160 → всегда превышает
            Chassis chassis = TestFactory.lightBudgetChassis();
            Engine engine = TestFactory.hybridPremiumEngine();

            String result = chassis.canAcceptEngine(engine);
            assertNotEquals("OK", result,
                    "Гибридный двигатель слишком тяжёл для лёгкого шасси");
        }
    }

    // =================== СОВМЕСТИМОСТЬ: ТРАНСМИССИЯ ↔ ДВИГАТЕЛЬ ===================

    @Nested
    @DisplayName("Совместимость Трансмиссия ↔ Двигатель")
    class TransmissionEngineCompatibility {

        @Test
        @DisplayName("PREMIUM трансмиссия выдерживает момент BUDGET атмосферного двигателя")
        void premiumTransHandlesAtmosphericBudget() {
            // PREMIUM КПП: maxTorque ≈ 750–1425
            // BUDGET ATMOSPHERIC: torque ≈ 280–385
            // 750 > 385 → всегда OK
            Transmission trans = TestFactory.premiumTransmission();
            Engine engine = TestFactory.atmosphericBudgetEngine();

            assertEquals("OK", trans.canWorkWithEngine(engine),
                    "PREMIUM КПП должна выдержать BUDGET атмосферный двигатель");
        }

        @Test
        @DisplayName("BUDGET трансмиссия НЕ выдерживает момент HYBRID PREMIUM двигателя")
        void budgetTransFailsHybridPremium() {
            // BUDGET КПП: maxTorque ≈ 350–665
            // HYBRID PREMIUM: torque ≈ 1200–1500
            // 665 < 1200 → всегда FAIL
            Transmission trans = TestFactory.budgetTransmission();
            Engine engine = TestFactory.hybridPremiumEngine();

            String result = trans.canWorkWithEngine(engine);
            assertNotEquals("OK", result,
                    "BUDGET КПП не должна выдержать HYBRID PREMIUM двигатель");
            assertTrue(result.contains("превышает"),
                    "Сообщение должно указывать на превышение момента");
        }
    }

    // =================== СОВМЕСТИМОСТЬ: ШАССИ ↔ ПОДВЕСКА ===================

    @Nested
    @DisplayName("Совместимость Шасси ↔ Подвеска")
    class ChassisSuspensionCompatibility {

        @Test
        @DisplayName("LIGHTWEIGHT шасси отклоняет STIFF подвеску")
        void lightweightRejectsStiff() {
            // Правило: "Лёгкий каркас не выдержит жёсткую подвеску" — детерминировано
            Chassis chassis = TestFactory.lightBudgetChassis();
            Suspension susp = TestFactory.stiffSuspension();

            String result = chassis.canAcceptSuspension(susp);
            assertNotEquals("OK", result,
                    "Лёгкое шасси не должно принимать жёсткую подвеску");
        }

        @Test
        @DisplayName("HEAVY_DUTY шасси отклоняет SOFT подвеску")
        void heavyDutyRejectsSoft() {
            // Правило: "Усиленный каркас требует средней или жёсткой подвески"
            Chassis chassis = TestFactory.heavyPremiumChassis();
            Suspension susp = TestFactory.softSuspension();

            String result = chassis.canAcceptSuspension(susp);
            assertNotEquals("OK", result,
                    "Тяжёлое шасси не должно принимать мягкую подвеску");
        }

        @Test
        @DisplayName("BALANCED шасси принимает любую подвеску")
        void balancedAcceptsAnySuspension() {
            Chassis chassis = TestFactory.balancedStandardChassis();

            for (SuspensionModel model : SuspensionModel.values()) {
                Suspension susp = new Suspension(ComponentGrade.STANDARD, model);
                String result = chassis.canAcceptSuspension(susp);
                // STIFF может потребовать жёсткость ≥ 70, но BALANCED STANDARD
                // rigidity = 60–80, поэтому может и пройти. Проверяем, что SOFT и MEDIUM точно OK
                if (model != SuspensionModel.STIFF) {
                    assertEquals("OK", result,
                            "BALANCED шасси должно принимать " + model + " подвеску");
                }
            }
        }
    }

    // =================== ПОЛНАЯ СБОРКА ===================

    @Nested
    @DisplayName("Полная сборка болида")
    class FullAssembly {

        @Test
        @DisplayName("Совместимый набор проходит проверку checkAssembler")
        void compatibleSetPassesCheck() {
            CarAssembler car = TestFactory.assembledCar();

            assertTrue(car.checkAssembler(),
                    "Совместимый набор должен пройти все проверки. Ошибки: " +
                            car.getWarnings());
        }

        @Test
        @DisplayName("Неполный болид не проходит проверку")
        void incompleteCarFailsCheck() {
            // Создаём болид без двигателя
            CarAssembler car = new CarAssembler();
            car.setChassis(TestFactory.heavyPremiumChassis());
            // engine не установлен

            assertTrue(car.isIncomplete(),
                    "Болид без двигателя должен быть неполным");
        }

        @Test
        @DisplayName("isIncomplete = true когда нет хотя бы одного компонента")
        void isIncompleteWithMissingComponent() {
            CarAssembler car = new CarAssembler();

            assertTrue(car.isIncomplete(),
                    "Пустой сборщик должен быть неполным");

            car.setChassis(TestFactory.heavyPremiumChassis());
            assertTrue(car.isIncomplete(),
                    "Болид только с шасси всё ещё неполный");
        }

        @Test
        @DisplayName("hasDestroyedComponents обнаруживает разрушенные детали")
        void detectsDestroyedComponents() {
            CarAssembler car = TestFactory.assembledCar();
            assertFalse(car.hasDestroyedComponents(),
                    "Новый болид не должен иметь разрушенных компонентов");

            car.getEngine().destroy();
            assertTrue(car.hasDestroyedComponents(),
                    "Должен обнаружить разрушенный двигатель");
        }

        @Test
        @DisplayName("checkAssembler отклоняет болид с компонентами 100% износа")
        void rejectsFullyWornComponents() {
            CarAssembler car = TestFactory.assembledCar();
            car.getEngine().setWear(100);

            assertFalse(car.checkAssembler(),
                    "Болид с полностью изношенным двигателем не должен пройти проверку");
        }
    }

    // =================== setComponent ====================

    @Test
    @DisplayName("setComponent корректно определяет тип и устанавливает компонент")
    void setComponentByType() {
        CarAssembler car = new CarAssembler();
        Engine engine = TestFactory.atmosphericBudgetEngine();

        boolean result = car.setComponent(engine);
        assertTrue(result, "setComponent должен принять Engine");
        assertSame(engine, car.getEngine(),
                "getEngine должен вернуть установленный компонент");
    }

    @Test
    @DisplayName("setComponent с null возвращает false")
    void setComponentNull() {
        CarAssembler car = new CarAssembler();
        assertFalse(car.setComponent(null));
    }
}