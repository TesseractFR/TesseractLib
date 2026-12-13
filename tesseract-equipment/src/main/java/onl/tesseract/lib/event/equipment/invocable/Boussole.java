package onl.tesseract.lib.event.equipment.invocable;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.equipment.BoussoleMenu;
import onl.tesseract.lib.equipment.Equipment;
import onl.tesseract.lib.equipment.EquipmentService;
import onl.tesseract.lib.equipment.Invocable;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import onl.tesseract.lib.chat.ChatFormats;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class Boussole extends Invocable {
    BukkitTask propulsionTask;
    final BoussoleMenu menu;

    public Boussole(@NotNull UUID playerUUID, boolean invoked, int handSlot) {
        super(playerUUID, invoked, handSlot);
        menu = new BoussoleMenu();
    }

    @Override
    protected ItemStack createItem()
    {
        return new ItemBuilder(Material.COMPASS)
                .name("Boussole des voeux", NamedTextColor.BLUE)
                .lore(
                        new ItemLoreBuilder()
                                .newline()
                                .append(quote("Des possibilités incroyables !")).newline()
                                .append(author("F.I.A (Force d'Intervention Ailée)")).newline(2)
                                .append(quote("Un concentré de magie à l'état pur !")).newline()
                                .append(author("Parangon Transport Inc.")).newline(2)
                                .append(quote("À utiliser sans modération !")).newline()
                                .append(author("Flying Whales Corp.")).newline(2)
                                .append(quote("La boussole des voeux me donne tout ce que je veux !")).newline()
                                .append(author("Anonyme")).newline(2)
                                .append(Component.text("Utilisation en main :", NamedTextColor.DARK_GREEN, TextDecoration.UNDERLINED))
                                .append(Component.text(" Clic gauche pour décoller avec les ailes.", NamedTextColor.GREEN))
                                .build()
                )
                .build();
    }

    /**
     * Met en forme la citation d'un témoignage : « citation » en gris, guillemets en gris foncé.
     *
     * @param text citation
     * @return le composant de la citation
     */
    private static Component quote(String text)
    {
        return Component.textOfChildren(
                Component.text("« ", NamedTextColor.DARK_GRAY),
                Component.text(text, NamedTextColor.GRAY),
                Component.text(" »", NamedTextColor.DARK_GRAY));
    }

    /**
     * Met en forme l'auteur d'un témoignage : ~ auteur ~ en cyan foncé, tildes en gris foncé.
     *
     * @param name auteur
     * @return le composant de l'auteur
     */
    private static Component author(String name)
    {
        return Component.textOfChildren(
                Component.text("~ ", NamedTextColor.DARK_GRAY),
                Component.text(name, NamedTextColor.DARK_AQUA),
                Component.text(" ~", NamedTextColor.DARK_GRAY));
    }

    @Override
    public void use(PlayerInteractEvent event)
    {
        Plugin plugin = ServiceContainer.get(TaskScheduler.class).getPlugin();
        Player player = event.getPlayer();
        if (event.getAction() == Action.LEFT_CLICK_AIR)
        {
            EquipmentService equipmentService = ServiceContainer.get(EquipmentService.class);
            Equipment equipment = equipmentService.getEquipment(getPlayerUUID());
            // If the elytra are invoked
            Elytra elytra = equipment.get(Elytra.class);
            if (elytra != null && elytra.isInvoked())
            {
                if (player.isGliding() && player.getLocation().getBlock().getType() != Material.WATER
                        || (propulsionTask != null && !propulsionTask.isCancelled())) return;
                player.sendMessage(ChatFormats.EQUIPMENT.append(Component.text("Décollage dans 3 secondes... Regardez en l'air !")));
                propulsionTask = new BukkitRunnable() {
                    @Override
                    public void run()
                    {
                        if (!player.isOnline())
                            return;
                        if (!elytra.isInvoked()) {
                            player.sendMessage(ChatFormats.EQUIPMENT.append(Component.text("Décollage annulé (ailes désinvoquées).")));
                            propulsionTask = null;
                        } else if (!player.getInventory().getItemInMainHand().equals(getItem())) {
                            player.sendMessage(ChatFormats.EQUIPMENT.append(Component.text("Décollage annulé (boussole pas en main).")));
                            propulsionTask = null;
                        } else {
                            player.setVelocity(player.getLocation().getDirection().multiply(2));
                            new BukkitRunnable() {
                                @Override
                                public void run()
                                {
                                    if (player.isOnline())
                                        player.setGliding(true);
                                    propulsionTask = null;
                                }
                            }.runTaskLater(plugin, 5);
                        }
                    }
                }.runTaskLater(plugin, 20*3);
            }
            else
                player.sendMessage(ChatFormats.EQUIPMENT.append(Component.text("Vous devez être équipé de vos ailes pour décoller avec la boussole.")));
        }
        else
            menu.open(player);
    }

    @Override
    public void useInInventory(InventoryClickEvent event)
    {

    }

    @Override
    public boolean getExcludeOthers() {
        return false;
    }

    @Override
    public @NotNull EquipmentSlot getSlotType() {
        return EquipmentSlot.HAND;
    }

    @Override
    public void onUninvoke(@NotNull Player player, boolean manuelRemoval) {

    }

    @Override
    public void onInvoke(@NotNull Player player, boolean manuelInvocation) {

    }
}
