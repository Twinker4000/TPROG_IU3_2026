package zovauto.race;

import zovauto.auto.CarAssembler;
import zovauto.person.Engineer;
import zovauto.person.Pilot;

import java.util.List;

public record RaceEntry(
        String teamName,
        CarAssembler car,
        Pilot pilot,
        List<Engineer> engineers
) {}