package edu.innotech;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import java.util.*;

public class Student {
    private Integer id;
    private String name;

    @JsonSetter(nulls = Nulls.SKIP)
    private List<Integer> marks;

    public void setName(String name) {
        this.name = name;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Student(){

    }
    public Student(Integer id, String name, Integer[] grades) {
        this.id = id;
        this.name = name;
        if (grades == null) {
            this.marks = new ArrayList<>();
        } else {
            this.marks = Arrays.asList(grades);
        }
    }

    public String getName() {
        return name;
    }

    public Integer getId() {
        return id;
    }

    public List<Integer> getMarks() {
        return Collections.unmodifiableList(marks);
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 13 * hash + Objects.hashCode(this.name);
        hash = 13 * hash + Objects.hashCode(this.marks);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Student other = (Student) obj;
        if (!Objects.equals(this.name, other.name)) {
            return false;
        }
        return Objects.equals(this.marks, other.marks);
    }

    @Override
    public String toString() {
        return "Student{" + "id:" + id + ", name:" + name + ", marks:" + marks + '}';
    }
}
