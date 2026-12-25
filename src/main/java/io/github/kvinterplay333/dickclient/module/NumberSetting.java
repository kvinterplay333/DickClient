package io.github.kvinterplay333.dickclient.module;

import java.util.Locale;

public final class NumberSetting implements ModuleSetting {
    private final String name;
    private final double minimum;
    private final double maximum;
    private final double step;
    private double value;

    public NumberSetting(String name, double value, double minimum, double maximum, double step) {
        if (minimum > maximum || step <= 0.0D) {
            throw new IllegalArgumentException("Invalid number setting bounds or step");
        }
        this.name = name;
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
        this.value = clamp(value);
    }

    @Override
    public String getName() {
        return name;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = clamp(value);
    }

    @Override
    public String getDisplayValue() {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @Override
    public void adjust(int direction) {
        if (direction == 0) {
            return;
        }
        setValue(value + step * Integer.signum(direction));
    }

    private double clamp(double candidate) {
        return Math.max(minimum, Math.min(maximum, candidate));
    }
}
