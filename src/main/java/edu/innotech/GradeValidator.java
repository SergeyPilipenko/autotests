package edu.innotech;

import lombok.SneakyThrows;

public interface GradeValidator {
    @SneakyThrows
    boolean isValid(int grade);
}
