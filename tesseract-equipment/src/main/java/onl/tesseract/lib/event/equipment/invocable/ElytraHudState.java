package onl.tesseract.lib.event.equipment.invocable;

/**
 * État d'une élytra au moment de l'affichage.
 *
 * @param gliding          vrai si le joueur est en vol
 * @param charges          boosts disponibles
 * @param maxCharges       nombre maximal de boosts au niveau actuel
 * @param rechargeProgress progression du prochain boost, de 0 à 1
 * @param fastRecharge     vrai si la recharge est actuellement accélérée
 */
public record ElytraHudState(boolean gliding, int charges, int maxCharges, double rechargeProgress, boolean fastRecharge) {

    public boolean isRecharging() {
        return charges < maxCharges;
    }
}
