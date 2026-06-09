package me.tkacjstp.rpg_plugin;

import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;

public class RPGShopListener implements Listener {

    private final String PAGE_1_TITLE = "§8[상점] 무기 상인 - 구매 페이지";
    private final String PAGE_2_TITLE = "§8[상점] 무기 상인 - 판매 페이지";

    // 💡 [쿨다운 시스템] 유저별로 마지막 상점 클릭 시간을 저장할 맵 (안드로이드의 클릭 디바운스와 유사)
    // Key: 플레이어의 UUID, Value: 마지막 클릭 시간(밀리초 밀리세컨드)
    private final HashMap<UUID, Long> clickCooldown = new HashMap<>();
    private final long COOLDOWN_TIME = 500; // 쿨다운 시간: 0.5초 (500ms)

    @EventHandler
    public void onNPCClick(NPCRightClickEvent event) {
        NPC npc = event.getNPC();
        Player player = event.getClicker();

        if (npc.getName().equalsIgnoreCase("무기 상인")) {
            openShopPage1(player);
        }
    }

    private ItemStack createBackgroundPane() {
        ItemStack pane = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            pane.setItemMeta(meta);
        }
        return pane;
    }

    private void drawBorder(Inventory shop) {
        ItemStack pane = createBackgroundPane();
        for (int i = 0; i < 9; i++) {
            shop.setItem(i, pane);
            shop.setItem(45 + i, pane);
        }
        for (int i = 1; i < 5; i++) {
            shop.setItem(i * 9, pane);
            shop.setItem(i * 9 + 8, pane);
        }
    }

    private void placeCommonButtons(Inventory shop) {
        ItemStack closeButton = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeButton.getItemMeta();
        if (closeMeta != null) {
            closeMeta.setDisplayName("§c[ 상점 닫기 ]");
            closeMeta.setLore(Arrays.asList("§7클릭하면 상점 창을 닫습니다."));
            closeButton.setItemMeta(closeMeta);
        }
        shop.setItem(49, closeButton);
    }

    // [1페이지 상점] - 구매 전용
    private void openShopPage1(Player player) {
        Inventory shop = Bukkit.createInventory(null, 54, PAGE_1_TITLE);
        drawBorder(shop);
        placeCommonButtons(shop);

        // 전사의 검 (10번 슬롯)
        ItemStack ironSword = new ItemStack(Material.IRON_SWORD);
        ItemMeta meta1 = ironSword.getItemMeta();
        if (meta1 != null) {
            meta1.setDisplayName("§e전사의 검");
            meta1.setLore(Arrays.asList("§7기본적인 철제 검입니다.", "§f공격력: §c+10", "", "§a가격: §2에메랄드 10개"));
            ironSword.setItemMeta(meta1);
        }
        shop.setItem(10, ironSword);

        // 전사의 도끼 (11번 슬롯)
        ItemStack ironAxe = new ItemStack(Material.IRON_AXE);
        ItemMeta meta2 = ironAxe.getItemMeta();
        if (meta2 != null) {
            meta2.setDisplayName("§6전사의 도끼");
            meta2.setLore(Arrays.asList("§7묵직한 강철 도끼입니다.", "§f공격력: §c+18", "", "§a가격: §2에메랄드 20개"));
            ironAxe.setItemMeta(meta2);
        }
        shop.setItem(11, ironAxe);

        // 다음 페이지 버튼
        ItemStack nextButton = new ItemStack(Material.PAPER);
        ItemMeta nextMeta = nextButton.getItemMeta();
        if (nextMeta != null) {
            nextMeta.setDisplayName("§a[ 판매 페이지로 이동 ▶ ]");
            nextMeta.setLore(Arrays.asList("§7클릭하면 아이템 판매 페이지로 이동합니다."));
            nextButton.setItemMeta(nextMeta);
        }
        shop.setItem(53, nextButton);

        player.openInventory(shop);
    }

    // [2페이지 상점] - 판매 전용
    private void openShopPage2(Player player) {
        Inventory shop = Bukkit.createInventory(null, 54, PAGE_2_TITLE);
        drawBorder(shop);
        placeCommonButtons(shop);

        // 흙 판매 (10번 슬롯)
        ItemStack dirtSale = new ItemStack(Material.DIRT);
        ItemMeta meta3 = dirtSale.getItemMeta();
        if (meta3 != null) {
            meta3.setDisplayName("§a[판매] 흙 5개");
            meta3.setLore(Arrays.asList("§7인벤토리의 흙을 정돈합니다.", "", "§e조건: §f흙 5개 보유", "§a보상: §2에메랄드 1개"));
            dirtSale.setItemMeta(meta3);
        }
        shop.setItem(10, dirtSale);

        // 이전 페이지 버튼
        ItemStack prevButton = new ItemStack(Material.PAPER);
        ItemMeta prevMeta = prevButton.getItemMeta();
        if (prevMeta != null) {
            prevMeta.setDisplayName("§c[ ◀ 구매 페이지로 이동 ]");
            prevMeta.setLore(Arrays.asList("§7클릭하면 무기 구매 페이지로 돌아갑니다."));
            prevButton.setItemMeta(prevMeta);
        }
        shop.setItem(45, prevButton);

        player.openInventory(shop);
    }

    @EventHandler
    public void onShopClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (!title.equals(PAGE_1_TITLE) && !title.equals(PAGE_2_TITLE)) return;

        event.setCancelled(true); // 아이템 훔치기 방지

        if (!(event.getWhoClicked() instanceof Player)) return;
        if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem.getItemMeta() == null) return;
        String displayName = clickedItem.getItemMeta().getDisplayName();

        if (displayName.equals(" ")) return; // 유리판 무시

        // 상점 닫기 버튼 (닫기 버튼은 연타해도 상관없으므로 쿨다운 전에 처리)
        if (displayName.equals("§c[ 상점 닫기 ]")) {
            player.closeInventory();
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 1.0f, 1.0f);
            return;
        }

        // 🛑 [내부 쿨다운 핵심 로직 발동]
        UUID uuid = player.getUniqueId();
        long currentTime = System.currentTimeMillis(); // 현재 시간 계산

        if (clickCooldown.containsKey(uuid)) {
            long lastClickTime = clickCooldown.get(uuid);
            // 현재시간 - 마지막클릭시간이 500ms(0.5초)보다 작으면 클릭을 무시합니다.
            if (currentTime - lastClickTime < COOLDOWN_TIME) {
                return;
            }
        }
        // 쿨다운 통과했으니 현재 클릭 시간을 최신화
        clickCooldown.put(uuid, currentTime);


        // 페이지 전환 로직
        if (displayName.equals("§a[ 판매 페이지로 이동 ▶ ]")) {
            openShopPage2(player);
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.0f);
            return;
        }
        if (displayName.equals("§c[ ◀ 구매 페이지로 이동 ]")) {
            openShopPage1(player);
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.0f);
            return;
        }

        // ⚔️ 전사의 검 구매
        if (displayName.equals("§e전사의 검")) {
            if (hasEnoughItems(player, Material.EMERALD, 10)) {
                takeItems(player, Material.EMERALD, 10);

                ItemStack reward = new ItemStack(Material.IRON_SWORD);
                ItemMeta rMeta = reward.getItemMeta();
                if (rMeta != null) {
                    rMeta.setDisplayName("§e전사의 검");
                    rMeta.setLore(Arrays.asList("§7기본적인 철제 검입니다.", "§f공격력: §c+10"));
                    reward.setItemMeta(rMeta);
                }
                player.getInventory().addItem(reward);
                player.sendMessage("§a[상점] 전사의 검 구매가 완료되었습니다!");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            } else {
                player.sendMessage("§c[상점] 에메랄드가 부족합니다! (필요 수량: 10개)");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }

        // 🪓 전사의 도끼 구매
        if (displayName.equals("§6전사의 도끼")) {
            if (hasEnoughItems(player, Material.EMERALD, 20)) {
                takeItems(player, Material.EMERALD, 20);

                ItemStack reward = new ItemStack(Material.IRON_AXE);
                ItemMeta rMeta = reward.getItemMeta();
                if (rMeta != null) {
                    rMeta.setDisplayName("§6전사의 도끼");
                    rMeta.setLore(Arrays.asList("§7묵직한 강철 도끼입니다.", "§f공격력: §c+18"));
                    reward.setItemMeta(rMeta);
                }
                player.getInventory().addItem(reward);
                player.sendMessage("§a[상점] 전사의 도끼 구매가 완료되었습니다!");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            } else {
                player.sendMessage("§c[상점] 에메랄드가 부족합니다! (필요 수량: 20개)");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }

        // 🟫 흙 판매 시스템
        if (displayName.equals("§a[판매] 흙 5개 처분")) {
            if (hasEnoughItems(player, Material.DIRT, 5)) {
                takeItems(player, Material.DIRT, 5);

                ItemStack rewardEmerald = new ItemStack(Material.EMERALD, 1);
                player.getInventory().addItem(rewardEmerald);

                player.sendMessage("§e[상점] 흙 5개를 판매하고 에메랄드 1개를 얻었습니다!");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            } else {
                player.sendMessage("§c[상점] 인벤토리에 흙이 부족합니다! (필요 수량: 5개)");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }
    }

    private boolean hasEnoughItems(Player player, Material material, int amount) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) {
                count += item.getAmount();
            }
        }
        return count >= amount;
    }

    private void takeItems(Player player, Material material, int amount) {
        int left = amount;
        ItemStack[] contents = player.getInventory().getContents();

        for (int i = 0; i < contents.length; i++) {
            ItemStack item = contents[i];
            if (item != null && item.getType() == material) {
                if (item.getAmount() > left) {
                    item.setAmount(item.getAmount() - left);
                    break;
                } else {
                    left -= item.getAmount();
                    contents[i] = null;
                }
            }
            if (left <= 0) break;
        }
        player.getInventory().setContents(contents);
    }
}