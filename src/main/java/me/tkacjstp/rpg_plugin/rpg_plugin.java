package me.tkacjstp.rpg_plugin;

import org.bukkit.plugin.java.JavaPlugin;

public final class rpg_plugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // 서버에 Citizens 플러그인이 켜져 있는지 체크
        if (getServer().getPluginManager().getPlugin("Citizens") == null) {
            getLogger().severe("Citizens 플러그인을 찾을 수 없습니다! RPG 플러그인을 비활성화합니다.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // 상점 이벤트 리스너 등록
        getServer().getPluginManager().registerEvents(new RPGShopListener(), this);
        getLogger().info("§aRPG 상점 시스템이 성공적으로 활성화되었습니다.");
    }

    @Override
    public void onDisable() {
        getLogger().info("RPG 상점 시스템이 비활성화되었습니다.");
    }
}