package onl.tesseract.lib.equipment;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.event.equipment.invocable.Boussole;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Button;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EquipmentMenu extends Menu {

    private final Player player;
    private final EquipmentService service;

    public EquipmentMenu(Player player, EquipmentService service) {
        this(player, service, null);
    }

    public EquipmentMenu(Player player, EquipmentService service, @Nullable Menu previous) {
        super(MenuSize.Six, "     Équipements invocables", NamedTextColor.BLUE, previous);
        this.player = player;
        this.service = service;
    }

    public Player getPlayer() {
        return player;
    }

    public EquipmentService getService() {
        return service;
    }

    @Override
    public void placeButtons(Player viewer) {
        if (!player.isOnline()) return;

        fill(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name("*").color(NamedTextColor.DARK_GRAY).build());
        addCloseButton();
        if (previous != null)
            addBackButton();

        addButton(49, new Button(
                new ItemBuilder(Material.NAME_TAG).name("Tout désinvoquer", NamedTextColor.GOLD).build(),
                event -> {
                    service.uninvokeAll(this.player);
                    this.open(viewer);
                }));

        Equipment equipment = service.getEquipment(player.getUniqueId());

        placeEquipmentSlotButton(equipment, EquipmentSlot.HEAD, "Emplacement de casque", 13, viewer);
        placeEquipmentSlotButton(equipment, EquipmentSlot.CHEST, "Emplacement de plastron", 22, viewer);
        placeEquipmentSlotButton(equipment, EquipmentSlot.LEGS, "Emplacement de jambières", 31, viewer);
        placeEquipmentSlotButton(equipment, EquipmentSlot.FEET, "Emplacement de bottes", 40, viewer);
        placeEquipmentSlotButton(equipment, EquipmentSlot.HAND, "Emplacement de main principale", 21, viewer);
        placeEquipmentSlotButton(equipment, EquipmentSlot.OFF_HAND, "Emplacement de main secondaire", 23, viewer);

        Boussole boussole = equipment.get(Boussole.class);
        if (boussole != null) {
            addButton(38, new ItemBuilder(boussole.getItem()).enchanted(boussole.isInvoked()).build(),
                    event -> mainHandInvocationMenu(boussole, viewer));
        } else {
            addButton(38, new ItemBuilder(Material.BARRIER).name("Emplacement de boussole", NamedTextColor.RED).build());
        }
    }

    private void placeEquipmentSlotButton(Equipment equipment, EquipmentSlot slotType, String text, int index,
                                          Player viewer) {
        Invocable invocable = equipment.get(slotType);
        ItemStack item = invocable != null
                ? invocable.getItem()
                : new ItemBuilder(Material.STRUCTURE_VOID).name(text, NamedTextColor.DARK_AQUA).build();
        this.addButton(index, item, event -> subMenu(equipment.getAll(slotType), text, viewer));
    }

    public void subMenu(List<Invocable> invocables, String title, Player viewer) {
        Menu subMenu = new Menu(MenuSize.Six, Component.text(title, NamedTextColor.BLUE), this);
        subMenu.open(viewer);
        Invocable invoked = null;
        int index = 0;
        for (Invocable invocable : invocables) {
            subMenu.addButton(index++, invocable.getItem(), event -> invokeHandler(invocable, viewer));
            if (invocable.isInvoked()) invoked = invocable;
        }
        while (index < 45) {
            subMenu.addButton(index, new ItemBuilder(Material.BARRIER).name("*", NamedTextColor.DARK_GRAY).build());
            index++;
        }
        subMenu.fill(
                new int[]{46, 47, 48, 50, 51, 52},
                new ItemBuilder(Material.RED_STAINED_GLASS_PANE).name("*", NamedTextColor.DARK_GRAY).build());

        Invocable invokedFinal = invoked;
        subMenu.addButton(
                49,
                new ItemBuilder(Material.NAME_TAG).name("Désinvoquer cet équipement", NamedTextColor.GOLD).build(),
                event -> {
                    if (invokedFinal != null) {
                        service.uninvoke(player, invokedFinal);
                        open(viewer);
                    }
                });
        subMenu.addBackButton();
        subMenu.addCloseButton();
    }

    public void invokeHandler(Invocable invocable, Player viewer) {
        if (invocable.getSlotType() == EquipmentSlot.HAND) {
            this.mainHandInvocationMenu(invocable, player);
            return;
        }
        // Invoke the item
        if (!invocable.isInvoked()) {
            service.invoke(this.player, invocable.getClass(), null, true);
            this.open(viewer);
        }
    }

    public void mainHandInvocationMenu(Invocable invocable, Player viewer) {
        Menu menu = new Menu(MenuSize.Two, "  Séléction du slot d'invocation", NamedTextColor.DARK_AQUA, this);
        menu.open(player);

        PlayerInventory inv = this.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack item = inv.getItem(i);
            if (item == null) {
                item = new ItemBuilder(Material.LIME_STAINED_GLASS_PANE)
                        .name("Libre", NamedTextColor.GREEN)
                        .lore(new ItemLoreBuilder()
                                .append("Cliquez pour invoquer votre équipement ici", NamedTextColor.GRAY)
                                .get())
                        .build();
            }
            int slot = i;
            menu.addButton(i, item, event -> {
                if (slot == invocable.getHandSlot())
                    service.uninvoke(this.player, invocable);
                else
                    service.invoke(this.player, invocable.getClass(), slot, true);
                mainHandInvocationMenu(invocable, viewer);
            });
        }
        menu.addButton(
                13,
                new ItemBuilder(Material.ACACIA_SIGN)
                        .name(" ")
                        .lore(new ItemLoreBuilder()
                                .append("Séléctionnez un slot pour invoquer votre équipement. L'invocation déplacera "
                                        + "ou désinvoquera l'objet déjà présent sur le slot.", NamedTextColor.GRAY)
                                .get())
                        .build());
        menu.fill(
                new int[]{10, 11, 12, 14, 15, 16},
                new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(Component.text(" ")).build());
        menu.addBackButton();
        menu.addCloseButton();
    }
}
