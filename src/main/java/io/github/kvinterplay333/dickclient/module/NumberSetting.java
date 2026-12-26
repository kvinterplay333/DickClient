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
    public String getName() { return name; }

    public double getValue() { return value; }
    public double getMinimum() { return minimum; }
    public double getMaximum() { return maximum; }
    public double getStep() { return step; }

    public void setValue(double value) {
        this.value = clamp(value);
    }

    public void setFromSlider(double normalized) {
        double bounded = Math.max(0.0D, Math.min(1.0D, normalized));
        double raw = minimum + (maximum - minimum) * bounded;
        double snapped = minimum + Math.round((raw - minimum) / step) * step;
        setValue(snapped);
    }

    @Override
    public String getDisplayValue() {
        if (Math.abs(value - Math.rint(value)) < 0.000001D) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @Override
    public void adjust(int direction) {
        if (direction != 0) setValue(value + step * Integer.signum(direction));
    }

    private double clamp(double candidate) {
        return Math.max(minimum, Math.min(maximum, candidate));
    }
}
