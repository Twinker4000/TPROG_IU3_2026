package zovauto.eldritch;

import zovauto.company.Company;
import zovauto.person.Person;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Психиатр лечит проклятых пилотов и инженеров.
 * Три уровня лечения с разным шансом успеха и стоимостью.
 */
public class Psychiatrist {

    public enum TreatmentPlan {
        WEAK   (0.10, 50_000,  "Сеанс разговорной терапии (10%)"),
        MEDIUM (0.50, 200_000, "Интенсивная терапия (50%)"),
        STRONG (1.00, 500_000, "Полный курс лечения (100%)");

        private final double chance;
        private final int cost;
        private final String description;

        TreatmentPlan(double chance, int cost, String description) {
            this.chance      = chance;
            this.cost        = cost;
            this.description = description;
        }

        public double getChance()      { return chance; }
        public int getCost()           { return cost; }
        public String getDescription() { return description; }

        @Override
        public String toString() {
            return String.format("%s — %,d$", description, cost);
        }
    }

    // ======================= ЛЕЧЕНИЕ =======================

    /**
     * Пытается вылечить человека выбранным планом.
     * Снимает деньги с компании независимо от результата.
     * Возвращает результат лечения.
     */
    public static TreatmentResult treat(Person person, TreatmentPlan plan, Company company) {
        if (!person.isCursed()) {
            return new TreatmentResult(false, false, 0, "Человек не проклят.");
        }
        if (!company.canAfford(plan.getCost())) {
            return new TreatmentResult(false, false, 0,
                    String.format("Недостаточно средств! Нужно: %,d$", plan.getCost()));
        }

        company.deductBudget(plan.getCost());

        boolean success = ThreadLocalRandom.current().nextDouble() < plan.getChance();
        if (success) person.uncurse();

        return new TreatmentResult(true, success, plan.getCost(),
                success ? "Лечение прошло успешно!" : "Лечение не помогло...");
    }

    // ======================= РЕЗУЛЬТАТ =======================

    public record TreatmentResult(
            boolean paid,
            boolean success,
            int costPaid,
            String message
    ) {}
}