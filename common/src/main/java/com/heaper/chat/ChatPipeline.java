package com.heaper.chat;

import com.handicap.Handicap;
import com.handicap.HandicapManager;
import com.handicap.HandicapState;
import com.heaper.behaviour.BehaviourManager;
import com.heaper.handicap.ExtraHandicaps;
import com.heaper.behaviour.ServerBehaviour;
import com.heaper.combo.ExtraCombos;
import com.heaper.platform.ExtraEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;

public class ChatPipeline {
    private static boolean replaying = false;

    private ChatPipeline() {}

    public static void register() {
        ExtraEvents.ALLOW_CHAT.register((sender, message) -> {
            HandicapState state = HandicapManager.state();
            if (state == null || state.has(sender.getUUID(), Handicap.MUTE)) {
                return true;
            }

            ChatMessage msg = process(sender, message, state);
            if (!msg.modified()) {
                observe(sender, message);
                return true;
            }
            deliver(msg);
            return false;
        });
    }

    public static void say(ServerPlayer sender, String text) {
        HandicapState state = HandicapManager.state();
        if (state == null || state.has(sender.getUUID(), Handicap.MUTE)) {
            return;
        }
        replaying = true;
        try {
            deliver(process(sender, text, state));
        } finally {
            replaying = false;
        }
    }

    public static boolean isReplaying() {
        return replaying;
    }

    private static ChatMessage process(ServerPlayer sender, String text, HandicapState state) {
        ChatMessage msg = new ChatMessage(sender, text,
                new ArrayList<>(sender.level().getServer().getPlayerList().getPlayers()));
        for (ServerBehaviour b : BehaviourManager.activeNow(sender)) {
            b.onChat(msg);
        }
        return msg;
    }

    private static void deliver(ChatMessage msg) {
        Component line = Component.translatable("chat.type.text", msg.sender().getDisplayName(), Component.literal(msg.text()));
        for (ServerPlayer recipient : msg.recipients()) {
            recipient.sendSystemMessage(line);
        }
        observe(msg.sender(), msg.text());
    }

    private static void observe(ServerPlayer sender, String text) {
        for (ServerBehaviour b : ExtraHandicaps.all()) {
            b.observerChat(sender, text);
        }
        for (ServerBehaviour b : ExtraCombos.all()) {
            b.observerChat(sender, text);
        }
    }
}
