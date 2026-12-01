package org.firstinspires.ftc.teamcode.subsystem.intakesubsystem;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
public class intakeSubsystem {
    private DcMotor intakeMotor, transferMotor;
    private CRServo transferServoPollen, transferServoNectar;
    //it's a random number
    public static double intakeSpeed = 0.5;

    public void initialize(com.qualcom.robotcore.hardware.HardrwareMap hwMap){
        intakeMotor = hwMap.get(DcMotor.clas,"intakeMotor")
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT)
        intakeMotor.setDirection(DcMotorEx.Direction.FORWARD)
        transferMotor = hwMap.get(DcMotor.clas,"transferMotor")
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT)
        transferMotor.setDirection(DcMotorEx.Direction.FORWARD)

        transferServoPollen = hwMap.get(CRServo.class, "PollenServo")
        transferServoNectar = hwMap.get(CRServo.class, "NectarServo")
    }

    public void runIntake(){
        intakeMotor.setPower(intakeSpeed)
    }

    public void retractIntake(){
        intakeMotor.setPower(-intakeSpeed)
    }

    public void stopIntake(){
        intakeMotor.setPower(0);
    }

    public void runTransfer(){
        transferServoPollen.setPower(1);
        transferServoNectar.setPower(1);
        transferMotor.setPower(1);
    }

    public void retractTransfer(){
        transferServoPollen.setPower(-1);
        transferServoNectar.setPower(-1);
        transferMotor.setPower(-1);
    }

    public void stopTransfer(){
        transferServoPollen.setPower(0);
        transferServoNectar.setPower(0);
        transferMotor.setPower(0);
    }
}