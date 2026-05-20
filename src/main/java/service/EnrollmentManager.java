package main.java.service;

import main.java.model.Course;
import main.java.model.Student;

public class EnrollmentManager {

    private EnrollmentManager() {
    }

    public static boolean enroll(Student student, Course course) {
        if (student == null || course == null) {
            return false;
        }

        boolean studentAdded = student.addCourse(course);
        boolean courseAdded = course.addStudent(student);

        return (student.getCourses().contains(course) && course.getStudents().contains(student))
                || studentAdded
                || courseAdded;
    }

    public static boolean drop(Student student, Course course) {
        if (student == null || course == null) {
            return false;
        }

        boolean studentHadCourse = student.getCourses().contains(course);
        boolean courseHadStudent = course.getStudents().contains(student);

        if (!studentHadCourse && !courseHadStudent) {
            return false;
        }

        student.removeCourse(course);
        course.removeStudent(student);

        return !student.getCourses().contains(course) && !course.getStudents().contains(student);
    }

    public static void printStudentCourses(Student student) {
        if (student == null) {
            System.out.println("学生信息为空");
            return;
        }

        System.out.println("学生：" + student.getName() + "（" + student.getStudentId() + "）");
        if (student.getCourses().isEmpty()) {
            System.out.println("  暂无已选课程");
            return;
        }

        for (Course course : student.getCourses()) {
            System.out.println("  - " + course.getName() + " | 课程编号：" + course.getCourseId()
                    + " | 已选人数：" + course.getStudents().size() + "/" + course.getMaxStudents());
        }
    }

    public static void printCourseStudents(Course course) {
        if (course == null) {
            System.out.println("课程信息为空");
            return;
        }

        System.out.println("课程：" + course.getName() + "（" + course.getCourseId() + "）");
        System.out.println("  选课人数：" + course.getStudents().size() + "/" + course.getMaxStudents());
        if (course.getStudents().isEmpty()) {
            System.out.println("  暂无选课学生");
            return;
        }

        for (Student student : course.getStudents()) {
            System.out.println("  - " + student.getName() + " | 学号：" + student.getStudentId());
        }
    }
}