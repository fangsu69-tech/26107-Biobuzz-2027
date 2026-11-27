package org.firstinspires.ftc.teamcode.subsystems;

import android.annotation.SuppressLint;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.Sorter;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.utils.TelemetryUtils;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.utils.PIDController;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@Configurable
public class DriveSubsystem {
    private DcMotorEx fl, fr, bl, br;
    private GoBildaPinpointDriver odo;
    //private Limelight3A limelight;
    private VoltageSensor batteryVoltageSensor;
    private PIDController headingPID;
    private final ElapsedTime visionTimer = new ElapsedTime();
    private double lastKnownTx = 0;
    private double lastKnownTy = 0;
    /* for limelight that i'm not touching for now
    private double targetHeading = 0;
    private boolean isLocking = false;
    public boolean acceleration = false;

    public double goalAprilTagYPos = 0.5;
    public boolean moveToAprilTag = false;
    */

    // Configuration Constants (Static for @Configurable) aka, no idea, read what it does ig and good luck
    @Sorter(sort = 0) public static boolean FieldOriented = false; // is field oriented enabled
    @Sorter(sort = 1) public static double kP = 0.04, kI = 0.0, kD = 0.0005;  // pid control constants
    @Sorter(sort = 4) public static double ROT_TOLERANCE_DEG = 2; // is pid within the tolerance (no wiggle)
    @Sorter(sort = 5) public static double MIN_ROT_POWER = 0.01; // minimum rotation power to overcome friction
    @Sorter(sort = 6) public static double VISION_TIMEOUT_MS = 150; // how long to keep using last known target

    public void initialize(HardwareMap hwMap) {
        // Motor Setup
        fl = hwMap.get(DcMotorEx.class, "left_front_motor");
        fr = hwMap.get(DcMotorEx.class, "right_front_motor");
        bl = hwMap.get(DcMotorEx.class, "left_back_motor");
        br = hwMap.get(DcMotorEx.class, "right_back_motor");

        fl.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        fr.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        bl.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        br.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);

        fl.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        br.setDirection(DcMotorEx.Direction.REVERSE);
        fl.setDirection(DcMotorEx.Direction.REVERSE);
        bl.setDirection(DcMotorEx.Direction.REVERSE);
        fr.setDirection(DcMotorEx.Direction.REVERSE);
    }
}