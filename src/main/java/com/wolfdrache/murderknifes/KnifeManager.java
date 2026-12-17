package com.wolfdrache.murderknifes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wolfdrache.helper.Helper;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

class KnifeManager {
    private final FileManager fileManager;

    private final NamespacedKey knifeKey = new NamespacedKey("murderknifes", "custom_knife");
    
    public final List<Knife> knifes = new ArrayList<>();

    private final Map<Player, KnifePlayer> knifePlayers = new HashMap<>();

    private final Knife defaultKnife = new Knife("§cMesser", Material.IRON_SWORD, -1, -1);

    public KnifeManager(FileManager fileManager) {
        this.fileManager = fileManager;
        this.knifes.add(defaultKnife);
        this.knifes.addAll(fileManager.loadKnifes());
    }

    public void loadKnifePlayer(Player player) {
        KnifePlayer knifePlayer = fileManager.loadKnifePlayer(player, knifes);
        knifePlayers.put(player, knifePlayer);
    }

    public KnifePlayer getKnifePlayer(OfflinePlayer player) {
        if (knifePlayers.containsKey(player)) {
            return knifePlayers.get(player);
        }
        return fileManager.loadKnifePlayer(player, knifes);
    }

    public void saveKnifePlayer(Player player) {
        if (knifePlayers.containsKey(player)) {
            KnifePlayer knifePlayer = knifePlayers.get(player);
            fileManager.saveKnifePlayer(player, knifePlayer);
            knifePlayers.remove(player);
        }
    }

    public ItemStack getKnifeItem(Player player) {
        KnifePlayer knifePlayer = getKnifePlayer(player);
        if (knifePlayer == null) return null;
        Knife knife = knifePlayer.getKnife();
        if (knife == null) knife = defaultKnife;
        return createKnifeItem(knife);
    }

    public ItemStack createKnifeItem(Knife knife) {
        ItemStack item = new ItemStack(knife.material());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Helper.createComponent(knife.name()));
            meta.getPersistentDataContainer().set(knifeKey, PersistentDataType.BYTE, (byte) 1);
            if (meta instanceof Damageable) {
                meta.setUnbreakable(true);
            }
            item.setItemMeta(meta);
        }
        return Helper.hideAttributes(item);
    }

    public boolean isCustomKnife(ItemStack item) {
        if (item == null) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(knifeKey, PersistentDataType.BYTE);
    }
}
