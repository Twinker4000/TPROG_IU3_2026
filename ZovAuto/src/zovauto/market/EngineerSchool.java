package zovauto.market;

import zovauto.auto.utils.EngineerSpec;
import zovauto.company.Company;
import zovauto.person.Engineer;
import zovauto.person.RandomPerson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EngineerSchool {
    private List<Engineer> available;
    private static final int INITIAL_COUNT = 2;
    private static final int REFRESH_ADD = 3;
    private static final int MAX_SIZE = 8;

    public EngineerSchool() {
        available = new ArrayList<>();
        generateInitial();
    }

    private void generateInitial() {
        for (int i = 0; i < INITIAL_COUNT; i++) {
            available.add(RandomPerson.generateEngineer(EngineerSpec.MECHANIC));
            available.add(RandomPerson.generateEngineer(EngineerSpec.ELECTRICIAN));
            available.add(RandomPerson.generateEngineer(EngineerSpec.AERODYNAMICIST));
        }
    }

    public void refresh() {
        for (int i = 0; i < REFRESH_ADD; i++) {
            available.add(RandomPerson.generateEngineer(EngineerSpec.getRandom()));
        }
        if (available.size() > MAX_SIZE) {
            available = new ArrayList<>(available.subList(0, MAX_SIZE));
        }
    }

    public boolean hire(Company company, Engineer engineer) {
        if (!available.contains(engineer)) return false;
        if (company.hireEngineer(engineer)) {
            available.remove(engineer);
            return true;
        }
        return false;
    }

    public List<Engineer> getAvailable() {
        return Collections.unmodifiableList(available);
    }

    public boolean isEmpty() {
        return available.isEmpty();
    }

    public String display() {
        if (available.isEmpty()) return "  Нет доступных инженеров.\n";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < available.size(); i++) {
            sb.append(String.format("    %d) %s%n", i + 1, available.get(i)));
        }
        return sb.toString();
    }
}