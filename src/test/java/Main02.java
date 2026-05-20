package test.java;

import main.java.model.Person;
import main.java.model.Student;
import main.java.model.Teacher;
import main.java.service.SimulationEngine;

public class Main02 {

    public static void main(String[] args) {
        Student student = new Student("张三", 20, "S001");
        Teacher teacher = new Teacher("李四", 35, "数学");
        teacher.setEnergy(70);
        teacher.setHunger(40);
        teacher.setMood(60);

        System.out.println("多态演示：");
        Person[] people = {student, teacher};
        for (Person person : people) {
            person.work();
        }

        SimulationEngine engine = new SimulationEngine();
        engine.addPerson(student);
        engine.addPerson(teacher);

        System.out.println();
        System.out.println("模拟开始：");
        engine.run(24);

        System.out.println("模拟结束后的最终状态：");
        printPersonState(student);
        printPersonState(teacher);

        /*
         * 预期输出片段：
         * 多态演示：
         * 张三 正在学习。
         * 李四 正在授课。
         * Hour 1:
         * 张三(Student) - energy:77 hunger:43 mood:76
         * 李四(Teacher) - energy:67 hunger:51 mood:64
         */
    }

    private static void printPersonState(Person person) {
        System.out.println(person.getName() + "(" + person.getClass().getSimpleName() + ") - energy:"
                + person.getEnergy() + " hunger:" + person.getHunger() + " mood:" + person.getMood());
    }
}