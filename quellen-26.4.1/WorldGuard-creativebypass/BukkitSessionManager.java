package com.sk89q.worldguard.bukkit.session;

import com.sk89q.worldedit.world.World;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.BukkitPlayer;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.bukkit.event.player.ProcessPlayerEvent;
import com.sk89q.worldguard.bukkit.util.Entities;
import com.sk89q.worldguard.session.AbstractSessionManager;
import com.sk89q.worldguard.session.Session;
import java.util.Objects;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class BukkitSessionManager extends AbstractSessionManager implements Runnable, Listener {
   public void resetAllStates() {
      for (Player player : Bukkit.getServer().getOnlinePlayers()) {
         final Runnable task = () -> {
            BukkitPlayer bukkitPlayer = new BukkitPlayer(WorldGuardPlugin.inst(), player);
            Session session = this.getIfPresent(bukkitPlayer);
            if (session != null) {
               session.resetState(bukkitPlayer);
            }
         };
         if (WorldGuardPlugin.inst().isFolia()) {
            player.getScheduler().run(WorldGuardPlugin.inst(), new Consumer() {
               {
                  Objects.requireNonNull(BukkitSessionManager.this);
               }

               @Override
               public void accept(Object ignored) {
                  task.run();
               }
            }, null);
         } else {
            task.run();
         }
      }
   }

   @EventHandler
   public void onPlayerProcess(ProcessPlayerEvent event) {
      LocalPlayer player = WorldGuardPlugin.inst().wrapPlayer(event.getPlayer());
      Session session = this.getIfPresent(player);
      if (session == null) {
         this.get(player);
      } else {
         session.resetState(player);
      }
   }

   @Override
   public void run() {
      for (Player player : Bukkit.getServer().getOnlinePlayers()) {
         final Runnable task = () -> {
            LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
            this.get(localPlayer).tick(localPlayer);
         };
         if (WorldGuardPlugin.inst().isFolia()) {
            player.getScheduler().run(WorldGuardPlugin.inst(), new Consumer() {
               {
                  Objects.requireNonNull(BukkitSessionManager.this);
               }

               @Override
               public void accept(Object ignored) {
                  task.run();
               }
            }, null);
         } else {
            task.run();
         }
      }
   }

   public boolean hasBypass(LocalPlayer player, World world) {
      if (player instanceof BukkitPlayer bukkitPlayer) {
         if (Entities.isNPC(bukkitPlayer.getPlayer()) && WorldGuard.getInstance().getPlatform().getGlobalStateManager().get(world).fakePlayerBuildOverride) {
            return true;
         }

         if (!CreativeBypass.bypassAllowed(bukkitPlayer.getPlayer())) {
            return false;
         }
      }

      return super.hasBypass(player, world);
   }

   public void shutdown() {
      for (Player player : Bukkit.getServer().getOnlinePlayers()) {
         LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
         this.get(localPlayer).uninitialize(localPlayer);
      }
   }
}
