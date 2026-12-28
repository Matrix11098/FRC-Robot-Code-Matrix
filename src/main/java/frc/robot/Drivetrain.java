package frc.robot;

import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import edu.wpi.first.math.kinematics.SwerveModuleState;

/** Les 4 modules swerve ensemble. */
public class Drivetrain {
  private final SwerveModule[] modules = {
    new SwerveModule("Avant gauche", Constants.FRONT_LEFT_DRIVE_ID, Constants.FRONT_LEFT_TURN_ID),
    new SwerveModule("Avant droit", Constants.FRONT_RIGHT_DRIVE_ID, Constants.FRONT_RIGHT_TURN_ID),
    new SwerveModule("Arriere gauche", Constants.BACK_LEFT_DRIVE_ID, Constants.BACK_LEFT_TURN_ID),
    new SwerveModule("Arriere droit", Constants.BACK_RIGHT_DRIVE_ID, Constants.BACK_RIGHT_TURN_ID)
  };

  // Même ordre que le tableau modules
  private final SwerveDriveKinematics kinematics =
      new SwerveDriveKinematics(
          Constants.FRONT_LEFT, Constants.FRONT_RIGHT, Constants.BACK_LEFT, Constants.BACK_RIGHT);

  /**
   * Déplace le robot. Sans gyroscope, « avant » veut dire l'avant du robot, pas du terrain.
   *
   * @param forward vitesse vers l'avant, en m/s
   * @param left vitesse vers la gauche, en m/s
   * @param rotation vitesse de rotation, en rad/s, positive vers la gauche
   */
  public void drive(double forward, double left, double rotation) {
    ChassisSpeeds speeds =
        ChassisSpeeds.discretize(new ChassisSpeeds(forward, left, rotation), 0.02);
    SwerveModuleState[] states = kinematics.toSwerveModuleStates(speeds);
    // Aucune roue ne dépasse la vitesse maximale
    SwerveDriveKinematics.desaturateWheelSpeeds(states, Constants.MAX_SPEED);

    for (int i = 0; i < modules.length; i++) {
      modules[i].setDesiredState(states[i]);
    }
  }

  /** Mode Test : même angle (degrés) et même tension pour les 4 roues. */
  public void runAll(double angleDegrees, double driveVolts) {
    for (SwerveModule module : modules) {
      module.run(Math.toRadians(angleDegrees), driveVolts);
    }
  }

  public void stop() {
    for (SwerveModule module : modules) {
      module.stop();
    }
  }

  /** À appeler SEULEMENT quand les 4 roues sont droites. */
  public void zeroTurnEncoders() {
    for (SwerveModule module : modules) {
      module.zeroTurnEncoder();
    }
  }

  public void updateDashboard() {
    for (SwerveModule module : modules) {
      module.updateDashboard();
    }
  }
}
