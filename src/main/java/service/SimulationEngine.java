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
                System.out.println(person.getName() + " 饿了，开始吃饭。");
                person.eat();
                person.setHasEatenThisTick(true);
                person.resetConsecutiveSleepCount();
            } else if (person.getEnergy() <= 20) {
                if (person.getConsecutiveSleepCount() < 2) {
                    System.out.println(person.getName() + " 太累了，开始睡觉。");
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
            System.out.println("Hour " + hour + ":");
            tick();
            for (Person person : people) {
                System.out.println(person.getName() + "(" + person.getClass().getSimpleName() + ") - energy:"
                        + person.getEnergy() + " hunger:" + person.getHunger() + " mood:" + person.getMood());
            }
            System.out.println();
        }
    }
}