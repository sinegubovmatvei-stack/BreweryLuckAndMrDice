package ru.sinegubov.breweryluck;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BreweryHook {

    private final BreweryLuckAndMrDice plugin;
    private boolean enabled = false;

    public BreweryHook(BreweryLuckAndMrDice plugin) {
        this.plugin = plugin;
        if (Bukkit.getPluginManager().isPluginEnabled("BreweryX")) {
            this.enabled = true;
            plugin.getLogger().info("BreweryX обнаружен! Алкогольное казино подключено.");
        } else {
            plugin.getLogger().warning("BreweryX не найден! Алкогольное казино будет выдавать обычные зелья-заглушки.");
        }
    }

    public ItemStack getRandomBreweryDrink(int amount) {
        int quality = ThreadLocalRandom.current().nextInt(1, 11);

        if (enabled) {
            try {
                Class<?> recipeClass = Class.forName("com.dre.brewery.recipe.BRecipe");
                Method getRecipes = recipeClass.getMethod("getRecipes");
                Collection<?> recipes = (Collection<?>) getRecipes.invoke(null);

                if (recipes != null && !recipes.isEmpty()) {
                    List<?> list = new ArrayList<>(recipes);
                    Object randomRecipe = list.get(ThreadLocalRandom.current().nextInt(list.size()));
                    Method createMethod = recipeClass.getMethod("create", int.class);
                    ItemStack drink = (ItemStack) createMethod.invoke(randomRecipe, quality);
                    if (drink != null) {
                        drink.setAmount(amount);
                        return drink;
                    }
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Не удалось создать напиток через API BreweryX: " + e.getMessage());
            }
        }

        ItemStack fallback = new ItemStack(Material.POTION, amount);
        ItemMeta meta = fallback.getItemMeta();
        meta.setDisplayName("§6Элитный напиток (Качество: " + quality + "/10)");
        fallback.setItemMeta(meta);
        return fallback;
    }
}
