import ecowarrior.model.Achievement;
import ecowarrior.model.GameState;
import ecowarrior.model.RankTier;

public class TestCoupons {
    public static void main(String[] args) {
        Achievement ach = new Achievement("TestPlayer", 0, 0, 0);
        GameState gs = new GameState("TestPlayer", ach);
        System.out.println("[OK] initial: coins=" + gs.getCoins()
                + " waterPower=" + gs.getWaterPowerLevel()
                + " shield=" + gs.getShieldLevel());

        // new player with 0 achievement: level 1 (dasar)
        if (gs.getWaterPowerLevel() != 1 || gs.getShieldLevel() != 1 || gs.getCoins() != 0) {
            System.out.println("[FAIL] initial state");
            System.exit(1);
        }

        // earn coins from kills (enough for both purchases)
        gs.earnCoins(500);
        System.out.println("[OK] coins after earn: " + gs.getCoins());

        // buy water power 1->2 (cost 100), then 2->3 (cost 220)
        if (gs.buyWaterPower(100)) {
            System.out.println("[OK] buy water power (1->2)");
        } else {
            System.out.println("[FAIL] buyWaterPower 100");
            System.exit(1);
        }
        if (gs.getWaterPowerLevel() != 2) { System.out.println("[FAIL] level"); System.exit(1); }

        if (!gs.canBuyWaterPower(220)) { System.out.println("[FAIL] canBuy false"); }
        if (gs.getWaterPowerCost(2) != 220) { System.out.println("[FAIL] cost"); System.exit(1); }

        // forest damage reduction with shield
        double redBefore = gs.getEffectiveForestDamageReduction();
        System.out.println("[OK] shield reduction baseline: " + redBefore);
        // after buying shield 1->2 (cost 100) -> +15%
        if (gs.buyShield(100)) {
            System.out.println("[OK] buy shield (1->2)");
        }
        double redAfter = gs.getEffectiveForestDamageReduction();
        System.out.println("[OK] shield reduction after buy: " + redAfter);
        if (redAfter < 0.15) { System.out.println("[FAIL] shield reduction too low"); System.exit(1); }

        System.out.println("[PASS] coupons logic OK");
    }
}
