package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;

public class Shooter {
    public enum Mode {
        IDLE,
        ACTIVE,
        STOPPED
    }

    Follower follower;
    Gamepad gamepad1;

    Transfer transfer;
}
