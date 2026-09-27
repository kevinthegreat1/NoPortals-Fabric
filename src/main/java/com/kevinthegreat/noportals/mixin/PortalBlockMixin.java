package com.kevinthegreat.noportals.mixin;

import com.kevinthegreat.noportals.NoPortals;
import com.kevinthegreat.noportals.option.NoPortalsOptions;
import com.kevinthegreat.noportals.option.SimpleBooleanOption;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({NetherPortalBlock.class, EndPortalBlock.class, EndGatewayBlock.class})
public abstract class PortalBlockMixin extends Block {
    public PortalBlockMixin(Properties settings) {
        super(settings);
    }

    @ModifyExpressionValue(method = "entityInside", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;canUsePortal(Z)Z"))
    private boolean noportals$canUsePortal(boolean canUsePortals, @Local(name = "entity", argsOnly = true) Entity entity) {
        if (!canUsePortals) return false;

        NoPortalsOptions options = NoPortals.getOptions();
        if (options == null) return true;

        SimpleBooleanOption disableOption = options.getDisablePortalOption(this);
        if (disableOption == null || !disableOption.getValue()) return true;

        if (entity instanceof Player player) {
            NoPortals.sendPortalDisabledMessage(player, disableOption);
        }
        return false;
    }
}
