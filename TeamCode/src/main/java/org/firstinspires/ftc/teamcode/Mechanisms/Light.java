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
        OFF,
        SHOOTER_RESPONSE
    }

    double[] colours = {0.278, 0.333, 0.388, 0.444, 0.500, 0.555, 0.611, 0.666, 0.721}; //colours using gobilda scale

    double FULL_COLOUR = 0.1188;
    double ENDGAME_COLOUR = 0.01;
    double MIN = colours[0];
    double MAX = colours[colours.length - 1];
    double RAINBOW_LOOP_TIME = 7.5; //seconds
    double ENDGAME_FLASH_TIME = 0.35; //seconds
    double READY_COLOR = 0.5;
    double UNREADY_COLOR = 0.278;
    public boolean SHOOTER_READY;

    Mode mode = Mode.SHOOTER_RESPONSE;

    HwServo light;
    Timer timer;

    public Light(Servo s) {
        light = new HwServo(s);
        light.setRange(MIN, MAX);

        timer = new Timer();
        timer.reset();

        setMode(Mode.OFF);
    }

    public void update() {
        switch (mode) {
            case SHOOTER_RESPONSE -> light.setPosition(SHOOTER_READY ? READY_COLOR : UNREADY_COLOR);
            case FULL -> light.setPosition(FULL_COLOUR);
            case ENDGAME -> {
                if (timer.seconds() % ENDGAME_FLASH_TIME * 2 < ENDGAME_FLASH_TIME) light.setPosition(ENDGAME_COLOUR);
                else off();
            }
            case AUTO -> {
                    light.setPosition(timer.seconds() < RAINBOW_LOOP_TIME / 2
                            ? (timer.seconds() * 2) / RAINBOW_LOOP_TIME : (RAINBOW_LOOP_TIME - timer.seconds()) / timer.seconds());
                    if (timer.seconds() > RAINBOW_LOOP_TIME) timer.reset();
            }
            case OFF -> off();
        }
    }
    public void off() {light.setPosition(0);}
    public void setColour(double c) {light.setPosition(getGobildaPositionToLightPosition(c));}
    public void setMode(Mode m) {
        mode = m;
        timer.reset();
    }

    public double getColour() {return getGobildaPositionToLightPosition(light.getPosition());}
    public Mode mode() {return mode;}
    public HwServo servo() {return light;}

    private double getGobildaPositionToLightPosition(double p) {return (p - MIN) / (MAX - MIN);}
    private double getLightPositionToGobildaPosition(double p) {return MIN + p * (MAX - MIN);}
}
