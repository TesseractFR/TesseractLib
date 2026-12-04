package onl.tesseract.lib.event.equipment.invocable;

import org.bukkit.Material;

public enum ElytraUpgrade {
    SPEED("Vitesse",
            "Augmente la vitesse de vol maximale globale",
            Material.FEATHER),
    PROTECTION("Protection",
            "Ajoute des points d'armure sur les élytras (+0.5 pts par niveau)",
            Material.DIAMOND_CHESTPLATE),
    BOOST_NUMBER("Nombre de Boosts",
            "Augmente le nombre maximal de boosts de vitesse",
            Material.FIREWORK_ROCKET),
    RECOVERY("Rechargement de Boosts",
            "Augmente la vitesse de rechargement des boosts de vitesse",
            Material.CLOCK);

    private final String displayName;
    private final String description;
    private final Material material;

    ElytraUpgrade(String displayName, String description, Material material) {
        this.displayName = displayName;
        this.description = description;
        this.material = material;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Material getMaterial() {
        return material;
    }
}
