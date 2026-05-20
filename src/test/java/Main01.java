package test.java;

import main.java.model.Course;
import main.java.model.Student;
import main.java.service.EnrollmentManager;

public class Main01 {

    public static void main(String[] args) {
        Student student1 = new Student("张三", "S001");
        Student student2 = new Student("李四", "S002");
        Student student3 = new Student("王五", "S003");

        Course course1 = new Course("Java基础", "C001", 2);
        Course course2 = new Course("数据结构", "C002", 2);

        System.out.println("选课结果：");
        printEnrollResult(student1, course1);
        printEnrollResult(student2, course1);
        printEnrollResult(student3, course1);

        printEnrollResult(student1, course2);
        printEnrollResult(student2, course2);
        printEnrollResult(student3, course2);

        System.out.println();
        System.out.println("学生选课信息：");
        EnrollmentManager.printStudentCourses(student1);
        EnrollmentManager.printStudentCourses(student2);
        EnrollmentManager.printStudentCourses(student3);

        System.out.println();
        System.out.println("课程选课信息：");
        EnrollmentManager.printCourseStudents(course1);
        EnrollmentManager.printCourseStudents(course2);
    }

    private static void printEnrollResult(Student student, Course course) {
        boolean enrolled = EnrollmentManager.enroll(student, course);
        System.out.println(student.getName() + " -> " + course.getName() + " : " + (enrolled ? "成功" : "失败（课程已满或已选过）"));
    }
}