package zovauto.person;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

public abstract class Person implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int salary;
    private boolean cursed;

    public Person(String name, int salary) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.salary = salary;
    }

    public abstract String getRole();

    public String getId()   { return id; }
    public String getName() { return name; }
    public int getSalary()  { return salary; }
    public boolean isCursed(){ return cursed; }

    public void curse()  { this.cursed = true; }
    public void uncurse(){ this.cursed = false; }

    @Override
    public String toString() {
        return String.format("%s %s [зарплата: %s$] %s",
                getRole(), name, salary, cursed ? " [ПРОКЛЯТ]" : "");
    }
}