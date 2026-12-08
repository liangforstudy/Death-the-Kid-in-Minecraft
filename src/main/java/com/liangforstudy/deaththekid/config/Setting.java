package com.liangforstudy.deaththekid.config;

/**
 * One config value. Holds its default until the loader reads the config file and calls
 * {@link #set}, so game logic and unit tests use it without any loader class.
 * T is Integer, Double or Boolean; only numbers have a range.
 */
public final class Setting<T extends Comparable<T>> {
    private final String section;
    private final String name;
    private final String comment;
    private final T defaultValue;
    private final T min;
    private final T max;
    /** Volatile: the loader may reload the file on another thread. */
    private volatile T value;

    Setting(String section, String name, String comment, T defaultValue, T min, T max) {
        this.section = section;
        this.name = name;
        this.comment = comment;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.value = defaultValue;
    }

    public T get() { return value; }

    /** Sets the value, clamped to the range. */
    public void set(T newValue) {
        if (min != null && newValue.compareTo(min) < 0) newValue = min;
        if (max != null && newValue.compareTo(max) > 0) newValue = max;
        value = newValue;
    }

    public void reset() { value = defaultValue; }

    public boolean isDefault() { return value.equals(defaultValue); }

    public String name() { return name; }

    /** {@code section.name}, its place in the file. */
    public String path() { return section + "." + name; }

    public String comment() { return comment; }

    public T defaultValue() { return defaultValue; }

    /** Null for switches, as is {@link #max()}. */
    public T min() { return min; }

    public T max() { return max; }
}
