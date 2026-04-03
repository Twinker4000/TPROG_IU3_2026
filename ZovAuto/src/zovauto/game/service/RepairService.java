package zovauto.game.service;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.Component;
import zovauto.company.Company;
import zovauto.person.Engineer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RepairService {

    /**
     * Описание плана ремонта одного компонента.
     */
    public record RepairItem(
            Component component,
            int wearBefore,
            int wearAfter,
            int cost,
            RepairStatus status
    ) {}

    public enum RepairStatus {
        DESTROYED,    // разрушен — не ремонтируется
        PERFECT,      // износ 0 — не нужен ремонт
        FREE,         // улучшение минимально, бесплатно
        REPAIRABLE    // можно починить за деньги
    }

    // ======================= ПЛАН РЕМОНТА =======================

    /**
     * Рассчитывает план ремонта для всех компонентов болида.
     * Не выполняет ремонт — только считает.
     */
    public List<RepairItem> buildRepairPlan(CarAssembler car, Engineer mechanic) {
        Component[] comps = {
                car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()
        };
        List<RepairItem> plan = new ArrayList<>();
        for (Component c : comps) {
            plan.add(buildItem(c, mechanic));
        }
        return plan;
    }

    /**
     * Считает суммарную стоимость ремонтируемых компонентов.
     */
    public int calculateTotalCost(List<RepairItem> plan) {
        return plan.stream()
                .filter(i -> i.status() == RepairStatus.REPAIRABLE)
                .mapToInt(RepairItem::cost)
                .sum();
    }

    /**
     * Есть ли хоть один ремонтируемый компонент.
     */
    public boolean hasRepairableItems(List<RepairItem> plan) {
        return plan.stream().anyMatch(i -> i.status() == RepairStatus.REPAIRABLE);
    }

    // ======================= ВЫПОЛНЕНИЕ РЕМОНТА =======================

    /**
     * Полный ремонт: чиним все REPAIRABLE компоненты.
     * Возвращает список фактически отремонтированных позиций.
     */
    public List<RepairItem> executeFullRepair(List<RepairItem> plan,
                                              Engineer mechanic, Company company) {
        List<RepairItem> done = new ArrayList<>();
        for (RepairItem item : plan) {
            if (item.status() != RepairStatus.REPAIRABLE) continue;
            int paid = mechanic.repairComponentPaid(item.component(), company);
            if (paid > 0) done.add(item);
        }
        return done;
    }

    /**
     * Частичный ремонт: чиним по убыванию износа, пока хватает денег.
     * Возвращает список фактически отремонтированных позиций.
     */
    public List<RepairItem> executePartialRepair(List<RepairItem> plan,
                                                 Engineer mechanic, Company company) {
        List<RepairItem> sorted = plan.stream()
                .filter(i -> i.status() == RepairStatus.REPAIRABLE)
                .sorted(Comparator.comparingInt(RepairItem::wearBefore).reversed())
                .toList();

        List<RepairItem> done = new ArrayList<>();
        for (RepairItem item : sorted) {
            if (!company.canAfford(item.cost())) continue;
            int paid = mechanic.repairComponentPaid(item.component(), company);
            if (paid > 0) done.add(item);
        }
        return done;
    }

    // ======================= УТИЛИТЫ =======================

    /**
     * Строит одну запись плана ремонта для компонента.
     */
    private RepairItem buildItem(Component c, Engineer mechanic) {
        if (c.isDestroyed()) {
            return new RepairItem(c, c.getWear(), c.getWear(), 0, RepairStatus.DESTROYED);
        }
        if (c.getWear() == 0) {
            return new RepairItem(c, 0, 0, 0, RepairStatus.PERFECT);
        }
        int cost = mechanic.calculateRepairCost(c);
        int repairAmount = (int) (mechanic.getSkillLevel() * 0.5);
        int newWear = Math.max(0, c.getWear() - repairAmount);

        if (cost == 0) {
            return new RepairItem(c, c.getWear(), newWear, 0, RepairStatus.FREE);
        }
        return new RepairItem(c, c.getWear(), newWear, cost, RepairStatus.REPAIRABLE);
    }
}