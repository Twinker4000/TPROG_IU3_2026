package zovauto.market;

import zovauto.company.Company;
import zovauto.person.Pilot;
import zovauto.person.RandomPerson;

import java.util.Comparator;
import java.util.List;

public class PilotSchool extends AbstractListing<Pilot> {

    public PilotSchool() {
        super();
    }

    @Override
    protected List<Pilot> generateItems(int count) {
        List<Pilot> pilots = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            pilots.add(RandomPerson.generatePilot());
        }
        return pilots;
    }

    @Override protected int getInitialCount() { return 5; }
    @Override protected int getRefreshCount() { return 3; }
    @Override protected int getMaxSize()      { return 8; }

    /**
     * Возвращает пилотов, отсортированных по средним навыкам (лучшие первые).
     */
    public List<Pilot> getSorted() {
        return items.stream()
                .sorted(Comparator.comparingDouble(Pilot::getAverageSkill).reversed())
                .toList();
    }

    public boolean hire(Company company, Pilot pilot) {
        if (!items.contains(pilot)) return false;
        if (company.hirePilot(pilot)) {
            removeItem(pilot);
            return true;
        }
        return false;
    }
}