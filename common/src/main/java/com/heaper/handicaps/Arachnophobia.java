package com.heaper.handicaps;

import com.heaper.handicap.ExtraHandicapTypes;
import com.heaper.handicaps.base.PanicPhobia;
import com.heaper.util.Nearby;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

public class Arachnophobia extends PanicPhobia {
    private static final int WEB_RADIUS = 3;

    public Arachnophobia() {
        super(ExtraHandicapTypes.ARACHNOPHOBIA, -0.35, -0.4, -0.3, "Spiders... everywhere...");
    }

    public static boolean nearSpiders(Player p) {
        if (Nearby.any(p, 8, Spider.class, s -> true)) {
            return true;
        }
        BlockPos c = p.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(c.offset(-WEB_RADIUS, -2, -WEB_RADIUS), c.offset(WEB_RADIUS, 2, WEB_RADIUS))) {
            if(p.level().getBlockState(pos).is(Blocks.COBWEB)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean triggered(ServerPlayer p) {
        return nearSpiders(p);
    }
}
