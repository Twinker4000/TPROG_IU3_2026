package zovauto.game.service;

import zovauto.auto.component.*;

import java.util.ArrayList;
import java.util.List;

public class AssemblyService {

    /**
     * Результат одной проверки совместимости.
     */
    public record CompatibilityCheck(String pair, String result) {
        public boolean isOk() { return "OK".equals(result); }
    }

    // ======================= ПРОВЕРКИ СОВМЕСТИМОСТИ =======================

    /**
     * Проверяет все пары совместимости для выбранных компонентов.
     * Возвращает список результатов (OK или описание проблемы).
     */
    public List<CompatibilityCheck> checkAll(Chassis ch, Engine en,
                                             Transmission tr, Suspension su,
                                             Aerodynamics ae) {
        List<CompatibilityCheck> checks = new ArrayList<>();
        checks.add(new CompatibilityCheck("Шасси ↔ Двигатель",     ch.canAcceptEngine(en)));
        checks.add(new CompatibilityCheck("Трансмиссия ↔ Двигатель", tr.canWorkWithEngine(en)));
        checks.add(new CompatibilityCheck("Шасси ↔ Подвеска",      ch.canAcceptSuspension(su)));
        checks.add(new CompatibilityCheck("Аэро ↔ Шасси",          ae.checkCompatibilityWithChassis(ch)));
        return checks;
    }

    /**
     * Проверяет одну пару: шасси ↔ двигатель.
     */
    public CompatibilityCheck checkChassisEngine(Chassis ch, Engine en) {
        return new CompatibilityCheck("Шасси ↔ Двигатель", ch.canAcceptEngine(en));
    }

    /**
     * Проверяет одну пару: трансмиссия ↔ двигатель.
     */
    public CompatibilityCheck checkTransmissionEngine(Transmission tr, Engine en) {
        return new CompatibilityCheck("Трансмиссия ↔ Двигатель", tr.canWorkWithEngine(en));
    }

    /**
     * Проверяет одну пару: шасси ↔ подвеска.
     */
    public CompatibilityCheck checkChassisSuspension(Chassis ch, Suspension su) {
        return new CompatibilityCheck("Шасси ↔ Подвеска", ch.canAcceptSuspension(su));
    }

    /**
     * Проверяет одну пару: аэро ↔ шасси.
     */
    public CompatibilityCheck checkAeroChassis(Aerodynamics ae, Chassis ch) {
        return new CompatibilityCheck("Аэро ↔ Шасси", ae.checkCompatibilityWithChassis(ch));
    }

    // ======================= ИТОГОВЫЕ ДАННЫЕ СБОРКИ =======================

    /**
     * Считает суммарную стоимость компонентов.
     */
    public int calculateTotalCost(Chassis ch, Engine en, Transmission tr,
                                  Suspension su, Tires ti, Aerodynamics ae) {
        return ch.getPriceWithWear() + en.getPriceWithWear() + tr.getPriceWithWear()
                + su.getPriceWithWear() + ti.getPriceWithWear() + ae.getPriceWithWear();
    }

    /**
     * Считает расчётный вес болида.
     */
    public double calculateTotalWeight(Chassis ch, Engine en,
                                       Suspension su, Tires ti, Aerodynamics ae) {
        return en.getWeight() + ch.getWeight() + su.getWeight()
                + ti.getWeight() + ae.getWeight() + 40;
    }

    /**
     * Проверяет, есть ли несовместимые пары.
     */
    public boolean hasIncompatibilities(List<CompatibilityCheck> checks) {
        return checks.stream().anyMatch(c -> !c.isOk());
    }
}