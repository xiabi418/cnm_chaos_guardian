package com.cnm.chaosguardian.mixin;

import com.brandon3055.draconicevolution.entity.GuardianCrystalEntity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the guardian crystals on the obsidian pillars breakable by anything.
 *
 * <p>Stock behaviour: {@code hurt()} (SRG {@code m_6469_}) only deals real damage while the
 * crystal is destabilised. When its shield is up, {@code GuardianFightManager.getCrystalDamageModifier}
 * returns {@code 0} for ordinary attacks, and {@code hurt()} responds by playing the
 * shield-charge animation and returning {@code false} - the crystal is effectively immune to
 * everything except the chaotic-damage path.
 *
 * <p>Instead of cancelling {@code hurt()}, this drops the shield to zero and clears the
 * spawn-time invulnerability right before the original method runs. The vanilla body then
 * takes its "shield already gone" branch on its own: it discards the crystal, spawns the
 * explosion and notifies the fight manager with {@code destroyed = true}. All of Draconic
 * Evolution's own death effects are therefore preserved, and any damage source at all -
 * melee, arrow, explosion, magic, even a bare hand - destroys the crystal.
 */
@Mixin(GuardianCrystalEntity.class)
public abstract class GuardianCrystalEntityMixin {

    @Inject(method = "m_6469_", at = @At("HEAD"), remap = false)
    private void cnm$dropShield(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        GuardianCrystalEntity self = (GuardianCrystalEntity) (Object) this;
        if (self.level().isClientSide || self.isRemoved()) {
            return;
        }
        // Crystals spawn invulnerable and are only released once the pillars finish
        // summoning; clear it so the very first hit counts.
        if (self.isInvulnerable()) {
            self.setInvulnerable(false);
        }
        if (self.getShieldPower() > 0.0F) {
            self.setShieldPower(0.0F);
        }
    }
}
