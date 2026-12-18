package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Blocker {
    private final static double MIN = 0.65;
    private final static double MAX = 0.73;
    private final static double RAISED_POSITION = 1.0;
    private final static double LOWERED_POSITION = 0.0;
    private final HwServo blocker;
    public Command cmdLower;
    public Command cmdRaise;

    public Blocker(Servo b){
        blocker = new HwServo(b);
        blocker.setRange(MIN, MAX);
    }

    public void lower(){blocker.setPosition(LOWERED_POSITION);}
    public void raise(){
        blocker.setPosition(RAISED_POSITION);
    }
    public void toggle() {
        blocker.setPosition(blocker.getPosition() == RAISED_POSITION ? LOWERED_POSITION : RAISED_POSITION);
    }

    public HwServo servo() {return blocker;}

    public void commands(){
        cmdLower = instant(() -> blocker.setPosition(LOWERED_POSITION));
                /*= Command.build()
                .setStart(this::lower)
                .setDone(() -> true)
                .requiring(blocker);*/

        cmdRaise = instant(() -> blocker.setPosition(RAISED_POSITION));
                /*Command.build()
                .setStart(this::raise)
                .setDone(() -> true)
                .requiring(blocker);*/
    }
}
