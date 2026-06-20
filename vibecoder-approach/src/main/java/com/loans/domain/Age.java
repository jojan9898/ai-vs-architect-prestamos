package com.loans.domain;

public record Age(int value) {
    public Age {
        if (value <= 0)
            throw new IllegalArgumentException("Age must be positive");
        if (value > 150)
            throw new IllegalArgumentException("Age must be realistic");
    }
}
