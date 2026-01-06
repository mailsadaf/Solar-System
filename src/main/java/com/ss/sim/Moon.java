package com.ss.sim;

import javafx.scene.paint.Color;

public class Moon {
    private final Planet parent;
    private final double orbitRadius;
    private final double orbitalPeriod;
    private final double size;
    private final Color color;

    private double angle;

    public Moon(Planet parent, double orbitRadius, double orbitalPeriod, double size, Color color) {
        this.parent = parent;
        this.orbitRadius = orbitRadius;
        this.orbitalPeriod = orbitalPeriod;
        this.size = size;
        this.color = color;
        this.angle = Math.random() * 2 * Math.PI;
    }

    public void update(double speedMultiplier) {
        angle += 2 * Math.PI / orbitalPeriod * speedMultiplier;
        if (angle > 2 * Math.PI) angle -= 2 * Math.PI;
    }

    public double getX() { return orbitRadius * Math.cos(angle); }
    public double getY() { return orbitRadius * Math.sin(angle); }

    public double getSize() { return size; }
    public Color getColor() { return color; }
    public Planet getParent() { return parent; }
    public double getOrbitRadius() {
        return orbitRadius;
    }
}
