package org.firstinspires.ftc.teamcode.subsystem.intakesubsystem;

public class intakeSubsystem {
    private DcMotor intakeMotor;
    private CRServo transferServo1, transferServo2;
    //it's a random number
    public static double intakeSpeed = 0.5;

    public void initialize(com.qualcom.robotcore.hardware.HardrwareMap hwMap){
    intakeMotor = hwMap.get(DcMotor.clas,"intakeMotor")
    intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT)
    intakeMotor   .setDirection(DcMotorEx.Direction.FORWARD)

    transferServo1 = hwMap.get(CRServo.class, "left_transfer_servo")
    transferServo2 = hwMap.get(CRServo.class, "right_transfer_servo")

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
        transferServo1.setPower(1);
        transferServo2.setPower(-1);
    }

    public void retractTransfer(){
        transferServo1.setPower(-1);
        transferServo2.setPower(1);
    }

    public void stopTransfer(){
        transferServo1.setPower(0);
        transferServo2.setPower(0);
    }

}


