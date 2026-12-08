package com.liangforstudy.deaththekid.weapon;

/** A shot that was allowed. {@code recoil} is the camera kick in degrees. */
public record Shot(Trigger trigger, double damage, double range, double spread, double recoil) {}
