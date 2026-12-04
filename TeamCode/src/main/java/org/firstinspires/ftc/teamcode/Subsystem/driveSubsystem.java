package org.firstinspires.ftc.teamcode.Subsystem;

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
    public boolean acceleration = false;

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

        // Pinpoint Setup
        odo = hwMap.get(GoBildaPinpointDriver.class, "pinpoint");
        odo.setOffsets(44, 0, DistanceUnit.MM); // !ADD NEW ROBOT OFFSETS!!!
        odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.REVERSED);
        odo.resetPosAndIMU(); //reset odo pos

        // Battery Voltage Sensor
        batteryVoltageSensor = hwMap.voltageSensor.iterator().next();
    }

    public void updateOdo() {
        odo.update();
        TelemetryUtils.addData("Odo Status", odo.getDeviceStatus()); // send status to telemetry

        Pose2D pos = odo.getPosition(); // get current pos
        TelemetryUtils.addData("Odo x pos", pos.getX(DistanceUnit.MM)); // send positions to telemetry
        TelemetryUtils.addData("Odo y pos", pos.getY(DistanceUnit.MM));
        TelemetryUtils.addData("Odo heading", pos.getHeading(AngleUnit.DEGREES));
    }

    private void applyMotorPower(double y, double x, double rx) {
        double currentVoltage = batteryVoltageSensor.getVoltage();
        // We cap the voltage at 12 to ensure we don't try to "overdrive"
        // when the battery is low, which could cause brownouts.
        double voltageScale = 12.0 / currentVoltage;
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
        double scale = voltageScale / denominator;

        fl.setPower((y + x + rx) * scale);
        fr.setPower((y - x - rx) * scale);
        bl.setPower((y - x + rx) * scale);
        br.setPower((y + x - rx) * scale);
    }
// driving stuff for gamepad, reads the inputs and do the stuff
    public void gamepadDrive(Gamepad controller) {
        // Get raw values and apply deadband/cubing
        double rawX = (Math.abs(controller.left_stick_x) > 0.05) ? controller.left_stick_x : 0;
        double rawY = (Math.abs(controller.left_stick_y) > 0.05) ? -controller.left_stick_y : 0;
        double rawRx = (Math.abs(controller.right_stick_x) > 0.05) ? controller.right_stick_x : 0;
        // Exponential Shaping (Cubing the inputs) to make robot nicer to drive
        // Cubing preserves the negative/positive sign automatically
        double x = Math.pow(rawX, 3);
        double y = Math.pow(rawY, 3);
        double rx = Math.pow(rawRx, 3);
        if (acceleration) {
            x = x/2;
            y = y/2;
        }
        @SuppressLint("DefaultLocale")
        public void logMotorCurrent() {
            double flC = fl.getCurrent(CurrentUnit.AMPS);
            double frC = fr.getCurrent(CurrentUnit.AMPS);
            double blC = bl.getCurrent(CurrentUnit.AMPS);
            double brC = br.getCurrent(CurrentUnit.AMPS);

            double totalCurr = flC + frC + blC + brC;

            // Log individual for debug diagnostics
            TelemetryUtils.debug("FL/FR Amps", String.format("%.1f / %.1f", flC, frC));
            TelemetryUtils.debug("BL/BR Amps", String.format("%.1f / %.1f", blC, brC));
            TelemetryUtils.addData("Total Drive Amps", totalCurr);

            // Check for whole-robot stall (Average)
            if ((totalCurr / 4.0) > 8.0) {
                TelemetryUtils.addData("WARNING", "ROBOT STALL DETECTED");
            }

            // Check for single-motor failure (Individual)
            // If one motor is significantly higher than the average, it's a mechanical bind
            if (flC > 10.0 || frC > 10.0 || blC > 10.0 || brC > 10.0) {
                TelemetryUtils.addData("CRITICAL", "SINGLE MOTOR OVERLOAD");
            }
        }
        public double angleWrap(double degrees) {
            while (degrees > 180) degrees -= 360;
            while (degrees < -180) degrees += 360;
            return degrees;
        }

        public double getHeading() {
            // Get heading from pinpoint odometry in radians
            return odo.getPosition().getHeading(AngleUnit.RADIANS);
        }

        public void resetHeading() {
            odo.resetPosAndIMU(); // Resets pinpoint heading to 0

        }
}