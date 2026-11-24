package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Blocker {
    private final double RAISED_POSITION = 1.0;
    private final double LOWERED_POSITION = 0.001;
    private final HwServo blocker;
    public Command cmdLower;
    public Command cmdRaise;

    public Blocker(HwServo b){
        blocker = b;
        lower();
    }

    public void lower(){blocker.setPosition(LOWERED_POSITION);}
    public void raise(){
        blocker.setPosition(RAISED_POSITION);
    }

    public void commands(){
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
