package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;

public class Taker {
    public enum Mode {
        IN,
        OUT,
        NULL
    }

    public static double INTAKE_POWER = 1.0;
    public static double OUTTAKE_POWER = -1.0;
    public static double NULLTAKE_POWER = 0.001;
    public static double MAX_LERP_DURATION = 0.75; //seconds

    HwMotor taker;
    Mode mode = Mode.NULL;
    Timer timer;

    double startPower;
    Mode startMode;
    double lerpTime;

    public Taker(DcMotorEx t) {
        taker = new HwMotor(t);
        taker.setControlMode(HwMotor.ControlMode.RUN_BUILTIN_CONTROL);
        taker.setEncoderMode(DcMotor.RunMode.RUN_USING_ENCODER);
        taker.setDirection(DcMotorSimple.Direction.REVERSE);
        timer = new Timer();
    }

    public void updateLerp() {
        startPower = taker.getVelocity();
        timer.reset();
        lerpTime = mode == Mode.IN ? getLerpTimeTo(INTAKE_POWER)
                : (mode == Mode.OUT ? getLerpTimeTo(OUTTAKE_POWER)
                   : getLerpTimeTo(NULLTAKE_POWER));
    }
    public void setMode(Mode m) {mode = m;}

    public double getLerpTimeTo(double endPower) {
        double difference = Math.abs(startPower - endPower);
        return difference / MAX_LERP_DURATION * 2;
    }

    public void update() {
        switch (mode) {
            case OUT:
                if (timer.seconds() < lerpTime)
                    taker.lerpPower(startPower, OUTTAKE_POWER, lerpTime);
                else if (timer.seconds() > lerpTime)
                    taker.lerpPower(OUTTAKE_POWER, startPower, lerpTime);
                else if (taker.getPower() == startPower) setMode(startMode);
                break;
            case IN:
                if (timer.seconds() < lerpTime)
                    taker.lerpPower(startPower, INTAKE_POWER, lerpTime);
                break;
            case NULL:
                if (timer.seconds() < lerpTime)
                    taker.lerpPower(startPower, NULLTAKE_POWER, lerpTime);
        }
    }
    public void outtake() {
        if (mode != Mode.OUT) {
            startMode = mode;
            updateLerp();
            setMode(Mode.OUT);
        }
    }
    public void intake() {
        if (mode != Mode.IN) {
            updateLerp();
            setMode(Mode.IN);
        }
    }
    public void nulltake() {
        if (mode != Mode.NULL) {
            updateLerp();
            setMode(Mode.NULL);
        }
    }

    public Mode getMode() {return mode;}
    public HwMotor getMotor() {return taker;}
}
