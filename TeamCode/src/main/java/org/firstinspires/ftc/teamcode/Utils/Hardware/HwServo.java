package org.firstinspires.ftc.teamcode.Utils.Hardware;

import com.qualcomm.robotcore.hardware.Servo;

public class HwServo {
    Servo servo;
    double lastPosition = 0.0;
    public HwServo(Servo s) {
        servo = s;}

    public void setRange(double min, double max) {servo.scaleRange(min, max);}
    public void setDirection(Servo.Direction d) {servo.setDirection(d);}
    public void setPosition(double p) {
        if (lastPosition != p) {
            servo.setPosition(p);
        }
    }
    public double getPosition() {
        return lastPosition;
    }
}
