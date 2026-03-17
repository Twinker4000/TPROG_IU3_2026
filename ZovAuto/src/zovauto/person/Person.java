package zovauto.person;

import java.util.UUID;

public abstract class Person {
    private String id;
    private String name;
    private int salary;

    public Person(String name, int salary) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.salary = salary;
    }

    public abstract String getRole();

    public String getId()   { return id; }
    public String getName() { return name; }
    public int getSalary()  { return salary; }

    @Override
    public String toString() {
        return getRole() + " " + name + " [зарплата: " + salary + "$]";
    }
}