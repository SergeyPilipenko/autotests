package edu.innotech;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Student {
    private String name;
    private List<Integer> grades = new ArrayList<>();
    private final GradeValidator gradeValidator; // ← внедрённая зависимость

    public Student(String name, GradeValidator gradeValidator) {
        this.name = name;
        this.gradeValidator = gradeValidator;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Integer> getGrades() {
        return Collections.unmodifiableList(grades);
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 13 * hash + Objects.hashCode(this.name);
        hash = 13 * hash + Objects.hashCode(this.grades);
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
        return Objects.equals(this.grades, other.grades);
    }

    @Override
    public String toString() {
        return "Student{" + "name=" + name + ", marks=" + grades + '}';
    }

    public void addGrade(int grade) {

        if (!gradeValidator.isValid(grade)) {
            throw new IllegalArgumentException(grade + " is wrong grade");
        }

        grades.add(grade);
    }

//    @SneakyThrows
//    public int raiting() {
//        CloseableHttpClient httpClient = HttpClients.createDefault();
//        HttpGet request = new HttpGet("http://localhost:5352/educ?sum=" + grades.stream().mapToInt(x -> x).sum());
//        CloseableHttpResponse httpResponse = httpClient.execute(request);
//        HttpEntity entity = httpResponse.getEntity();
//        return Integer.parseInt(EntityUtils.toString(entity));
//    }
}
