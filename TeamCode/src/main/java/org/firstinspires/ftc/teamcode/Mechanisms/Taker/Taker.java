package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;

public class Taker {
    public enum Mode {
        NULL,
        IN,
        OUT,
        STOPPED
    }

    double targetPower;
    double startPower;
    double startTargetPower;
    double startLerpTime;
    double endLerpTime;
    double OUTTAKE_TIME = 0.75;
    double INTAKE_POWER = 1;
    double NULLTAKE_POWER = -0.0001;
    double OUTTAKE_POWER = -1;

    HwMotor taker;

    Timer timer;
    Mode mode = Mode.NULL;
    Mode startMode = mode;

    public Taker(DcMotorEx t) {
        taker = new HwMotor(t);
        taker.setControlMode(HwMotor.ControlMode.RUN_BUILTIN_CONTROL);
        taker.setEncoderMode(DcMotor.RunMode.RUN_USING_ENCODER);
        taker.setDirection(DcMotorSimple.Direction.REVERSE);
        timer = new Timer();
        timer.reset();
    }

    private double getModePower(Mode m) {
        return m == Mode.IN ? INTAKE_POWER
                : (m == Mode.OUT ? OUTTAKE_POWER
                : (m == Mode.NULL ? NULLTAKE_POWER
                : 0.0));
    }
    public void setMode(Mode m) {mode = m;}

    private void updateLerp(Mode m) {
        startMode = mode;
        startPower = taker.motor().getPower();
        startTargetPower = getModePower(mode);

        setMode(m);

        targetPower = getModePower(mode);
        startLerpTime = Math.abs(startPower - targetPower) / 2.0;
        endLerpTime = Math.abs(targetPower - startTargetPower) / 2.0;
        timer.reset();
    }

    public void update() {
        switch (mode) {
            case IN:
                if (timer.seconds() < startLerpTime)
                    taker.lerpPower(startPower, INTAKE_POWER, startLerpTime);
                break;

            case OUT:
                if (timer.seconds() < startLerpTime)
                    taker.lerpPower(startPower, OUTTAKE_POWER, startLerpTime);
                else if (timer.seconds() >= startLerpTime + OUTTAKE_TIME)
                    taker.lerpPower(OUTTAKE_POWER, startTargetPower, endLerpTime);
                if (timer.seconds() >= startLerpTime + endLerpTime + OUTTAKE_TIME)
                    setMode(startMode);
                break;

            case NULL:
                taker.setPosition(HwMotor.Type.POWER, NULLTAKE_POWER);
                break;

            case STOPPED:
                taker.stop();
                break;
        }
    }

    public void nulltake() {updateLerp(Mode.NULL);}
    public void intake() {updateLerp(Mode.IN);}
    public void outtake() {updateLerp(Mode.OUT);}
    public double getStartPower() {return startPower;}
    public Mode getStartMode() {return startMode;}
    public double getStartLerpTime() {return startLerpTime;}
    public double getEndLerpTime() {return endLerpTime;}
    public double getStartTargetPower() {return startTargetPower;}
    public double getTargetPower() {return targetPower;}

    public Mode getMode() {return mode;}
    public HwMotor getMotor() {return taker;}

    public Command cmdIntake;
    public Command cmdOuttake;
    public Command cmdNulltake;
    public Command cmdStop;
    private void commands(){
        cmdIntake = Command.build()
                .setStart(this::intake)
                .setDone(() -> true)
                .requiring(taker.motor());
        cmdOuttake = Command.build()
                .setStart(this::outtake)
                .setDone(() -> true)
                .requiring(taker.motor());
        cmdNulltake = Command.build()
                .setStart(this::intake)
                .setDone(() -> true)
                .requiring(taker.motor());
        cmdStop = Command.build()
                .setStart(taker::stop)
                .setDone(() -> true)
                .requiring(taker.motor());
    }
}
