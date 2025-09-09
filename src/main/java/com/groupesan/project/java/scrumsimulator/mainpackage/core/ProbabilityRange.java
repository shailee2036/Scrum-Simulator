package com.groupesan.project.java.scrumsimulator.mainpackage.core;

import java.security.SecureRandom;

public final class ProbabilityRange {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final double minValue;
    private final double maxValue;

    public ProbabilityRange(double min, double max) {
        validateRange(min, max);
        this.minValue = min;
        this.maxValue = max;
    }

    private void validateRange(double min, double max) {
        if (min < 0 || max > 100 || min > max) {
            throw new IllegalArgumentException("Invalid range: min must be >= 0, max <= 100, and min <= max");
        }
    }

    public double getMinValue() { return minValue; }
    public double getMaxValue() { return maxValue; }

    public double getRandomValue() {
        return minValue + (SECURE_RANDOM.nextDouble() * (maxValue - minValue));
    }
}