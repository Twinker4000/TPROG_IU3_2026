package zovauto.person;

import zovauto.auto.utils.EngineerSpec;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomPerson {

    private static final String[] FIRST_NAMES = {
            "Howard", "Herbert", "Randolph", "Charles", "Robert",
            "Henry", "Walter", "Joseph", "Richard", "Nathaniel",
            "Wilbur", "Crawford", "Daniel", "Francis", "Thomas",
            "Edward", "Albert", "George", "Frederick", "Harley",
            "Asenath", "Lavinia", "Ward", "Ephraim", "Armitage"
    };

    private static final String[] LAST_NAMES = {
            "Lovecraft", "West", "Carter", "Ward", "Olmstead",
            "Armitage", "Gilman", "Curwen", "Pickman", "Peaslee",
            "Whateley", "Tillinghast", "Waite", "Upton", "Derby",
            "Warren", "Marsh", "Mason", "Blake", "Phillips",
            "Dexter", "Dyer", "Lake", "Danforth", "Wilmarth"
    };

    private RandomPerson() {}

    public static String getRandomName() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        return FIRST_NAMES[r.nextInt(FIRST_NAMES.length)] + " "
                + LAST_NAMES[r.nextInt(LAST_NAMES.length)];
    }

    // ======================= ПИЛОТЫ =======================

    public static Pilot generatePilot() {
        ThreadLocalRandom r = ThreadLocalRandom.current();

        double speed       = r.nextDouble(30, 100);
        double cornering   = r.nextDouble(30, 100);
        double consistency = r.nextDouble(30, 100);
        double wetSkill    = r.nextDouble(20, 100);
        double aggression  = r.nextDouble(10, 90);
        double experience  = r.nextDouble(20, 100);

        double avgSkill = (speed + cornering + consistency + wetSkill + experience) / 5.0;
        int salary = (int) (avgSkill * r.nextDouble(800, 1200));

        return new Pilot(getRandomName(), salary, speed, cornering,
                consistency, wetSkill, aggression, experience);
    }

    /**
     * Генерация нескольких пилотов для выбора (магазин).
     */
    public static List<Pilot> generatePilotPool(int count) {
        List<Pilot> pool = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            pool.add(generatePilot());
        }
        return pool;
    }

    // ======================= ИНЖЕНЕРЫ =======================

    public static Engineer generateEngineer() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        EngineerSpec spec = EngineerSpec.getRandom();
        double skill = r.nextDouble(25, 100);
        int salary = (int) (skill * r.nextDouble(400, 800));
        return new Engineer(getRandomName(), salary, spec, skill);
    }

    public static List<Engineer> generateEngineerPool(int count) {
        List<Engineer> pool = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            pool.add(generateEngineer());
        }
        return pool;
    }
}