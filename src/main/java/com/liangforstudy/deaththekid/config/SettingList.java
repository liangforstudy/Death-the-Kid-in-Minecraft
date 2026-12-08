package com.liangforstudy.deaththekid.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The settings of one config file, in file order. */
public final class SettingList {
    private final List<Setting<?>> settings = new ArrayList<>();

    Setting<Integer> integer(String section, String name, int defaultValue, int min, int max, String comment) {
        return add(new Setting<>(section, name, comment, defaultValue, min, max));
    }

    Setting<Double> decimal(String section, String name, double defaultValue, double min, double max, String comment) {
        return add(new Setting<>(section, name, comment, defaultValue, min, max));
    }

    Setting<Boolean> bool(String section, String name, boolean defaultValue, String comment) {
        return add(new Setting<>(section, name, comment, defaultValue, null, null));
    }

    private <T extends Comparable<T>> Setting<T> add(Setting<T> setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> all() { return Collections.unmodifiableList(settings); }

    public void resetAll() { settings.forEach(Setting::reset); }
}
