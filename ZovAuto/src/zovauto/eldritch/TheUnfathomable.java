package zovauto.eldritch;

import zovauto.person.Engineer;
import zovauto.person.Pilot;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Непостижимое — проклинает пилотов и инженеров с шансом 25%.
 * Появляется в конце каждой гонки.
 * Длится вечно до вмешательства психиатра.
 */
public class TheUnfathomable {

    private static final double CURSE_CHANCE = 0.25;

    private TheUnfathomable() {}

    /**
     * Пытается проклясть пилота и инженера после гонки.
     * Возвращает отчёт о произошедшем.
     */
    public static CurseReport visit(Pilot pilot, Engineer engineer) {
        boolean pilotCursed    = false;
        boolean engineerCursed = false;

        ThreadLocalRandom r = ThreadLocalRandom.current();

        if (!pilot.isCursed() && r.nextDouble() < CURSE_CHANCE) {
            pilot.curse();
            pilotCursed = true;
        }

        if (!engineer.isCursed() && r.nextDouble() < CURSE_CHANCE) {
            engineer.curse();
            engineerCursed = true;
        }

        return new CurseReport(pilotCursed, engineerCursed,
                pilot.getName(), engineer.getName());
    }

    // ======================= ОТЧЁТ =======================

    public record CurseReport(
            boolean pilotNewlyCursed,
            boolean engineerNewlyCursed,
            String pilotName,
            String engineerName
    ) {
        public boolean anyNewCurse() {
            return pilotNewlyCursed || engineerNewlyCursed;
        }
    }
}