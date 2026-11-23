package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

public class Blocker {
    private double position;
    private final double raisedPosition;
    private final double loweredPosition;
    private final Servo blocker;
    public Command cmdLower;
    public Command cmdRaise;

    public Blocker(Servo b){
        blocker = b;
        raisedPosition = 1;
        loweredPosition = 1;
        scale(0.21,0.4);
        lower();
    }

    public void lower(){
        setPosition(loweredPosition);

    }

    public void raise(){
        setPosition(raisedPosition);
    }

    public void scale(double l, double u){
        blocker.scaleRange(l,u);
    }

    private void setPosition(double p) {
        if (p != position){
            position = p;
            blocker.setPosition(p);
        }
    }

    private void commands(){
        cmdLower = Command.build()
                .setStart(this::lower)
                .setDone(() -> true)
                .requiring(blocker);

        cmdRaise = Command.build()
                .setStart(this::raise)
                .setDone(() -> true)
                .requiring(blocker);
    }

    //TODO add blocker control/telemetry and make sure every mechanism takes in the gamepad so can control -_-
}
