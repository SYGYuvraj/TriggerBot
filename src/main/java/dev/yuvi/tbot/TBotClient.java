package dev.yuvi.tbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Client-side TriggerBot port. See PORTING_NOTES.md for behavior that cannot be
 * proven from the original class in isolation. */
public final class TBotClient implements ClientModInitializer {
    private static long nextAttackAt;
    private static long nextShieldAt;
    private static UUID lastAttackedPlayer;
    private static KeyBinding toggleKey;
    private static KeyBinding configKey;

    @Override
    public void onInitializeClient() {
        TBotConfig.get();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tbot.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, KeyBinding.Category.MISC));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.tbot.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                TBotConfig cfg = TBotConfig.get();
                cfg.enabled = !cfg.enabled;
                cfg.save();
                nextAttackAt = 0L;
                if (client.player != null) client.player.sendMessage(Text.literal("TriggerBot " + (cfg.enabled ? "enabled" : "disabled")), true);
            }
            while (configKey.wasPressed()) client.setScreen(new TBotConfigScreen(client.currentScreen));
            tick(client);
        });
    }

    /** Called by the attack mixin too, so Same Player tracks manual attacks. */
    public static void rememberAttacked(Entity entity) {
        if (entity instanceof PlayerEntity player) lastAttackedPlayer = player.getUuid();
    }

    private static void tick(MinecraftClient client) {
        TBotConfig cfg = TBotConfig.get();
        if (!cfg.enabled || client.player == null || client.world == null || client.interactionManager == null) return;
        if (!cfg.workInScreen && client.currentScreen != null) return;
        if (cfg.onLeftClick && GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) return;
        if (!cfg.whileUse && client.options.useKey.isPressed()) return;

        ItemStack main = client.player.getMainHandStack();
        Item item = main.getItem();
        boolean sword = main.isIn(ItemTags.SWORDS);
        boolean axe = item instanceof AxeItem;
        if (!cfg.allItems && !sword && !axe) return;

        HitResult crosshair = client.crosshairTarget;
        if (!(crosshair instanceof EntityHitResult entityHit)) return;
        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity living) || !living.isAlive() || target == client.player) return;
        if (!cfg.allEntities && !(target instanceof PlayerEntity)) return;
        if (cfg.samePlayer && (!(target instanceof PlayerEntity p) || lastAttackedPlayer == null || !lastAttackedPlayer.equals(p.getUuid()))) return;

        if (cfg.checkShield && target instanceof PlayerEntity p && p.isBlocking() && isFacingPlayer(p, client.player)) return;

        // Original description: do not hit while rising; ground or falling is allowed.
        if (cfg.whileAscending && !client.player.isOnGround() && client.player.getVelocity().y > 0.0) return;

        if (sword && cfg.onlyCritSword && !canCrit(client, living)) return;
        if (axe && cfg.onlyCritAxe && !canCrit(client, living)) return;

        long now = System.currentTimeMillis();
        if (now < nextAttackAt) return;

        // Shield timing is kept separate from weapon delay. The original helper
        // drives a synthetic right-click; this port uses the vanilla use action.
        ItemStack offhand = client.player.getOffHandStack();
        if (cfg.useShield && offhand.getItem() instanceof ShieldItem && now >= nextShieldAt && !client.player.isUsingItem()) {
            client.interactionManager.interactItem(client.player, Hand.OFF_HAND);
            nextShieldAt = now + Math.max(1L, Math.round(cfg.shieldTime));
        }

        client.interactionManager.attackEntity(client.player, target);
        rememberAttacked(target);
        if (cfg.swingHand) client.player.swingHand(Hand.MAIN_HAND);

        double min = cfg.allItems || (!sword && !axe) ? cfg.swordDelayMin : sword ? cfg.swordDelayMin : cfg.axeDelayMin;
        double max = cfg.allItems || (!sword && !axe) ? cfg.swordDelayMax : sword ? cfg.swordDelayMax : cfg.axeDelayMax;
        if (max < min) { double swap = min; min = max; max = swap; }
        long delay = Math.round(min == max ? min : ThreadLocalRandom.current().nextDouble(min, Math.nextUp(max)));
        nextAttackAt = now + Math.max(0L, delay);

        // Click Simulation is intentionally not faked with a normal attack-key
        // toggle: the original calls a MouseHandler mixin and runs it async.
        // The exact native-input bridge is documented in PORTING_NOTES.md.
    }

    private static boolean canCrit(MinecraftClient client, LivingEntity target) {
        return client.player != null
                && client.player.getAttackCooldownProgress(0.0f) > 0.9f
                && client.player.fallDistance > 0.5f
                && !client.player.isOnGround()
                && !client.player.isClimbing()
                && !client.player.isTouchingWater()
                && !client.player.hasStatusEffect(StatusEffects.LEVITATION)
                && target != null;
    }

    private static boolean isFacingPlayer(PlayerEntity target, PlayerEntity local) {
        var towardLocal = local.getEntityPos().subtract(target.getEntityPos()).normalize();
        return target.getRotationVec(1.0f).normalize().dotProduct(towardLocal) > 0.0;
    }
}
