package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Turret {
    HwServo turretRight;
    HwServo turretLeft;
    Turret turret;
    private double lastPosition = 0.0;

    private final static double MIN = 0.0;
    private final static double MAX = 1.0;
    public Command cmdIdle;

    public Turret(HwServo tr, HwServo tl){
        turretRight = tr;
        turretLeft = tl;
    }

    public Turret(HardwareMap hardwareMap) {
        turretLeft = new HwServo(hardwareMap.get(Servo.class, "turretLeft"));
        turretRight = new HwServo(hardwareMap.get(Servo.class, "turretRight"));

        turret = new Turret(turretRight, turretLeft);
        turret.setRange(MIN, MAX);

        commands();
    }

    public void setPosition(double p) {
        turretRight.setPosition(p);
        turretLeft.setPosition(p);
        lastPosition = p;
    }

    private final static double MIN_ANGLE = -230;
    private final static double MAX_ANGLE = 230;
    private final double RANGE = Math.abs(MIN_ANGLE) + Math.abs(MAX_ANGLE);

    public double getPositionToAngle(double p) {return (p - 0.5) * RANGE;}
    public double getPosition(){
        return lastPosition;
    }

    public void increment(int i) {
        turretRight.increment(i);
        turretLeft.increment(i);
    }

    public void setRange(double min, double max){
        turretRight.setRange(min, max);
        turretLeft.setRange(min, max);
    }

    public void idle(){
        setPosition(0.5);
    }

    private void commands(){
        cmdIdle = cmdAim(0);
    }

    public Command cmdAim(double a){
        return instant(() -> setAngle(a));
                /*Command.build()
                .setStart(() -> setAngle(a))
                .setDone(() -> true)
                .requiring(turret);*/
    }

    public Servo[] getServos(){return new Servo[] {turretLeft.servo(),turretRight.servo()};}
    double ANGLE = 180;
    public void setAngle(double a){
        a = -a;
        //If it is possible to use the extra 50 degrees
        boolean extendable = Math.abs(a) > 130;
        //If the requested position is closer on the current side
        double diffNorm = Math.abs(a-ANGLE);
        double diffOpp = Math.abs(degOp(a)-ANGLE);
        boolean efficient = diffOpp < diffNorm ;

        if (extendable &&efficient){
            setPosition((degOp(a) - MIN_ANGLE) / (MAX_ANGLE - MIN_ANGLE));
            ANGLE = degOp(a);
        }
        else {
            setPosition((a - MIN_ANGLE) / (MAX_ANGLE - MIN_ANGLE));
            ANGLE = a;
        }
    }

    public double getAngle() {return ANGLE;}

    private double degOp(double a){
        return 360*Math.signum(-a) + a;
    }
}
