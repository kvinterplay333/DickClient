package io.github.kvinterplay333.dickclient.module;

/**
 * A volatile, in-memory setting exposed by a module.
 * Implementations must not write values to disk.
 */
public interface ModuleSetting {
    String getName();

    String getDisplayValue();

    void adjust(int direction);
}
