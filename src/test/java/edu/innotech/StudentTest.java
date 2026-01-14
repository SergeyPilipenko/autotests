package edu.innotech;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StudentTest {

    @Test
    public void testGradesEncapsulation() {
        Student student = new Student("Alice");
        student.addGrade(4);
        student.addGrade(5);

        List<Integer> grades = student.getGrades();

        // Попытка изменить список должна вызвать исключение
        assertThrows(UnsupportedOperationException.class, () -> {
            grades.add(100);
        });

        // Проверяем, что нельзя удалить оценку через полученный список
        assertThrows(UnsupportedOperationException.class, () -> {
            grades.remove(0);
        });

        // Проверяем, что нельзя изменить элемент через полученный список
        assertThrows(UnsupportedOperationException.class, () -> {
            grades.set(1, 2);
        });

        // Убедимся, что внутреннее состояние не изменилось
        assertEquals(2, student.getGrades().size());
        assertTrue(student.getGrades().containsAll(List.of(4, 5)));
    }


    @Test
    public void testGetName() {
        Student student = new Student("Serg");
        assertEquals("Serg", student.getName());
    }

    @Test
    public void testSetName() {
        Student student = new Student("Serg");
        student.setName("Denis");
        assertEquals("Denis", student.getName());
    }

    // Тест исключения при некорректной оценке (меньше 2)
    @Test
    public void testAddInvalidGrade() {
        Student student = new Student("Serg");
        assertThrows(IllegalArgumentException.class, () -> {
            student.addGrade(1);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            student.addGrade(6);
        });
    }

    @Test
    public void testEqualsObjects() {
        Student student1 = new Student("Denis");
        student1.addGrade(4);
        student1.addGrade(5);

        Student student2 = new Student("Denis");
        student2.addGrade(4);
        student2.addGrade(5);

        assertTrue(student1.equals(student2));
        assertTrue(student2.equals(student1));
    }

    @Test
    public void testObjectsNotEquals() {
        Student student1 = new Student("Denis");
        student1.addGrade(4);
        student1.addGrade(5);

        Student student2 = new Student("Petr");
        student2.addGrade(4);
        student2.addGrade(5);

        assertFalse(student1.equals(student2));
        assertFalse(student2.equals(student1));
    }

    @Test
    public void testObjectNotEqualNULL() {
        Student student1 = new Student("Denis");
        student1.addGrade(4);
        student1.addGrade(5);

        assertFalse(student1.equals(null));
    }

    @Test
    public void testObjectSelfEqual() {
        Student student1 = new Student("Denis");
        student1.addGrade(4);
        student1.addGrade(5);

        assertTrue(student1.equals(student1));
    }

    @Test
    public void testHashCodeEqualObjects() {
        Student student1 = new Student("Nina");
        student1.addGrade(5);
        student1.addGrade(4);

        Student student2 = new Student("Nina");
        student2.addGrade(5);
        student2.addGrade(4);

        assertEquals(student1.hashCode(), student2.hashCode());
    }

    @Test
    public void testToString() {
        Student student = new Student("Serg");
        student.addGrade(5);
        String expected = "Student{name=Serg, marks=[5]}";
        assertEquals(expected, student.toString());
    }
}