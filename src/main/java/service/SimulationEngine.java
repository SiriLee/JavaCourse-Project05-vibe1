package main.java.service;

import java.util.ArrayList;
import java.util.List;

import main.java.model.Person;

public class SimulationEngine {

    private final List<Person> people;

    public SimulationEngine() {
        this.people = new ArrayList<>();
    }

    public void addPerson(Person person) {
        if (person != null) {
            people.add(person);
        }
    }

    public void tick() {
        for (Person person : people) {
            boolean sleptThisTick = false;
            person.updateState();

            if (person.getHunger() >= 80 && !person.getHasEatenThisTick()) {
                person.eat();
                person.setHasEatenThisTick(true);
                person.resetConsecutiveSleepCount();
            } else if (person.getEnergy() <= 20) {
                if (person.getConsecutiveSleepCount() < 2) {
                    person.sleep();
                    if (person.getEnergy() > 20) {
                        person.incrementConsecutiveSleepCount();
                        sleptThisTick = true;
                    }
                }
            }

            if (!sleptThisTick) {
                person.resetConsecutiveSleepCount();
            }
        }

        for (Person person : people) {
            person.setHasEatenThisTick(false);
        }
    }

    public void run(int hours) {
        for (int hour = 1; hour <= hours; hour++) {
            tick();
            System.out.println("第" + hour + "小时状态：");
            for (Person person : people) {
                System.out.println(getOccupation(person) + " " + person.getName()
                        + " | energy=" + person.getEnergy()
                        + " | hunger=" + person.getHunger()
                        + " | mood=" + person.getMood());
            }
            System.out.println();
        }
    }

    private String getOccupation(Person person) {
        String simpleName = person.getClass().getSimpleName();
        if ("Student".equals(simpleName)) {
            return "学生";
        }
        if ("Teacher".equals(simpleName)) {
            return "教师";
        }
        return simpleName;
    }
}