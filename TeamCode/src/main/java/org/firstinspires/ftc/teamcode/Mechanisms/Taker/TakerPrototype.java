package org.firstinspires.ftc.teamcode.Mechanisms.Taker;

import static com.pedropathing.utils.Utils.lerp;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.opencv.core.Mat;

public class TakerPrototype {
    public enum Mode {
        NULL,
        IN,
        OUT
    }
    double takerPower;
    double targetPower;
    double startPower;
    Mode startMode;
    double startTargetPower;
    double startLerpTime;
    double endLerpTime;
    double MAX_LERP_TIME = 0.75;
    double OUTTAKE_TIME = 0.0;
    double INTAKE_POWER = 1;
    double NULLTAKE_POWER = -0.0001;
    double OUTTAKE_POWER = -1;

    Gamepad gamepad1;
    HwMotor taker;

    Timer timer;
    Mode mode = Mode.NULL;

    public TakerPrototype(HardwareMap hardwareMap, Gamepad gamepad1) {
        taker = new HwMotor(hardwareMap.get(DcMotorEx.class, "taker"));
        timer = new Timer();
        timer.reset();
    }

    private double getModePower(Mode m) {
        return m == Mode.IN ? INTAKE_POWER
                : (m == Mode.OUT ? OUTTAKE_POWER
                   : NULLTAKE_POWER);
    }
    public void setMode(Mode m) {mode = m;}
    
    private void updateLerp(Mode m) {
        startMode = mode;
        startPower = taker.getPower();
        setMode(m);
        targetPower = getModePower(Mode.NULL);
        startTargetPower = getModePower(startMode);
        startLerpTime = Math.abs(startPower - targetPower) / 2.0;
        endLerpTime = Math.abs(targetPower - startTargetPower) / 2.0;

        switch (mode) {
            case IN:
                    timer.reset();
                break;

            case OUT:
                timer.reset();
        }
    }

    public void update() {
        switch (mode) {
            case IN:
                if (timer.seconds() < startLerpTime)
                    taker.lerpPower(startPower, targetPower, startLerpTime);
                break;

            case OUT:
                if (timer.seconds() < startLerpTime)
                    taker.lerpPower(startPower, targetPower, startLerpTime);
                else if (timer.seconds() >= startLerpTime + OUTTAKE_TIME)
                    taker.lerpPower(targetPower, startTargetPower, endLerpTime);
                else if (timer.seconds() >= MAX_LERP_TIME + OUTTAKE_TIME)
                    mode = startMode;
                break;

            default:
                taker.setPosition(HwMotor.Type.POWER, NULLTAKE_POWER);
        }

    }
    public void nulltake() {
        updateLerp(Mode.NULL);
    }
    public void intake() {
        updateLerp(Mode.IN);
    }
    public void outtake() {
        updateLerp(Mode.OUT);
    }
}
