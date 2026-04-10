package zovauto.survival;

import zovauto.auto.CarAssembler;
import zovauto.person.Pilot;
import zovauto.weapon.MeleeWeapon;
import zovauto.weapon.RangedWeapon;
import zovauto.weapon.Weapon;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SurvivalService {

    // Метров за ход при обычном движении
    private static final int BASE_PROGRESS   = 300;
    // Бонус при успешном обгоне
    private static final int OVERTAKE_BONUS  = 200;
    // Штраф при неудачном обгоне
    private static final int OVERTAKE_PENALTY = 100;

    // ======================= ОБГОН =======================

    /**
     * Попытка обгона.
     * Возвращает прогресс за ход (с бонусом или штрафом).
     */
    public OvertakeResult attemptOvertake(SurvivalEntry entry) {
        double chance = calculateOvertakeChance(entry);
        boolean success = ThreadLocalRandom.current().nextDouble() < chance;
        int progress = success
                ? BASE_PROGRESS + OVERTAKE_BONUS
                : BASE_PROGRESS - OVERTAKE_PENALTY;
        return new OvertakeResult(success, Math.max(0, progress), chance);
    }

    private double calculateOvertakeChance(SurvivalEntry entry) {
        CarAssembler car = entry.getArmedCar().getCar();
        Pilot pilot = entry.getPilot();

        double speedFactor    = normalize(car.getEngine().getMaxSpeed(), 200, 650);
        double handlingFactor = normalize(car.getChassis().getBaseHandling(), 30, 140);
        double pilotFactor    = normalize(pilot.getSpeed(), 0, 100);
        double wearPenalty    = calculateWearPenalty(car);

        return Math.min(0.95, Math.max(0.05,
                0.3
                        + speedFactor    * 0.3
                        + handlingFactor * 0.2
                        + pilotFactor    * 0.2
                        - wearPenalty));
    }

    // ======================= АТАКА =======================

    /**
     * Выполняет атаку одним оружием.
     */
    public AttackResult attack(SurvivalEntry attacker, SurvivalEntry target,
                               Weapon weapon, SurvivalRace race) {
        if (target == null || !target.isAlive()) {
            return new AttackResult(attacker.getTeamName(), "—", weapon, false, false);
        }

        double hitChance = calculateHitChance(attacker, target, weapon, race);
        boolean hit = ThreadLocalRandom.current().nextDouble() < hitChance;

        boolean eliminated = false;
        if (hit) {
            target.eliminate();
            eliminated = true;
        }

        return new AttackResult(
                attacker.getTeamName(), target.getTeamName(),
                weapon, hit, eliminated);
    }

    private double calculateHitChance(SurvivalEntry attacker, SurvivalEntry target,
                                      Weapon weapon, SurvivalRace race) {
        double base = weapon.getAccuracy();
        double aggressionBonus = normalize(attacker.getPilot().getAggression(), 0, 100) * 0.2;

        if (weapon instanceof RangedWeapon ranged) {
            List<SurvivalEntry> standings = race.getStandings();
            int distance = Math.abs(
                    standings.indexOf(attacker) - standings.indexOf(target));
            return Math.min(0.95, Math.max(0.05,
                    ranged.getHitChance(distance) + aggressionBonus));
        }

        // Ближний бой
        return Math.min(0.95, Math.max(0.05, base + aggressionBonus));
    }

    // ======================= ХОД БОТОВ =======================

    /**
     * Выполняет ходы всех живых ботов.
     * Возвращает список событий хода.
     */
    public List<TurnEvent> processBotTurns(SurvivalRace race) {
        List<TurnEvent> events = new ArrayList<>();
        String playerName = race.getPlayerTeamName();

        for (SurvivalEntry bot : new ArrayList<>(race.getAlive())) {
            if (bot.getTeamName().equals(playerName)) continue;
            if (!bot.isAlive()) continue;

            TurnAction action = BotAI.chooseAction(bot, race);

            if (action == TurnAction.OVERTAKE) {
                OvertakeResult result = attemptOvertake(bot);
                race.advanceProgress(bot.getTeamName(), result.progress());
                events.add(new TurnEvent(bot.getTeamName(), action,
                        result.success() ? "обогнал" : "не смог обогнать", null));
            } else {
                // Атака
                List<AttackResult> attacks = new ArrayList<>();
                for (Weapon weapon : bot.getArmedCar().getAllWeapons()) {
                    if (!race.isPlayerAlive()) break;
                    SurvivalEntry target = BotAI.chooseTarget(bot, weapon, race);
                    if (target == null) continue;
                    AttackResult ar = attack(bot, target, weapon, race);
                    attacks.add(ar);
                }
                race.advanceProgress(bot.getTeamName(), BASE_PROGRESS);
                events.add(new TurnEvent(bot.getTeamName(), action, null, attacks));
            }
        }
        return events;
    }

    // ======================= БАЗОВОЕ ПРОДВИЖЕНИЕ =======================

    /** Применяет базовое продвижение за ход (без обгона). */
    public void applyBaseProgress(SurvivalRace race, String teamName) {
        race.advanceProgress(teamName, BASE_PROGRESS);
    }

    // ======================= УТИЛИТЫ =======================

    private double calculateWearPenalty(CarAssembler car) {
        double avgWear = (car.getEngine().getWear() + car.getChassis().getWear()
                + car.getTransmission().getWear() + car.getSuspension().getWear()
                + car.getTires().getWear() + car.getAerodynamics().getWear()) / 6.0;
        return avgWear / 200.0; // до 0.5 штрафа
    }

    private double normalize(double value, double min, double max) {
        return Math.max(0, Math.min(1, (value - min) / (max - min)));
    }

    // ======================= ВЛОЖЕННЫЕ ТИПЫ =======================

    public record OvertakeResult(boolean success, int progress, double chance) {}

    public record TurnEvent(
            String teamName,
            TurnAction action,
            String overtakeDescription,
            List<AttackResult> attacks
    ) {
        public boolean isOvertake() { return action == TurnAction.OVERTAKE; }
    }
}