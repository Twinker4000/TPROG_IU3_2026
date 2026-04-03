package zovauto.market;

import zovauto.auto.utils.EngineerSpec;
import zovauto.company.Company;
import zovauto.person.Engineer;
import zovauto.person.RandomPerson;

import java.util.Comparator;
import java.util.List;

public class EngineerSchool extends AbstractListing<Engineer> {

    public EngineerSchool() {
        super();
    }

    @Override
    protected List<Engineer> generateItems(int count) {
        List<Engineer> engineers = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
            engineers.add(RandomPerson.generateEngineer(EngineerSpec.MECHANIC));
            engineers.add(RandomPerson.generateEngineer(EngineerSpec.AERODYNAMICIST));
            engineers.add(RandomPerson.generateEngineer(EngineerSpec.ELECTRICIAN));
        }
        return engineers;
    }

    @Override protected int getInitialCount() { return 5; }
    @Override protected int getRefreshCount() { return 3; }
    @Override protected int getMaxSize()      { return 8; }

    /**
     * Возвращает инженеров, отсортированных по навыку (лучшие первые).
     */
    public List<Engineer> getSorted() {
        return items.stream()
                .sorted(Comparator.comparingDouble(Engineer::getSkillLevel).reversed())
                .toList();
    }

    /**
     * Возвращает инженеров заданной специализации, отсортированных по навыку.
     */
    public List<Engineer> getBySpec(EngineerSpec spec) {
        return items.stream()
                .filter(e -> e.getSpecialization() == spec)
                .sorted(Comparator.comparingDouble(Engineer::getSkillLevel).reversed())
                .toList();
    }

    public boolean hire(Company company, Engineer engineer) {
        if (!items.contains(engineer)) return false;
        if (company.hireEngineer(engineer)) {
            removeItem(engineer);
            return true;
        }
        return false;
    }
}