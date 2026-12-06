package dev.hx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public final class MovementModules {
    private MovementModules() { }

    public static void register(ModuleManager m) {
        m.register(new AutoSprint(), new AutoWalk(), new Flight(), new Jetpack(), new Speed(), new Strafe(),
            new Bhop(), new Step(), new Spider(), new SlowFall(), new FastFall(), new HighJump(), new AirJump(),
            new Jesus(), new AutoSwim(), new FastLadder(), new AlwaysSneak(), new Twerk(), new Spin(),
            new AutoJump(), new AntiVoid(), new SafeWalk());
    }

    public static final class AutoSprint extends Module {
        public AutoSprint() { super("AutoSprint", Category.RUCH, "Trzyma sprint, gdy idziesz do przodu."); }

        @Override
        public void onTick(Minecraft mc) {
            if (!Util.ready(mc)) return;
            mc.options.keySprint.setDown(mc.options.keyUp.isDown() && !mc.player.isUsingItem());
        }

        @Override
        protected void onDisable(Minecraft mc) { mc.options.keySprint.setDown(false); }
    }

    public static final class AutoWalk extends Module {
        public AutoWalk() { super("AutoWalk", Category.RUCH, "Trzyma klawisz „do przodu” (AFK, długie trasy)."); }

        @Override
        public void onTick(Minecraft mc) { mc.options.keyUp.setDown(true); }

        @Override
        protected void onDisable(Minecraft mc) { mc.options.keyUp.setDown(false); }
    }

    public static final class Flight extends Module {
        private final Setting.Num speed = num("Prędkość", 0.6, 0.1, 3.0, 0.1);

        public Flight() { super("Flight", Category.RUCH, "Latanie: spacja w górę, shift w dół (serwer może kickować)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            double v = speed.get();
            Vec3 h = Util.Move.dir(p, mc.options);
            double y = 0.0;
            if (mc.options.keyJump.isDown()) y += v;
            if (mc.options.keyShift.isDown()) y -= v;
            p.setDeltaMovement(h == null ? 0.0 : h.x * v, y, h == null ? 0.0 : h.z * v);
        }
    }

    public static final class Jetpack extends Module {
        private final Setting.Num power = num("Siła", 0.08, 0.02, 0.3, 0.01);
        private final Setting.Num max = num("Max prędkość w górę", 0.6, 0.2, 1.5, 0.1);

        public Jetpack() { super("Jetpack", Category.RUCH, "Trzymając spację, przyspieszasz w górę."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!mc.options.keyJump.isDown()) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, Math.min(max.get(), d.y + power.get()), d.z);
        }
    }

    public static final class Speed extends Module {
        private final Setting.Num mult = num("Mnożnik", 1.4, 1.0, 4.0, 0.1);

        public Speed() { super("Speed", Category.RUCH, "Zwiększa prędkość chodzenia (bazowo ok. 0.287 bloku/tick)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            Vec3 h = Util.Move.dir(p, mc.options);
            if (h == null) return;
            double sp = 0.2873 * mult.get();
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(h.x * sp, d.y, h.z * sp);
        }
    }

    public static final class Strafe extends Module {
        public Strafe() { super("Strafe", Category.RUCH, "W powietrzu zachowuje pęd i kieruje go zgodnie z klawiszami."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p.onGround()) return;
            Vec3 h = Util.Move.dir(p, mc.options);
            if (h == null) return;
            Vec3 d = p.getDeltaMovement();
            double sp = Math.max(0.2, Math.sqrt(d.x * d.x + d.z * d.z));
            p.setDeltaMovement(h.x * sp, d.y, h.z * sp);
        }
    }

    public static final class Bhop extends Module {
        public Bhop() { super("Bhop", Category.RUCH, "Automatycznie skacze podczas chodzenia."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p.onGround() && Util.Move.moving(mc.options) && !p.isInWater()) p.jumpFromGround();
        }
    }

    public static final class Step extends Module {
        private final Setting.Num height = num("Wysokość", 1.0, 0.6, 2.5, 0.1);

        public Step() { super("Step", Category.RUCH, "Wchodzisz na wyższe bloki bez skakania."); }

        @Override
        public void onTick(Minecraft mc) {
            AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
            if (a != null) a.setBaseValue(height.get());
        }

        @Override
        protected void onDisable(Minecraft mc) {
            if (mc.player == null) return;
            AttributeInstance a = mc.player.getAttribute(Attributes.STEP_HEIGHT);
            if (a != null) a.setBaseValue(0.6);
        }
    }

    public static final class Spider extends Module {
        private final Setting.Num speed = num("Prędkość", 0.2, 0.05, 0.6, 0.05);

        public Spider() { super("Spider", Category.RUCH, "Wspinaczka po ścianach, gdy idziesz w ścianę."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.horizontalCollision || !Util.Move.moving(mc.options)) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, speed.get(), d.z);
        }
    }

    public static final class SlowFall extends Module {
        private final Setting.Num maxFall = num("Maks. prędkość spadania", 0.1, 0.02, 0.5, 0.01);

        public SlowFall() { super("SlowFall", Category.RUCH, "Ogranicza prędkość spadania."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            Vec3 d = p.getDeltaMovement();
            if (!p.onGround() && d.y < -maxFall.get()) p.setDeltaMovement(d.x, -maxFall.get(), d.z);
        }
    }

    public static final class FastFall extends Module {
        private final Setting.Num speed = num("Prędkość spadania", 1.0, 0.3, 3.0, 0.1);

        public FastFall() { super("FastFall", Category.RUCH, "Przyspiesza spadanie."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            Vec3 d = p.getDeltaMovement();
            if (!p.onGround() && d.y < -0.1 && !p.isInWater()) p.setDeltaMovement(d.x, -speed.get(), d.z);
        }
    }

    public static final class HighJump extends Module {
        private final Setting.Num height = num("Siła skoku", 0.7, 0.42, 1.5, 0.05);

        public HighJump() { super("HighJump", Category.RUCH, "Wyższy skok (bazowo 0.42)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.onGround() || !mc.options.keyJump.isDown()) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, height.get(), d.z);
        }
    }

    public static final class AirJump extends Module {
        private final Setting.Num delay = num("Odstęp (ticki)", 10, 3, 40, 1);
        private int cooldown;

        public AirJump() { super("AirJump", Category.RUCH, "Skok w powietrzu po naciśnięciu spacji."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (cooldown > 0) cooldown--;
            if (p.onGround() || cooldown > 0 || !mc.options.keyJump.isDown()) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, 0.42, d.z);
            cooldown = delay.getInt();
        }
    }

    public static final class Jesus extends Module {
        public Jesus() { super("Jesus", Category.RUCH, "Utrzymuje Cię na powierzchni wody (uproszczone)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.isInWater() || mc.options.keyShift.isDown()) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, 0.11, d.z);
        }
    }

    public static final class AutoSwim extends Module {
        private boolean held;

        public AutoSwim() { super("AutoSwim", Category.RUCH, "Sam wynurza Cię w wodzie (trzyma spację)."); }

        @Override
        public void onTick(Minecraft mc) {
            boolean water = mc.player.isInWater();
            if (water) { mc.options.keyJump.setDown(true); held = true; }
            else if (held) { mc.options.keyJump.setDown(false); held = false; }
        }

        @Override
        protected void onDisable(Minecraft mc) {
            if (held) mc.options.keyJump.setDown(false);
            held = false;
        }
    }

    public static final class FastLadder extends Module {
        private final Setting.Num speed = num("Prędkość", 0.3, 0.1, 0.8, 0.05);

        public FastLadder() { super("FastLadder", Category.RUCH, "Szybsza wspinaczka po drabinach i winoroślach."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.onClimbable() || !mc.options.keyUp.isDown()) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, speed.get(), d.z);
        }
    }

    public static final class AlwaysSneak extends Module {
        public AlwaysSneak() { super("AlwaysSneak", Category.RUCH, "Cały czas skradanie."); }

        @Override
        public void onTick(Minecraft mc) { mc.options.keyShift.setDown(true); }

        @Override
        protected void onDisable(Minecraft mc) { mc.options.keyShift.setDown(false); }
    }

    public static final class Twerk extends Module {
        private final Setting.Num interval = num("Odstęp (ticki)", 3, 1, 20, 1);
        private int tick;

        public Twerk() { super("Twerk", Category.RUCH, "Naprzemienne kucanie i wstawanie."); }

        @Override
        public void onTick(Minecraft mc) {
            tick++;
            mc.options.keyShift.setDown((tick / interval.getInt()) % 2 == 0);
        }

        @Override
        protected void onDisable(Minecraft mc) { mc.options.keyShift.setDown(false); }
    }

    public static final class Spin extends Module {
        private final Setting.Num speed = num("Prędkość (st./tick)", 20, 1, 90, 1);

        public Spin() { super("Spin", Category.RUCH, "Kręci Twoją postacią wokół własnej osi."); }

        @Override
        public void onTick(Minecraft mc) { mc.player.setYRot(mc.player.getYRot() + (float) speed.get()); }
    }

    public static final class AutoJump extends Module {
        private boolean held;

        public AutoJump() { super("AutoJump", Category.RUCH, "Skacze za Ciebie, gdy idziesz po ziemi."); }

        @Override
        public void onTick(Minecraft mc) {
            boolean want = mc.player.onGround() && Util.Move.moving(mc.options);
            mc.options.keyJump.setDown(want);
            held = want;
        }

        @Override
        protected void onDisable(Minecraft mc) { if (held) mc.options.keyJump.setDown(false); held = false; }
    }

    public static final class AntiVoid extends Module {
        private final Setting.Num minY = num("Poziom Y ratunku", -60, -64, 0, 1);

        public AntiVoid() { super("AntiVoid", Category.RUCH, "Wyrzuca w górę, gdy spadasz poniżej ustawionego Y."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p.getY() >= minY.get()) return;
            Vec3 d = p.getDeltaMovement();
            p.setDeltaMovement(d.x, 0.8, d.z);
        }
    }

    public static final class SafeWalk extends Module {
        public SafeWalk() { super("SafeWalk", Category.RUCH, "Zatrzymuje Cię przed krawędzią (uproszczone, na ziemi)."); }

        @Override
        public void onTick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (!p.onGround() || mc.options.keyJump.isDown()) return;
            Vec3 d = p.getDeltaMovement();
            double nx = p.getX() + d.x * 3.0, nz = p.getZ() + d.z * 3.0;
            BlockPos below = BlockPos.containing(nx, p.getY() - 0.5, nz);
            if (mc.level.getBlockState(below).isAir()) p.setDeltaMovement(0.0, d.y, 0.0);
        }
    }
}
