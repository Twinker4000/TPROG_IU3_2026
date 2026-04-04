package zovauto.race;

import zovauto.auto.CarAssembler;
import zovauto.auto.component.*;
import zovauto.auto.utils.SectionType;
import zovauto.auto.utils.WeatherType;
import zovauto.person.Engineer;
import zovauto.person.Pilot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RaceSimulator {

    private static final double BASE_SPEED        = 35.0;
    private static final double MAX_CAR_BONUS     = 35.0;
    private static final double MAX_PILOT_BONUS   = 12.0;
    private static final double MAX_ENGINEER_BONUS = 5.0;
    private static final double MAX_WEATHER_PENALTY = 15.0;

    //  ПУБЛИЧНЫЙ API

    public static RaceResult simulate(RaceEntry entry, Track track) {
        return simulate(entry.teamName(), entry.car(), entry.pilot(),
                entry.engineer(), track);
    }

    public static RaceResult simulate(String teamName, CarAssembler car,
                                      Pilot pilot, Engineer engineer, Track track) {
        RaceResult result = new RaceResult(teamName, pilot.getName());

        // Проклятый пилот — жертва Ктулху на первом круге
        if (pilot.isCursed()) {
            double lapTime = simulateLap(car, pilot, engineer, track);
            result.addLapTime(lapTime);
            result.addEvent("Круг 1: Пилот " + pilot.getName()
                    + " съехал с трассы и был поглощён Ктулху!");
            result.setFinished(false);
            result.setSacrificed(true);
            return result;
        }

        for (int lap = 1; lap <= track.getLaps(); lap++) {
            double lapTime = simulateLap(car, pilot, engineer, track);
            result.addLapTime(lapTime);

            applyLapWear(car, pilot, track.getAverageDifficulty());

            String incident = checkForIncident(car, lap, engineer);
            if (incident != null) {
                result.addEvent(incident);
                result.setFinished(false);
                return result;
            }
        }
        return result;
    }

    public static List<RaceResult> simulateFullRace(List<RaceEntry> entries, Track track) {
        List<RaceResult> results = new ArrayList<>();
        for (RaceEntry entry : entries) {
            results.add(simulate(entry, track));
        }
        // Сначала финишировавшие по времени, потом DNF, жертвы — последние
        results.sort((a, b) -> {
            if (a.isSacrificed() && !b.isSacrificed()) return 1;
            if (!a.isSacrificed() && b.isSacrificed()) return -1;
            if (a.isFinished() && !b.isFinished()) return -1;
            if (!a.isFinished() && b.isFinished()) return 1;
            return Double.compare(a.getTotalTime(), b.getTotalTime());
        });
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setPosition(i + 1);
        }
        return results;
    }

    //  СИМУЛЯЦИЯ КРУГА

    private static double simulateLap(CarAssembler car, Pilot pilot,
                                      Engineer engineer, Track track) {
        double lapTime = 0;
        for (TrackSection section : track.getSections()) {
            lapTime += simulateSection(car, pilot, engineer, section, track.getWeather());
        }
        return lapTime;
    }

    private static double simulateSection(CarAssembler car, Pilot pilot,
                                          Engineer engineer, TrackSection section,
                                          WeatherType weather) {
        double carBonus       = calculateCarBonus(car, section.getType());
        double pilotBonus     = calculatePilotBonus(pilot, section.getType(), weather);
        double engineerBonus  = calculateEngineerBonus(engineer, car, section.getType(), weather);
        double weatherPenalty = calculateWeatherPenalty(car, weather);
        double difficultyFactor = calculateDifficultyFactor(section);

        double effectiveSpeed = BASE_SPEED + carBonus + pilotBonus + engineerBonus - weatherPenalty;
        effectiveSpeed *= difficultyFactor;

        double variance = ThreadLocalRandom.current().nextDouble(-0.03, 0.03);
        variance *= (1 - pilot.getConsistency() / 150.0);
        effectiveSpeed *= (1 + variance);

        double wearPenalty = calculateWearPenalty(car);
        effectiveSpeed *= (1 - wearPenalty);

        effectiveSpeed = Math.max(10, effectiveSpeed);
        return section.getLength() / effectiveSpeed;
    }

    //  БОНУС БОЛИДА

    private static double calculateCarBonus(CarAssembler car, SectionType type) {
        return switch (type) {
            case STRAIGHT -> straightBonus(car);
            case TURN     -> turnBonus(car);
            case CLIMB    -> climbBonus(car);
            case DESCENT  -> descentBonus(car);
        };
    }

    private static double straightBonus(CarAssembler car) {
        double speed  = Math.clamp(car.getEngine().getMaxSpeed(), 200.0, 650.0);
        double coeff  = Math.clamp(car.getTransmission().getCoefficient(), 0.4, 1.6);
        double lowDrag = 1 - Math.clamp(car.getAerodynamics().getDragCoefficient(), 0.1, 0.8);
        return (speed * 0.5 + coeff * 0.3 + lowDrag * 0.2) * MAX_CAR_BONUS;
    }

    private static double turnBonus(CarAssembler car) {
        double corner   = Math.clamp(car.getSuspension().getCorneringBonus(), 30, 150);
        double grip     = Math.clamp(car.getTires().getGrip(), 35, 155);
        double downforce = Math.clamp(car.getAerodynamics().getDownforce(), 20, 185);
        double handling = Math.clamp(car.getChassis().getBaseHandling(), 30, 140);
        return (corner * 0.3 + grip * 0.3 + downforce * 0.2 + handling * 0.2) * MAX_CAR_BONUS;
    }

    private static double climbBonus(CarAssembler car) {
        double torque     = Math.clamp(car.getEngine().getTorque(), 250, 1500);
        double accel      = Math.clamp(car.getEngine().getAcceleration(), 40, 155);
        double lightWeight = 1 - Math.clamp(car.getTotalWeight(), 200, 600);
        return (torque * 0.4 + accel * 0.3 + lightWeight * 0.3) * MAX_CAR_BONUS;
    }

    private static double descentBonus(CarAssembler car) {
        double stability = Math.clamp(car.getSuspension().getStabilityRating(), 25, 155);
        double handling  = Math.clamp(car.getChassis().getBaseHandling(), 30, 140);
        double grip      = Math.clamp(car.getTires().getGrip(), 35, 155);
        return (stability * 0.4 + handling * 0.3 + grip * 0.3) * MAX_CAR_BONUS;
    }

    //  БОНУС ПИЛОТА

    private static double calculatePilotBonus(Pilot p, SectionType type, WeatherType weather) {
        double skill = switch (type) {
            case STRAIGHT -> p.getSpeed() * 0.6 + p.getExperience() * 0.4;
            case TURN     -> p.getCornering() * 0.5 + p.getConsistency() * 0.3 + p.getExperience() * 0.2;
            case CLIMB    -> p.getSpeed() * 0.3 + p.getConsistency() * 0.4 + p.getExperience() * 0.3;
            case DESCENT  -> p.getCornering() * 0.3 + p.getConsistency() * 0.5 + p.getExperience() * 0.2;
        };
        double factor = skill / 100.0;
        if (weather == WeatherType.WET) {
            factor *= (0.5 + p.getWetSkill() / 200.0);
        }
        return factor * MAX_PILOT_BONUS;
    }

    //  БОНУС ИНЖЕНЕРОВ

    private static double calculateEngineerBonus(Engineer engineer, CarAssembler car,
                                                 SectionType sectionType, WeatherType weather) {
        double bonus = engineer.getRaceBonusForSection(car, sectionType, weather);
        // Проклятый инженер может дать отрицательный бонус — не ограничиваем снизу нулём
        return Math.min(MAX_ENGINEER_BONUS, bonus);
    }

    //  ШТРАФ ПОГОДЫ

    private static double calculateWeatherPenalty(CarAssembler car, WeatherType weather) {
        if (weather == WeatherType.DRY) return 0;
        if (car.getTires().getOptimalWeather() == WeatherType.WET) return 3;
        return MAX_WEATHER_PENALTY;
    }

    //  ФАКТОР СЛОЖНОСТИ

    private static double calculateDifficultyFactor(TrackSection section) {
        double d = section.getDifficulty();
        return switch (section.getType()) {
            case STRAIGHT -> 0.95 + (10 - d) / 200.0;
            case TURN     -> 0.50 + (10 - d) / 20.0;
            case CLIMB    -> 0.60 + (10 - d) / 25.0;
            case DESCENT  -> 0.75 + (10 - d) / 40.0;
        };
    }

    //  ШТРАФ ИЗНОСА

    private static double calculateWearPenalty(CarAssembler car) {
        double avgWear = (car.getEngine().getWear() + car.getChassis().getWear()
                + car.getTransmission().getWear() + car.getSuspension().getWear()
                + car.getTires().getWear() + car.getAerodynamics().getWear()) / 6.0;
        return avgWear / 500.0;
    }

    //  ИЗНОС ЗА КРУГ

    private static void applyLapWear(CarAssembler car, Pilot pilot, double trackDifficulty) {
        double wearFactor = 1.0 + pilot.getAggression() / 200.0;
        wearFactor *= (0.5 + trackDifficulty / 20.0);
        int baseWear = Math.max(1, (int) (2 * wearFactor));

        car.getEngine().increaseWear(baseWear);
        car.getChassis().increaseWear(baseWear);
        car.getTransmission().increaseWear(baseWear);
        car.getSuspension().increaseWear(baseWear);
        car.getAerodynamics().increaseWear(baseWear);
        car.getTires().degrade(1);
    }

    //  ИНЦИДЕНТЫ

    private static String checkForIncident(CarAssembler car, int lap,
                                           Engineer engineer) {
        double reductionFactor = engineer.getIncidentReductionFactor();
        // Проклятый механик даёт отрицательный reductionFactor — увеличивает шанс
        reductionFactor = Math.clamp(reductionFactor,-0.5,0.6);

        Component[] components = {
                car.getEngine(), car.getChassis(), car.getTransmission(),
                car.getSuspension(), car.getTires(), car.getAerodynamics()
        };
        for (Component c : components) {
            if (c.getWear() > 80) {
                double baseChance = (c.getWear() - 80) * 0.015;
                double finalChance = baseChance * (1 - reductionFactor);
                if (ThreadLocalRandom.current().nextDouble() < finalChance) {
                    c.destroy();
                    return "Круг " + lap + ": Отказ " + c.getType();
                }
            }
        }
        return null;
    }

}