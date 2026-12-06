package dev.hx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class ViewModules {
    private ViewModules() { }

    public static void register(ModuleManager m) {
        m.register(new Fullbright(), new NoBob(), new FovBoost(), new NoWeather(),
            new HealthWarn(), new ArmorWarn(), new PlayerAlert());
    }

    public static final class Fullbright extends Module {
        public Fullbright() { super("Fullbright", Category.WIDOK, "Pełna jasność (efekt widzenia w ciemności tylko po stronie klienta)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.hasEffect(MobEffects.NIGHT_VISION)) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000000, 0, false, false));
            }
        }

        @Override
        protected void onDisable(Minecraft mc) {
            if (mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    public static final class NoBob extends Module {
        private boolean previous = true;

        public NoBob() { super("NoBob", Category.WIDOK, "Wyłącza kołysanie kamery podczas chodzenia."); }

        @Override
        protected void onEnable(Minecraft mc) {
            previous = mc.options.bobView().get();
            mc.options.bobView().set(false);
        }

        @Override
        protected void onDisable(Minecraft mc) { mc.options.bobView().set(previous); }
    }

    public static final class FovBoost extends Module {
        private final Setting.Num fov = num("FOV", 110, 30, 110, 1);
        private int previous = 70;

        public FovBoost() { super("FovBoost", Category.WIDOK, "Ustawia własny FOV."); }

        @Override
        protected void onEnable(Minecraft mc) { previous = mc.options.fov().get(); }

        @Override
        public void onTick(Minecraft mc) { mc.options.fov().set(fov.getInt()); }

        @Override
        protected void onDisable(Minecraft mc) { mc.options.fov().set(previous); }
    }

    public static final class NoWeather extends Module {
        public NoWeather() { super("NoWeather", Category.WIDOK, "Ukrywa deszcz i burze po stronie klienta."); }

        @Override
        public void onTick(Minecraft mc) {
            mc.level.setRainLevel(0.0f);
            mc.level.setThunderLevel(0.0f);
        }
    }

    public static final class HealthWarn extends Module {
        private final Setting.Num health = num("Ostrzegaj poniżej (HP)", 8, 1, 19, 1);
        private int cooldown;

        public HealthWarn() { super("HealthWarn", Category.INFO, "Ostrzeżenie na pasku akcji, gdy zdrowie jest niskie."); }

        @Override
        public void onTick(Minecraft mc) {
            if (cooldown > 0) { cooldown--; return; }
            if (mc.player.getHealth() <= health.get()) {
                Util.actionBar(mc, "§c⚠ Niskie zdrowie: " + String.format(Locale.ROOT, "%.1f", mc.player.getHealth()));
                cooldown = 40;
            }
        }
    }

    public static final class ArmorWarn extends Module {
        private final Setting.Num percent = num("Ostrzegaj poniżej (%)", 15, 1, 90, 1);
        private int cooldown;

        public ArmorWarn() { super("ArmorWarn", Category.INFO, "Ostrzeżenie, gdy wytrzymałość zbroi spadnie poniżej progu."); }

        @Override
        public void onTick(Minecraft mc) {
            if (cooldown > 0) { cooldown--; return; }
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack st = mc.player.getItemBySlot(s);
                if (st.isEmpty() || !st.isDamageableItem()) continue;
                double left = 100.0 * (st.getMaxDamage() - st.getDamageValue()) / st.getMaxDamage();
                if (left < percent.get()) {
                    Util.actionBar(mc, "§e⚠ Zbroja na wyczerpaniu (" + Math.round(left) + "%)");
                    cooldown = 200;
                    return;
                }
            }
        }
    }

    public static final class PlayerAlert extends Module {
        private final Setting.Num range = num("Zasięg", 40, 5, 128, 5);
        private final Set<UUID> inRange = new HashSet<>();

        public PlayerAlert() { super("PlayerAlert", Category.INFO, "Wiadomość na czacie, gdy inny gracz wejdzie w zasięg."); }

        @Override
        public void onTick(Minecraft mc) {
            Set<UUID> now = new HashSet<>();
            for (Player other : mc.level.players()) {
                if (other == mc.player) continue;
                double d = mc.player.distanceTo(other);
                if (d > range.get()) continue;
                now.add(other.getUUID());
                if (!inRange.contains(other.getUUID())) {
                    Util.chat(mc, "§6[HX] Gracz " + other.getName().getString() + " w pobliżu (" + Math.round(d) + " m)");
                }
            }
            inRange.clear();
            inRange.addAll(now);
        }

        @Override
        protected void onDisable(Minecraft mc) { inRange.clear(); }
    }
}
