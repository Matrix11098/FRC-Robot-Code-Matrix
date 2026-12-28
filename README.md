# Swerve MK3 sans CANcoder | FRC 11098

## ⚠️ ATTENTION AUX CAN ID

**Vérifie chaque CAN ID dans REV Hardware Client avant de déployer.** Un mauvais ID peut faire bouger le mauvais moteur. Fais le premier essai robot sur cales, roues en l'air.

IDs utilisés par cette branche (`src/main/java/frc/robot/Constants.java`) :

| Module | Traction | Direction |
| --- | --- | --- |
| Avant gauche | 3 | 4 |
| Avant droite | 5 | 6 |
| Arrière gauche | 2 | 1 |
| Arrière droite | 7 | 8 |

**Les IDs ne sont pas les mêmes** dans les branches `swerve-cancoder` et `swerve-test-module`. Les rapports de réduction diffèrent aussi de `swerve-cancoder` : direction 12,8 ici contre 18, traction 8,16 ici contre 5,85. Les IDs de direction sont supposés dans le code et restent à vérifier.

## Avant d'allumer

L'angle des roues vient de l'encodeur interne du moteur de direction, qui repart de 0 à l'allumage. Mets les 4 roues bien droites vers l'avant, engrenages coniques vers la gauche du robot, avant d'allumer.

Les commandes de la manette et du mode Test sont décrites en haut de `src/main/java/frc/robot/Robot.java`.
