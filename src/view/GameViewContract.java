package view;

import model.ArsonBulldozer;
import model.Destroyer;
import model.EcoHelicopter;
import model.EcoWarrior;
import model.FirePoint;
import model.ForestTree;
import model.WaterEffect;
import model.WaterProjectile;

import java.util.List;

/**
 * View contract for the gameplay canvas.
 */
public interface GameViewContract {
    void renderGameState(
            List<EcoWarrior> ecoWarriors,
            List<Destroyer> destroyers,
            List<FirePoint> firePoints,
            List<WaterProjectile> projectiles,
            List<ForestTree> forestTrees,
            List<EcoHelicopter> helicopters,
            List<ArsonBulldozer> bulldozers,
            List<WaterEffect> waterEffects,
            int sessionAchievement,
            int sessionDestroyer,
            int sessionFire,
            int totalAchievement,
            int bonusLevel,
            int forestHealthPercent
    );

    void playWaterShotSfx();

    void playExtinguishSfx();

    void playNeutralizeSfx();

    void onGameEnded(boolean isGameOver, int sessionAchievement, int sessionDestroyer, int sessionFire);
}
