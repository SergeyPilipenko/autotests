package edu.innotech;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StudentTest {

    @Mock
    private GradeValidator gradeValidator;

    @Test
    public void testGradesEncapsulation() {
        when(gradeValidator.isValid(4)).thenReturn(true);
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student = new Student("Alice", gradeValidator);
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
        Student student = new Student("Serg", gradeValidator);

        assertEquals("Serg", student.getName());
    }

    @Test
    public void testSetName() {
        Student student = new Student("Serg", gradeValidator);
        student.setName("Denis");

        assertEquals("Denis", student.getName());
    }


    @Test
    public void testEqualsObjects() {
        when(gradeValidator.isValid(4)).thenReturn(true);
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student1 = new Student("Denis", gradeValidator);
        student1.addGrade(4);
        student1.addGrade(5);

        Student student2 = new Student("Denis", gradeValidator);
        student2.addGrade(4);
        student2.addGrade(5);

        assertTrue(student1.equals(student2));
        assertTrue(student2.equals(student1));
    }

    @Test
    public void testObjectsNotEquals() {
        when(gradeValidator.isValid(4)).thenReturn(true);
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student1 = new Student("Denis", gradeValidator);
        student1.addGrade(4);
        student1.addGrade(5);

        Student student2 = new Student("Petr", gradeValidator);
        student2.addGrade(4);
        student2.addGrade(5);

        assertFalse(student1.equals(student2));
        assertFalse(student2.equals(student1));
    }

    @Test
    public void testObjectNotEqualNULL() {
        when(gradeValidator.isValid(4)).thenReturn(true);
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student1 = new Student("Denis", gradeValidator);
        student1.addGrade(4);
        student1.addGrade(5);

        assertFalse(student1.equals(null));
    }

    @Test
    public void testObjectSelfEqual() {
        when(gradeValidator.isValid(4)).thenReturn(true);
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student1 = new Student("Denis", gradeValidator);
        student1.addGrade(4);
        student1.addGrade(5);

        assertTrue(student1.equals(student1));
    }

    @Test
    public void testHashCodeEqualObjects() {
        when(gradeValidator.isValid(4)).thenReturn(true);
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student1 = new Student("Nina", gradeValidator);
        student1.addGrade(5);
        student1.addGrade(4);

        Student student2 = new Student("Nina", gradeValidator);
        student2.addGrade(5);
        student2.addGrade(4);

        assertEquals(student1.hashCode(), student2.hashCode());
    }

    @Test
    public void testToString() {
        when(gradeValidator.isValid(5)).thenReturn(true);

        Student student = new Student("Serg", gradeValidator);
        student.addGrade(5);
        String expected = "Student{name=Serg, marks=[5]}";

        assertEquals(expected, student.toString());
    }

    @Test
    public void testAddValidGrade() {
        when(gradeValidator.isValid(4)).thenReturn(true);

        Student student = new Student("Serg", gradeValidator);
        student.addGrade(4);

        assertEquals(List.of(4), student.getGrades());
        verify(gradeValidator).isValid(4);
    }

    @Test
    public void testAddInvalidGrade() {
        when(gradeValidator.isValid(1)).thenReturn(false);
        Student student = new Student("Serg", gradeValidator);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> student.addGrade(1)
        );

        assertTrue(exception.getMessage().contains("1 is wrong grade"));
        assertTrue(student.getGrades().isEmpty());
        verify(gradeValidator).isValid(1);
    }
}