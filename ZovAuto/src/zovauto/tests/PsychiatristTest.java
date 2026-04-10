package zovauto.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import zovauto.company.Company;
import zovauto.eldritch.Psychiatrist;
import zovauto.eldritch.Psychiatrist.TreatmentPlan;
import zovauto.eldritch.Psychiatrist.TreatmentResult;
import zovauto.game.service.PsychiatristService;
import zovauto.person.Engineer;
import zovauto.person.Pilot;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Психиатрическая клиника")
class PsychiatristTest {

    private Company company;

    @BeforeEach
    void setUp() {
        company = TestFactory.richCompany();
    }

    // ======================= ПЛАНЫ ЛЕЧЕНИЯ =======================

    @Nested
    @DisplayName("Планы лечения")
    class TreatmentPlans {

        @Test
        @DisplayName("Три плана лечения с разными шансами и ценами")
        void threePlansExist() {
            TreatmentPlan[] plans = TreatmentPlan.values();
            assertEquals(3, plans.length);

            assertEquals(TreatmentPlan.WEAK,   plans[0]);
            assertEquals(TreatmentPlan.MEDIUM,  plans[1]);
            assertEquals(TreatmentPlan.STRONG,  plans[2]);
        }

        @Test
        @DisplayName("Шанс STRONG = 100%")
        void strongPlanGuaranteed() {
            assertEquals(1.0, TreatmentPlan.STRONG.getChance());
        }

        @Test
        @DisplayName("Стоимость растёт от WEAK к STRONG")
        void costIncreasesByPlan() {
            assertTrue(TreatmentPlan.WEAK.getCost()   < TreatmentPlan.MEDIUM.getCost());
            assertTrue(TreatmentPlan.MEDIUM.getCost() < TreatmentPlan.STRONG.getCost());
        }

        @Test
        @DisplayName("Шанс растёт от WEAK к STRONG")
        void chanceIncreasesByPlan() {
            assertTrue(TreatmentPlan.WEAK.getChance()   < TreatmentPlan.MEDIUM.getChance());
            assertTrue(TreatmentPlan.MEDIUM.getChance() < TreatmentPlan.STRONG.getChance());
        }
    }

    // ======================= ЛЕЧЕНИЕ =======================

    @Nested
    @DisplayName("Процесс лечения")
    class TreatmentProcess {

        @Test
        @DisplayName("STRONG всегда снимает проклятие")
        void strongAlwaysCures() {
            for (int i = 0; i < 20; i++) {
                Pilot cursed = TestFactory.cursedPilot();
                TreatmentResult result = Psychiatrist.treat(cursed, TreatmentPlan.STRONG, company);

                assertTrue(result.paid(),    "Оплата должна пройти");
                assertTrue(result.success(), "STRONG должен всегда вылечить");
                assertFalse(cursed.isCursed(), "Пилот должен быть вылечен");
            }
        }

        @Test
        @DisplayName("Лечение снимает деньги независимо от результата")
        void moneyDeductedRegardlessOfSuccess() {
            Pilot cursed = TestFactory.cursedPilot();
            double budgetBefore = company.getBudget();

            Psychiatrist.treat(cursed, TreatmentPlan.WEAK, company);

            assertEquals(budgetBefore - TreatmentPlan.WEAK.getCost(),
                    company.getBudget(), 0.01,
                    "Деньги должны списаться даже если лечение не помогло");
        }

        @Test
        @DisplayName("Лечение непроклятого возвращает paid=false")
        void treatingUncursedFails() {
            Pilot normal = TestFactory.averagePilot();
            double budgetBefore = company.getBudget();

            TreatmentResult result = Psychiatrist.treat(normal, TreatmentPlan.STRONG, company);

            assertFalse(result.paid(),
                    "Лечение непроклятого не должно списывать деньги");
            assertEquals(budgetBefore, company.getBudget(), 0.01,
                    "Бюджет не должен измениться");
        }

        @Test
        @DisplayName("Лечение при нехватке средств возвращает paid=false")
        void treatmentFailsWithNoBudget() {
            Company poor  = TestFactory.poorCompany();
            Pilot cursed  = TestFactory.cursedPilot();

            TreatmentResult result = Psychiatrist.treat(cursed, TreatmentPlan.STRONG, poor);

            assertFalse(result.paid(),
                    "Лечение без денег должно вернуть paid=false");
            assertTrue(cursed.isCursed(),
                    "Пилот должен остаться проклятым");
        }

