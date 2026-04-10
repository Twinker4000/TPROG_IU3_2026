package zovauto.race;

import zovauto.auto.utils.SectionType;

import java.io.Serial;
import java.io.Serializable;

public class TrackSection implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private SectionType type;
    private double length;     // метры
    private double difficulty; // 1-10

    public TrackSection(SectionType type, double length, double difficulty) {
        this.type = type;
        this.length = length;
        this.difficulty = Math.max(1, Math.min(10, difficulty));
    }

    public SectionType getType() { return type; }
    public double getLength()    { return length; }
    public double getDifficulty(){ return difficulty; }

    @Override
    public String toString() {
        return String.format("%s %.0fм (сложность: %.1f)", type, length, difficulty);
    }
}