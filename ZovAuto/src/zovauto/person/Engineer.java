package zovauto.person;

import zovauto.auto.utils.EngineerSpec;
import zovauto.auto.component.Component;

public class Engineer extends Person {
    private EngineerSpec specialization;
    private double skillLevel; // 0-100

    public Engineer(String name, int salary, EngineerSpec specialization, double skillLevel) {
        super(name, salary);
        this.specialization = specialization;
        this.skillLevel = skillLevel;
    }

    @Override
    public String getRole() { return "Инженер"; }

    public EngineerSpec getSpecialization() { return specialization; }
    public double getSkillLevel()          { return skillLevel; }

    /**
     * Ремонт компонента: снижает износ в зависимости от навыка.
     * Только MECHANIC может ремонтировать.
     * @return количество восстановленного износа
     */
    public int repairComponent(Component component) {
        if (specialization != EngineerSpec.MECHANIC) return 0;
        if (component == null || component.isDestroyed()) return 0;

        int repairAmount = (int) (skillLevel * 0.5); // до 50% восстановления
        int currentWear = component.getWear();
        int newWear = Math.max(0, currentWear - repairAmount);
        // Нужен метод setWear или repair(amount) в Component
        // Пока используем repair() для полного сброса — упрощение
        if (currentWear > 0) {
            component.repair();
            component.increaseWear(newWear);
        }
        return currentWear - newWear;
    }

    /**
     * Бонус к скорости для гонки (м/с).
     * Зависит от специализации.
     */
    public double getRaceBonus() {
        return skillLevel / 100.0 * 2.0; // до 2 м/с на инженера
    }

    @Override
    public String toString() {
        return String.format("%s %s [%s] | навык: %.0f | %d$",
                getRole(), getName(), specialization, skillLevel, getSalary());
    }
}