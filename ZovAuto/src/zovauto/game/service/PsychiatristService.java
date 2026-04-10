package zovauto.game.service;

import zovauto.company.Company;
import zovauto.eldritch.Psychiatrist;
import zovauto.eldritch.Psychiatrist.TreatmentPlan;
import zovauto.eldritch.Psychiatrist.TreatmentResult;
import zovauto.person.Engineer;
import zovauto.person.Person;
import zovauto.person.Pilot;

import java.util.List;

public class PsychiatristService {

    /**
     * Возвращает всех проклятых пилотов компании.
     */
    public List<Pilot> getCursedPilots(Company company) {
        return company.getPilots().stream()
                .filter(Person::isCursed)
                .toList();
    }

    /**
     * Возвращает всех проклятых инженеров компании.
     */
    public List<Engineer> getCursedEngineers(Company company) {
        return company.getEngineers().stream()
                .filter(Person::isCursed)
                .toList();
    }

    /**
     * Есть ли вообще проклятые в команде.
     */
    public boolean hasCursed(Company company) {
        return !getCursedPilots(company).isEmpty()
                || !getCursedEngineers(company).isEmpty();
    }

    /**
     * Лечит выбранного человека выбранным планом.
     */
    public TreatmentResult treat(Person person, TreatmentPlan plan, Company company) {
        return Psychiatrist.treat(person, plan, company);
    }

    /**
     * Возвращает все планы лечения.
     */
    public TreatmentPlan[] getPlans() {
        return TreatmentPlan.values();
    }
}