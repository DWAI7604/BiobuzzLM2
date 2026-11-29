package org.firstinspires.ftc.teamcode.Mechanisms;

import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

import com.pedropathing.utils.Timer;

public class Light {
    public enum Mode {
        AUTO,
        FULL,
        ENDGAME,
        JOYSTICK,
        OFF
    }

    private final static double FULL_COLOUR = 0.388; //colours using gobilda scale
    private final static double ENDGAME_COLOUR = 0.277;
    private final static double MIN = 0.277;
    private final static double MAX = 0.722;
    private final static double RAINBOW_LOOP_TIME = 5.0; //seconds
    Mode mode = Mode.OFF;

    HwServo light;
    Timer timer;

    public Light(Servo s) {
        light = new HwServo(s);
        light.setRange(MIN, MAX);
        setMode(Mode.OFF);

        timer = new Timer();
        timer.reset();
    }

    public void update() {
        switch (mode) {
            case FULL -> setColour(FULL_COLOUR);
            case ENDGAME -> {
                if (timer.seconds() % 2 < 1) setColour(ENDGAME_COLOUR);
                else off();
            }
            case AUTO -> setColour((timer.seconds() % RAINBOW_LOOP_TIME) / RAINBOW_LOOP_TIME);
            case OFF -> off();
        }
    }
    public void off() {light.setPosition(0);}
    public void setColour(double c) {light.setPosition(getGobildaPositionToLightPosition(c));}
    public void setMode(Mode m) {mode = m;}
    public Mode mode() {return mode;}

    private double getGobildaPositionToLightPosition(double p) {return (p - MIN) / (MAX - MIN);}
}
