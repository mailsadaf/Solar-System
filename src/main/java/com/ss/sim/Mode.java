package com.ss.sim;

public interface Mode {
    void start();
    void stop();
    void togglePause();
    void increaseSpeed();
    void decreaseSpeed();
}
