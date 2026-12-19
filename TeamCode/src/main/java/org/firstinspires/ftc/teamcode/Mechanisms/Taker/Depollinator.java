package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Depollinator {
    public enum Mode {
        RAISE,
        LOWER,
        CONTROL
    }
    private final static double RAISE_POSITION = 0.0;
    private final static double LOWER_POSITION = 0.96;
    private final static double JIGGLE_TIME = 0.125; //seconds
    private final static double JIGGLE_OFFSET = 0.04;
    private final static double MIN = 0.04;
    private final static double MAX = 0.49;

    Mode mode = Mode.RAISE;

    HwServo depollinator;
    Timer jiggleTimer;

    public Depollinator(Servo d) {
        depollinator = new HwServo(d);
        depollinator.setRange(MIN,MAX);
        jiggleTimer = new Timer();
        jiggleTimer.reset();
        commands();
        depollinator.setDirection(Servo.Direction.REVERSE);
    }

    public void update() {
        switch (mode) {
            case LOWER -> depollinator.setPosition(LOWER_POSITION);
            case CONTROL -> depollinator.setPosition(depollinator.getPosition());
            case RAISE -> depollinator.setPosition(RAISE_POSITION);
        }
        jiggle();
    }

    public void jiggle() {
        if (mode == Mode.LOWER)
            depollinator.setPosition(LOWER_POSITION + (jiggleTimer.seconds() % JIGGLE_TIME > JIGGLE_TIME / 2? JIGGLE_OFFSET : -JIGGLE_OFFSET));
    }

    public void setMode(Mode m) {mode = m;}
    public void toggle() {
        setMode(mode == Mode.LOWER ? Mode.RAISE : Mode.LOWER);
    }
    public Mode mode() {return mode;}
    public HwServo servo() {return depollinator;}

    public Command cmdRaise;
    public Command cmdLower;
    Runnable raise = () -> setMode(Mode.RAISE);
    Runnable lower = () -> setMode(Mode.LOWER);

    public void commands() {
        cmdRaise = instant(raise);
        cmdLower = instant(lower);
    }
}
