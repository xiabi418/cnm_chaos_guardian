package com.cnm.chaosguardian.mixin;

import com.brandon3055.draconicevolution.entity.guardian.DraconicGuardianEntity;
import com.brandon3055.draconicevolution.entity.guardian.control.IPhase;
import com.brandon3055.draconicevolution.entity.guardian.control.PhaseManager;
import com.brandon3055.draconicevolution.entity.guardian.control.PhaseType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Turns the Chaos Guardian into a harmless floating statue.
 *
 * <p>The guardian's entire brain lives in {@code aiStep()} (SRG {@code m_8107_}): it ticks
 * the current {@link IPhase}, then steers toward {@code phase.getTargetLocation()}. Rather
 * than cancelling {@code aiStep()} outright - which would also freeze the wing animation
 * and the part hitboxes players need to aim at - every tick is pinned to
 * {@link PhaseType#HOVER}. {@code HoverPhase.serverTick()} only ever sets its target
 * location to the guardian's own position, so the steering maths resolves to a zero delta:
 * no flying, no charging, no fireballs, no laser, no shockwave.
 *
 * <p>The {@link PhaseType#DYING} phase is left alone so the guardian can still be killed
 * once its crystals are gone.
 *
 * <p>The three injections below are the attacks that run <em>outside</em> the phase system -
 * wing ramming, head/neck biting and terrain destruction - and are cancelled so the statue
 * cannot hurt anything even if a phase manages to slip through.
 *
 * <p>All targets use {@code remap = false}: this class is injected against the SRG-named
 * universal jar, and Draconic Evolution's own members keep their source names at runtime,
 * so no refmap lookup is involved.
 */
@Mixin(DraconicGuardianEntity.class)
public abstract class DraconicGuardianEntityMixin {

    @Inject(method = "m_8107_", at = @At("HEAD"), remap = false)
    private void cnm$parkInHover(CallbackInfo ci) {
        DraconicGuardianEntity self = (DraconicGuardianEntity) (Object) this;
        if (self.level().isClientSide || self.isRemoved()) {
            return;
        }

        PhaseManager phases = self.getPhaseManager();
        if (phases == null) {
            return;
        }
        IPhase current = phases.getCurrentPhase();
        if (current == null || current.getType() == PhaseType.DYING) {
            return;
        }
        if (current.getType() != PhaseType.HOVER) {
            phases.setPhase(PhaseType.HOVER);
        }
    }

    /** Wing sweep: 15 damage to everything it touches. */
    @Inject(method = "collideWithEntities", at = @At("HEAD"), cancellable = true, remap = false)
    private void cnm$noWingRam(List<Entity> entities, CallbackInfo ci) {
        ci.cancel();
    }

    /** Head and neck bite: 20 damage. */
    @Inject(method = "attackEntitiesInList", at = @At("HEAD"), cancellable = true, remap = false)
    private void cnm$noBite(List<Entity> entities, CallbackInfo ci) {
        ci.cancel();
    }

    /** Terrain carving around the guardian. */
    @Inject(method = "destroyBlocksInAABB", at = @At("HEAD"), cancellable = true, remap = false)
    private void cnm$noTerrainDamage(AABB area, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
