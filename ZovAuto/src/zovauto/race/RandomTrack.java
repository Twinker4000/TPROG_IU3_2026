package zovauto.race;

import zovauto.auto.utils.SectionType;
import zovauto.auto.utils.WeatherType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomTrack {

    private static final String[] TRACK_NAMES = {
            "Мискатоник Серкит", "Аркхем Гран-При", "Иннсмаут Спидвей",
            "Данвич Даунс", "Кингспорт Марина", "Р'льех Ринг",
            "Юггот Рейсвей", "Кадат Хайтс", "Ултар Спринт",
            "Дримлэндс Гран-При", "Шогготс Серкит", "Ньярлатотеп Лейн"
    };

    private RandomTrack() {}

    public static Track generate() {
        ThreadLocalRandom r = ThreadLocalRandom.current();

        String name = TRACK_NAMES[r.nextInt(TRACK_NAMES.length)];
        int sectionCount = r.nextInt(8, 15);
        int laps = r.nextInt(3, 8);
        WeatherType weather = WeatherType.getRandom();

        List<TrackSection> sections = generateSections(sectionCount);
        return new Track(name, sections, laps, weather);
    }

    /**
     * Генерация набора трасс для выбора.
     */
    public static List<Track> generatePool(int count) {
        List<Track> pool = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            pool.add(generate());
        }
        return pool;
    }

    private static List<TrackSection> generateSections(int count) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        List<TrackSection> sections = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            SectionType type = SectionType.getRandom();
            double length = switch (type) {
                case STRAIGHT -> r.nextDouble(400, 1200);
                case TURN     -> r.nextDouble(100, 500);
                case CLIMB    -> r.nextDouble(200, 700);
                case DESCENT  -> r.nextDouble(200, 700);
            };
            double difficulty = r.nextDouble(1, 10);
            sections.add(new TrackSection(type, length, difficulty));
        }
        return sections;
    }
}