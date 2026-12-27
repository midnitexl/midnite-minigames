package com.sk89q.worldguard.bukkit.session;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public final class CreativeBypass {
   private CreativeBypass() {
   }

   public static boolean bypassAllowed(Player var0) {
      if (!var0.isOnline()) {
         return false;
      } else {
         GameMode var1 = var0.getGameMode();
         return var1 == GameMode.CREATIVE || var1 == GameMode.SPECTATOR;
      }
   }
}
