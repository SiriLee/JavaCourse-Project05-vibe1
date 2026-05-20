package main.java.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Course {

    private String name;
    private String courseId;
    private int maxStudents;
    private List<Student> students;

    public Course() {
        this.students = new ArrayList<>();
    }

    public Course(String name, String courseId, int maxStudents) {
        this.name = name;
        this.courseId = courseId;
        this.maxStudents = maxStudents;
        this.students = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public int getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(int maxStudents) {
        this.maxStudents = maxStudents;
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public void setStudents(List<Student> students) {
        this.students = students == null ? new ArrayList<>() : new ArrayList<>(students);
    }

    public boolean addStudent(Student student) {
        if (student == null || students.contains(student)) {
            return false;
        }
        if (isFull()) {
            return false;
        }
        if (!student.addCourseInternal(this)) {
            return false;
        }
        students.add(student);
        return true;
    }

    boolean addStudentInternal(Student student) {
        if (student == null || students.contains(student) || isFull()) {
            return false;
        }
        students.add(student);
        return true;
    }

    boolean removeStudentInternal(Student student) {
        return students.remove(student);
    }

    public boolean removeStudent(Student student) {
        if (student == null) {
            return false;
        }

        boolean removedFromCourse = students.remove(student);
        boolean removedFromStudent = student.removeCourseInternal(this);
        return removedFromCourse || removedFromStudent;
    }

    public boolean isFull() {
        return students.size() >= maxStudents;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Course)) {
            return false;
        }
        Course course = (Course) o;
        return Objects.equals(courseId, course.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}