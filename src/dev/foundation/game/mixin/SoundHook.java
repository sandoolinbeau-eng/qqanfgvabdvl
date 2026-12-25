/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_2604
 *  net.minecraft.class_2663
 *  net.minecraft.class_2673
 *  net.minecraft.class_2767
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.foundation.game.mixin;

import dev.foundation.game.FieldTools;
import net.minecraft.class_1937;
import net.minecraft.class_2604;
import net.minecraft.class_2663;
import net.minecraft.class_2672;
import net.minecraft.class_2673;
import net.minecraft.class_2676;
import net.minecraft.class_2767;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
abstract class SoundHook {
    SoundHook() {
    }

    @Inject(method={"method_11148"}, at={@At(value="TAIL")})
    private void foundation$totem(class_2663 packet, CallbackInfo info) {
        class_310 c = class_310.method_1551();
        if (packet.method_11470() == 35 && c.field_1687 != null && c.field_1724 != null && packet.method_11469((class_1937)c.field_1687) == c.field_1724) {
            FieldTools.totemUsed(c);
        }
        if (packet.method_11470() == 35 && c.field_1687 != null && packet.method_11469((class_1937)c.field_1687) != null) {
            FieldTools.totemSeen(packet.method_11469((class_1937)c.field_1687));
        }
    }

    @Inject(method={"method_11146"}, at={@At(value="TAIL")})
    private void foundation$sound(class_2767 packet, CallbackInfo info) {
        FieldTools.sound(((class_3414)packet.method_11894().comp_349()).comp_3319(), packet.method_11890(), packet.method_11889(), packet.method_11893());
    }

    @Inject(method={"method_11112"}, at={@At(value="TAIL")})
    private void foundation$spawned(class_2604 packet, CallbackInfo info) {
        FieldTools.spawned(packet);
    }

    @Inject(method={"method_11098"}, at={@At(value="TAIL")})
    private void foundation$worldEvent(class_2673 packet, CallbackInfo info) {
        FieldTools.worldEvent(packet);
    }

    @Inject(method={"method_11128"}, at={@At(value="TAIL")})
    private void foundation$lightUpdate(class_2672 packet, CallbackInfo info) {
        class_310 c = class_310.method_1551();
        if (c.field_1687 != null) {
            FieldTools.primeLight(c.field_1687, packet);
        }
    }

    @Inject(method={"method_11143"}, at={@At(value="TAIL")})
    private void foundation$lightUpdate(class_2676 packet, CallbackInfo info) {
        class_310 c = class_310.method_1551();
        if (c.field_1687 != null) {
            FieldTools.primeLight(c.field_1687, packet);
        }
    }
}