        @Test
        @DisplayName("WEAK за 100 попыток иногда успешен (шанс 10%)")
        void weakOccasionallySucceeds() {
            boolean anySuccess = false;
            for (int i = 0; i < 100; i++) {
                Company freshCompany = TestFactory.richCompany();
                Pilot cursed = TestFactory.cursedPilot();
                TreatmentResult result = Psychiatrist.treat(
                        cursed, TreatmentPlan.WEAK, freshCompany);
                if (result.success()) {
                    anySuccess = true;
                    break;
                }
            }
            assertTrue(anySuccess,
                    "WEAK план должен иногда срабатывать за 100 попыток (шанс 10%)");
        }

        @Test
        @DisplayName("WEAK за 100 попыток иногда проваливается")
        void weakOccasionallyFails() {
            boolean anyFail = false;
            for (int i = 0; i < 100; i++) {
                Company freshCompany = TestFactory.richCompany();
                Pilot cursed = TestFactory.cursedPilot();
                TreatmentResult result = Psychiatrist.treat(
                        cursed, TreatmentPlan.WEAK, freshCompany);
                if (!result.success()) {
                    anyFail = true;
                    break;
                }
            }
            assertTrue(anyFail,
                    "WEAK план должен иногда проваливаться (шанс провала 90%)");
        }

        @Test
        @DisplayName("После успешного лечения isCursed=false")
        void afterSuccessfulTreatmentNotCursed() {
            Pilot cursed = TestFactory.cursedPilot();
            // STRONG гарантированно вылечит
            Psychiatrist.treat(cursed, TreatmentPlan.STRONG, company);
            assertFalse(cursed.isCursed());
        }

        @Test
        @DisplayName("Можно вылечить инженера так же как пилота")
        void canTreatEngineer() {
            Engineer cursed = TestFactory.cursedMechanic(80);
            assertTrue(cursed.isCursed());

            TreatmentResult result = Psychiatrist.treat(
                    cursed, TreatmentPlan.STRONG, company);

            assertTrue(result.success());
            assertFalse(cursed.isCursed());
        }
    }

    // ======================= PSYCHIATRIST SERVICE =======================

    @Nested
    @DisplayName("PsychiatristService")
    class ServiceTests {

        private PsychiatristService service;

        @BeforeEach
        void setUp() {
            service = new PsychiatristService();
        }

        @Test
        @DisplayName("getCursedPilots возвращает только проклятых пилотов")
        void getCursedPilotsFiltered() {
            company.hirePilot(TestFactory.averagePilot());
            company.hirePilot(TestFactory.cursedPilot());
            company.hirePilot(TestFactory.cheapPilot());

            // Проклинаем первого
            company.getPilots().get(0).curse();

            long cursedCount = service.getCursedPilots(company).size();
            assertEquals(2, cursedCount,
                    "Должно быть ровно 2 проклятых пилота");
        }

        @Test
        @DisplayName("getCursedEngineers возвращает только проклятых инженеров")
        void getCursedEngineersFiltered() {
            company.hireEngineer(TestFactory.mechanic(50));
            company.hireEngineer(TestFactory.cursedMechanic(50));

            assertEquals(1, service.getCursedEngineers(company).size());
        }

        @Test
        @DisplayName("hasCursed = false когда нет проклятых")
        void hasCursedFalseWhenNone() {
            company.hirePilot(TestFactory.averagePilot());
            company.hireEngineer(TestFactory.mechanic(50));
            assertFalse(service.hasCursed(company));
        }

        @Test
        @DisplayName("hasCursed = true когда есть хотя бы один проклятый")
        void hasCursedTrueWhenAny() {
            company.hirePilot(TestFactory.cursedPilot());
            assertTrue(service.hasCursed(company));
        }

        @Test
        @DisplayName("hasCursed = true когда проклят инженер")
        void hasCursedTrueForEngineer() {
            company.hirePilot(TestFactory.averagePilot());
            company.hireEngineer(TestFactory.cursedMechanic(50));
            assertTrue(service.hasCursed(company));
        }

        @Test
        @DisplayName("getPlans возвращает все три плана")
        void getPlansReturnsAll() {
            assertEquals(3, service.getPlans().length);
        }

        @Test
        @DisplayName("treat через сервис работает корректно")
        void treatViaService() {
            Pilot cursed = TestFactory.cursedPilot();
            TreatmentResult result = service.treat(cursed, TreatmentPlan.STRONG, company);

            assertTrue(result.success());
            assertFalse(cursed.isCursed());
        }
    }
}