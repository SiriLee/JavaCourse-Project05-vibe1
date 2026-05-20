package main.java.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Student extends Person {

    private String studentId;
    private List<Course> courses;

    public Student() {
        this("", 18, "");
    }

    public Student(String name, String studentId) {
        this(name, 18, studentId);
    }

    public Student(String name, int age, String studentId) {
        super(name, age);
        this.studentId = studentId;
        this.courses = new ArrayList<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses == null ? new ArrayList<>() : new ArrayList<>(courses);
    }

    @Override
    public void work() {
        if (getEnergy() < 5) {
            System.out.println("精力不足，无法工作");
            return;
        }
        System.out.println(getName() + " 正在学习。");
        setEnergy(getEnergy() - 10);
        setHunger(getHunger() + 8);
        setMood(getMood() + 5);
    }

    public boolean addCourse(Course course) {
        if (course == null || courses.contains(course)) {
            return false;
        }
        if (!course.addStudentInternal(this)) {
            return false;
        }
        courses.add(course);
        return true;
    }

    boolean addCourseInternal(Course course) {
        if (course == null || courses.contains(course)) {
            return false;
        }
        courses.add(course);
        return true;
    }

    boolean removeCourseInternal(Course course) {
        return courses.remove(course);
    }

    public boolean removeCourse(Course course) {
        if (course == null) {
            return false;
        }

        boolean removedFromStudent = courses.remove(course);
        boolean removedFromCourse = course.removeStudentInternal(this);
        return removedFromStudent || removedFromCourse;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Student)) {
            return false;
        }
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}