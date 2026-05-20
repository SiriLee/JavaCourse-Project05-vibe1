package main.java.model;

public class Teacher extends Person {

    private String subject;

    public Teacher() {
        this("", 30, "");
    }

    public Teacher(String name, int age, String subject) {
        super(name, age);
        this.subject = subject;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public void work() {
        if (getEnergy() < 5) {
            System.out.println("精力不足，无法工作");
            return;
        }
        System.out.println(getName() + " 正在授课。");
        setEnergy(getEnergy() - 15);
        setHunger(getHunger() + 6);
        setMood(getMood() + 3);
    }
}