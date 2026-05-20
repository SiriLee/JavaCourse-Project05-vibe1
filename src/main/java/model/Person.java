package main.java.model;

public abstract class Person {

    private String name;
    private int age;
    private int energy;
    private int hunger;
    private int mood;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
        this.energy = 80;
        this.hunger = 30;
        this.mood = 70;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = clamp(energy);
    }

    public int getHunger() {
        return hunger;
    }

    public void setHunger(int hunger) {
        this.hunger = clamp(hunger);
    }

    public int getMood() {
        return mood;
    }

    public void setMood(int mood) {
        this.mood = clamp(mood);
    }

    public abstract void work();

    public void eat() {
        setHunger(getHunger() - 30);
        setMood(getMood() + 10);
        setEnergy(getEnergy() + 5);
    }

    public void sleep() {
        setEnergy(getEnergy() + 40);
        setHunger(getHunger() + 5);
        setMood(getMood() + 2);
    }

    public void updateState() {
        setHunger(getHunger() + 5);
        setEnergy(getEnergy() - 3);
        if (getHunger() > 80 || getEnergy() < 20) {
            setMood(getMood() - 2);
        } else {
            setMood(getMood() + 1);
        }
    }

    private int clamp(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > 100) {
            return 100;
        }
        return value;
    }
}