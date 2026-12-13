package com.cnm.chaosguardian;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * CNM Chaos Guardian.
 *
 * <p>Two independent tweaks, both applied through mixins declared in
 * {@code cnm_chaos_guardian.mixins.json}:
 *
 * <ol>
 *   <li>{@code DraconicGuardianEntity} can no longer move, fly, ram, bite or run any
 *       of its attack phases - it just hovers where it spawned.</li>
 *   <li>{@code GuardianCrystalEntity} (the crystals sitting on the obsidian pillars)
 *       can be destroyed by any damage source instead of only while destabilised.</li>
 * </ol>
 *
 * <p>This class only exists so the mod has an entry point and a log line.
 */
@Mod(CnmChaosGuardian.MOD_ID)
public final class CnmChaosGuardian {
    public static final String MOD_ID = "cnm_chaos_guardian";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CnmChaosGuardian() {
        LOGGER.info("[CNM Chaos Guardian] Guardian frozen, guardian crystals made breakable.");
    }
}
