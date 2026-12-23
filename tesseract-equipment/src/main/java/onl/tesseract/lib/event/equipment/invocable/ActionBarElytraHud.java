package onl.tesseract.lib.event.equipment.invocable;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Affichage par défaut : une ligne de texte dans la barre d'action.
 */
public class ActionBarElytraHud implements ElytraHud {

    private static final int PERCENT_CONVERSION = 100;
    private static final int MAX_DISPLAYED_BOOSTS = 10;
    private static final int SPEED_DISPLAY_MULTIPLIER = 20;

    @Override
    public void display(@NotNull Player player, @NotNull ElytraHudState state) {
        var comp = Component.text();
        if (state.gliding()) {
            Location location = Objects.requireNonNull(player.getLocation(), "player location");
            comp.append(Component.text("Vitesse: ")).append(Component.text((int) (player.getVelocity().length() * SPEED_DISPLAY_MULTIPLIER), NamedTextColor.AQUA))
                    .append(Component.text(" | ", NamedTextColor.DARK_GRAY)).append(Component.text("Alt: "))
                    .append(Component.text(location.getBlockY(), NamedTextColor.GREEN)).append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("Distance: ")).append(Component.text((int) location.distance(player.getCompassTarget()), NamedTextColor.YELLOW))
                    .append(Component.text(" | ", NamedTextColor.DARK_GRAY));
        }
        comp.append(Component.text("Boosts : ")).append(boostBar(state));
        if (state.isRecharging() && state.fastRecharge()) comp.append(Component.text(" ⏻", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD));
        player.sendActionBar(comp.build());
    }

    private static Component boostBar(ElytraHudState state) {
        var builder = Component.text();
        int visible = Math.min(MAX_DISPLAYED_BOOSTS, state.charges());
        boolean recharging = state.isRecharging();
        int overflow = state.charges() - visible;
        if (overflow > 0) builder.append(Component.text("(+" + overflow + ") ", NamedTextColor.GREEN, TextDecoration.BOLD));
        for (int i = 0; i < visible; i++) builder.append(Component.text("⚡", NamedTextColor.GREEN, TextDecoration.BOLD));
        if (recharging) {
            TextColor color = Util.getGreenRedGradient((int) (Math.clamp(state.rechargeProgress(), 0.0, 1.0) * PERCENT_CONVERSION), 100);
            builder.append(Component.text("⚡", color, TextDecoration.BOLD));
        }
        int remaining = Math.min(state.maxCharges(), MAX_DISPLAYED_BOOSTS) - (visible + (recharging ? 1 : 0));
        for (int i = 0; i < remaining; i++) builder.append(Component.text("⚡", TextColor.color(255, 0, 40), TextDecoration.BOLD));
        return builder.build();
    }
}
