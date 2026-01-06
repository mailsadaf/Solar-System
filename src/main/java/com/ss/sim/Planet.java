package com.ss.sim;

import javafx.scene.paint.Color;

public class Planet {
    private final String name;
    private final double orbitRadius; // in pixels
    private final double orbitalPeriod; // in days
    private final double size; // radius in pixels
    private final Color color;

    private double angle; // current position in radians

    public Planet(String name, double orbitRadius, double orbitalPeriod, double size, Color color) {
        this.name = name;
        this.orbitRadius = orbitRadius;
        this.orbitalPeriod = orbitalPeriod;
        this.size = size;
        this.color = color;
        this.angle = Math.random() * 2 * Math.PI; // random start
    }

    public void update(double speedMultiplier) {
        angle += 2 * Math.PI / orbitalPeriod * speedMultiplier;
        if (angle > 2 * Math.PI) angle -= 2 * Math.PI;
    }

    public double getX() { return orbitRadius * Math.cos(angle); }
    public double getY() { return orbitRadius * Math.sin(angle); }

    public double getOrbitRadius() { return orbitRadius; }
    public double getSize() { return size; }
    public Color getColor() { return color; }
    public String getName() { return name; }
}
