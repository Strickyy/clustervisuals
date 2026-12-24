package dev.clustertest;

import dev.cluster.ClickGuiScreen;
import dev.cluster.Module;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.class_437;
import net.minecraft.class_5498;
import org.lwjgl.glfw.GLFW;

/** Turns every module on in a real world and walks through the situations that draw something. */
public class SmokeTest implements FabricClientGameTest {
    private static void step(final ClientGameTestContext context, final String name, final int ticks) {
        System.out.println("[smoke] " + name);
        context.waitTicks(ticks);
    }

    @Override
    public void runTest(final ClientGameTestContext context) {
        context.runOnClient(mc -> {
            mc.field_1690.method_42503().method_41748(2);
            mc.field_1690.method_42524().method_41748(30);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            step(context, "world, modules off", 40);
            for (final Module module : Module.values()) {
                System.out.println("[smoke] enable " + module);
                context.runOnClient(mc -> module.enabled = true);
                context.waitTicks(10);
            }
            world.getServer().runCommand("item replace entity @p armor.head with diamond_helmet");
            world.getServer().runCommand("effect give @p speed 60");
            world.getServer().runCommand("execute at @p run summon zombie ~ ~ ~2 {NoAI:1b}");
            step(context, "first person", 40);
            context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
            step(context, "hit", 20);
            context.runOnClient(mc -> mc.field_1690.method_31043(class_5498.field_26665));
            step(context, "third person", 60);
            world.getServer().runCommand("execute at @p run tp @p ~ ~12 ~");
            step(context, "falling", 60);
            context.runOnClient(mc -> mc.method_1507(new ClickGuiScreen()));
            step(context, "menu", 100);
            context.runOnClient(mc -> mc.method_1507((class_437) null));
            context.getInput().pressKey(GLFW.GLFW_KEY_T);
            step(context, "chat", 40);
            context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
            context.getInput().pressKey(GLFW.GLFW_KEY_E);
            step(context, "inventory", 40);
            context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
            step(context, "done", 20);
        }
    }
}
