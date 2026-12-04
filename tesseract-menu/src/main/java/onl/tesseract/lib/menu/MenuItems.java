package onl.tesseract.lib.menu;

import onl.tesseract.lib.itembuilder.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.function.Supplier;

public enum MenuItems {
    Barrier(() -> new ItemBuilder(Material.BARRIER, " ").build()),
    PreviousPage(() -> new ItemBuilder(Material.PLAYER_HEAD)
            .customHead(InventoryHeadIcons.LEFT_ARROW.getData(), InventoryHeadIcons.LEFT_ARROW.getSignature())
            .name("Précédent")
            .build()),
    NextPage(() -> new ItemBuilder(Material.PLAYER_HEAD)
            .customHead(InventoryHeadIcons.RIGHT_ARROW.getData(), InventoryHeadIcons.RIGHT_ARROW.getSignature())
            .name("Suivant")
            .build()),
    Background(() -> new ItemBuilder(Material.CYAN_STAINED_GLASS_PANE)
            .name(" ")
            .build());

    private final Supplier<ItemStack> supplier;

    MenuItems(Supplier<ItemStack> supplier) {
        this.supplier = supplier;
    }

    public ItemStack get() {
        return supplier.get();
    }
}
