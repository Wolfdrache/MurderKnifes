package com.wolfdrache.murderknifes;

import com.wolfdrache.serverapi.ApiService;
import org.bukkit.entity.Player;

class CoinManager {

    public boolean tryBuyKnife(Player player, Knife clickedKnife) {
        if (ApiService.getCoinService().hasEnoughCoins(player, clickedKnife.price())) {
            return ApiService.getCoinService().spentCoins(player, clickedKnife.price());
        }
        return false;
    }
}
