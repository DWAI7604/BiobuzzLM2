package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Depollinator {
    public enum Mode {
        RAISE,
        LOWER
    }
    private final static double RAISE_POSITION = 1;
    private final static double LOWER_POSITION = 0.04;
    private final static double JIGGLE_TIME = 0.4; //seconds
    private final static double JIGGLE_OFFSET = 0.04;

    Mode mode = Mode.RAISE;

    HwServo depollinator;
    Timer jiggleTimer;

    public Depollinator(Servo d) {
        depollinator = new HwServo(d);
        depollinator.setRange(0.48,0.88);
        jiggleTimer = new Timer();
    }

    public void setMode(Mode m) {
        mode = m;
        switch (mode) {
            case LOWER -> jiggle();
            default -> depollinator.setPosition(RAISE_POSITION);
        }
    }

    private void jiggle() {
        depollinator.setPosition(LOWER_POSITION
                + jiggleTimer.seconds() % JIGGLE_TIME > JIGGLE_TIME / 2
                ? JIGGLE_OFFSET : -JIGGLE_OFFSET);
    }

    public Command cmdRaise;
    public Command cmdLower;
    Runnable raise = () -> setMode(Mode.RAISE);
    Runnable lower = () -> setMode(Mode.LOWER);

    public void commands() {
        cmdRaise = Command.build()
                .setStart(raise)
                .setDone(() -> true)
                .requiring(depollinator);
        cmdLower = Command.build()
                .setStart(lower)
                .setDone(() -> true)
                .requiring(depollinator);
    }
}
