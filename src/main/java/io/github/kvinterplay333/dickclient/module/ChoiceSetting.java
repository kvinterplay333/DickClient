package io.github.kvinterplay333.dickclient.module;

import java.util.List;
import java.util.Objects;

public final class ChoiceSetting implements ModuleSetting {
    private final String name;
    private final List<String> choices;
    private int index;

    public ChoiceSetting(String name, List<String> choices, int initialIndex) {
        this.name = Objects.requireNonNull(name, "name");
        this.choices = List.copyOf(choices);
        if (this.choices.isEmpty()) throw new IllegalArgumentException("A choice setting needs at least one choice");
        this.index = Math.max(0, Math.min(this.choices.size() - 1, initialIndex));
    }

    @Override
    public String getName() { return name; }

    public List<String> getChoices() { return choices; }
    public int getIndex() { return index; }
    public String getValue() { return choices.get(index); }

    public void setIndex(int index) {
        this.index = Math.max(0, Math.min(choices.size() - 1, index));
    }

    public void setFromSlider(double normalized) {
        double bounded = Math.max(0.0D, Math.min(1.0D, normalized));
        setIndex((int) Math.round(bounded * (choices.size() - 1)));
    }

    @Override
    public String getDisplayValue() {
        String value = getValue();
        int separator = value.lastIndexOf(':');
        return separator >= 0 ? value.substring(separator + 1) : value;
    }

    @Override
    public void adjust(int direction) {
        if (direction != 0) setIndex(Math.floorMod(index + Integer.signum(direction), choices.size()));
    }
}
