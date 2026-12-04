package onl.tesseract.lib.profile;

import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Storage class for cached player profiles
 */
public class PlayerProfileService {

    private final Map<UUID, PlayerProfile> profileMap = new ConcurrentHashMap<>();

    public PlayerProfile getPlayerSkinProfile(UUID playerUUID) {
        PlayerProfile profile = profileMap.get(playerUUID);
        return profile != null ? profile : preloadPlayerProfile(playerUUID);
    }

    public PlayerProfile createProfile() {
        return Bukkit.createProfile(UUID.randomUUID());
    }

    /**
     * Get the head of a player. May perform a blocking request to complete the profile, be
     * careful to call this method in an async context. The profile will be cached for next retrievals.
     */
    public ItemStack getPlayerHead(UUID uuid) {
        PlayerProfile playerProfile = getPlayerSkinProfile(uuid);
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        item.editMeta(SkullMeta.class, meta -> meta.setPlayerProfile(playerProfile));
        return item;
    }

    private void registerPlayerProfile(UUID uuid, PlayerProfile profile) {
        profileMap.put(uuid, profile);
    }

    /**
     * Loads the player profile to store the skin texture. Will make a blocking request to complete the profile, be
     * careful to call this method in an async context
     */
    public PlayerProfile preloadPlayerProfile(UUID playerUUID) {
        // Get the PlayerProfile in order to store the skin texture to avoid lag later.
        PlayerProfile playerProfile = Bukkit.createProfile(playerUUID);
        playerProfile.complete();
        registerPlayerProfile(playerUUID, playerProfile);
        return playerProfile;
    }
}
