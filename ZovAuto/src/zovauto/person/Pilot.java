package zovauto.person;

public class Pilot extends Person {
    private double speed;        // прямые участки
    private double cornering;    // повороты
    private double consistency;  // стабильность (меньше разброс)
    private double wetSkill;     // мастерство в дождь
    private double aggression;   // агрессивность (быстрее, но больше износ)
    private double experience;   // общий бонус

    public Pilot(String name, int salary, double speed, double cornering,
                 double consistency, double wetSkill, double aggression, double experience) {
        super(name, salary);
        this.speed = speed;
        this.cornering = cornering;
        this.consistency = consistency;
        this.wetSkill = wetSkill;
        this.aggression = aggression;
        this.experience = experience;
    }

    @Override
    public String getRole() { return "Пилот"; }

    public double getSpeed()       { return speed; }
    public double getCornering()   { return cornering; }
    public double getConsistency() { return consistency; }
    public double getWetSkill()    { return wetSkill; }
    public double getAggression()  { return aggression; }
    public double getExperience()  { return experience; }

    public double getAverageSkill() {
        return (speed + cornering + consistency + wetSkill + experience) / 5.0;
    }

    @Override
    public String toString() {
        String curse = isCursed() ? " [ПРОКЛЯТ]" : "";
        return String.format("%s %s %s| SPD:%.0f COR:%.0f CON:%.0f WET:%.0f AGR:%.0f EXP:%.0f | %d$",
                getRole(), getName(), curse, speed, cornering, consistency, wetSkill, aggression, experience, getSalary());
    }
}