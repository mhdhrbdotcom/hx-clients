package dev.hx;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HxClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("hx-client");
    public static final ModuleManager MODULES = new ModuleManager();

    /** Komenda dziala w trakcie czatu, wiec GUI otwieramy dopiero w nastepnym ticku. */
    private static volatile boolean openGui;

    @Override
    public void onInitializeClient() {
        CombatModules.register(MODULES);
        MovementModules.register(MODULES);
        PlayerModules.register(MODULES);
        ViewModules.register(MODULES);
        Config.load(MODULES);
        LOGGER.info("HX Client: zaladowano {} modulow", MODULES.all().size());

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openGui) {
                openGui = false;
                mc.setScreen(new ClickGui());
            }
            MODULES.tick(mc);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("hx")
                .executes(ctx -> { openGui = true; return 1; })
                .then(ClientCommandManager.literal("gui").executes(ctx -> { openGui = true; return 1; }))
                .then(ClientCommandManager.literal("list").executes(ctx -> {
                    StringBuilder sb = new StringBuilder("Aktywne: ");
                    for (Module m : MODULES.all()) if (m.enabled()) sb.append(m.name()).append(' ');
                    ctx.getSource().sendFeedback(Component.literal(sb.toString()));
                    return 1;
                }))
                .then(ClientCommandManager.literal("toggle")
                    .then(ClientCommandManager.argument("modul", StringArgumentType.word())
                        .suggests((c, b) -> {
                            MODULES.all().forEach(m -> b.suggest(m.name()));
                            return b.buildFuture();
                        })
                        .executes(ctx -> {
                            String n = StringArgumentType.getString(ctx, "modul");
                            var found = MODULES.find(n);
                            if (found.isEmpty()) {
                                ctx.getSource().sendFeedback(Component.literal("Nie ma modułu: " + n));
                                return 0;
                            }
                            found.get().toggle();
                            ctx.getSource().sendFeedback(Component.literal(
                                found.get().name() + (found.get().enabled() ? " włączony" : " wyłączony")));
                            return 1;
                        })))));
    }
}
