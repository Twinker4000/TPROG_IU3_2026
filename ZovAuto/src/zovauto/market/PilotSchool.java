package zovauto.market;

import zovauto.company.Company;
import zovauto.person.Pilot;
import zovauto.person.RandomPerson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PilotSchool {
    private List<Pilot> available;
    private static final int INITIAL_COUNT = 5;
    private static final int REFRESH_ADD = 3;
    private static final int MAX_SIZE = 8;

    public PilotSchool() {
        available = new ArrayList<>();
        generateInitial();
    }

    private void generateInitial() {
        for (int i = 0; i < INITIAL_COUNT; i++) {
            available.add(RandomPerson.generatePilot());
        }
    }

    public void refresh() {
        for (int i = 0; i < REFRESH_ADD; i++) {
            available.add(RandomPerson.generatePilot());
        }
        if (available.size() > MAX_SIZE) {
            available = new ArrayList<>(available.subList(0, MAX_SIZE));
        }
    }

    public boolean hire(Company company, Pilot pilot) {
        if (!available.contains(pilot)) return false;
        if (company.hirePilot(pilot)) {
            available.remove(pilot);
            return true;
        }
        return false;
    }

    public List<Pilot> getAvailable() {
        return Collections.unmodifiableList(available);
    }

    public boolean isEmpty() {
        return available.isEmpty();
    }

    public String display() {
        if (available.isEmpty()) return "  Нет доступных пилотов.\n";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < available.size(); i++) {
            sb.append(String.format("    %d) %s%n", i + 1, available.get(i)));
        }
        return sb.toString();
    }
}