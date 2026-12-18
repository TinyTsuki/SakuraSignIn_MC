package xin.vanilla.sakura.network;

import xin.vanilla.banira.common.network.BaniraNetworkContext;
import xin.vanilla.banira.common.network.SplitPacket;
import xin.vanilla.sakura.network.packet.*;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 公共包处理器通过回调进入客户端代码，专用服务器不会链接 Minecraft 客户端类。
 */
public final class SakuraClientPacketHandlers {
    private static BiConsumer<ScriptRewardTypesPacket, Object> scriptRewards = (packet, origin) -> {
    };

    public static void registerScriptRewards(BiConsumer<ScriptRewardTypesPacket, Object> handler) {
        scriptRewards = handler;
    }

    public static void handle(ScriptRewardTypesPacket packet, Object origin) {
        scriptRewards.accept(packet, origin);
    }

    private static Consumer<PlayerDataSyncPacket> playerSummary = packet -> {
    };
    private static Consumer<PlayerMonthSyncPacket> playerMonth = packet -> {
    };
    private static Consumer<AdvancementPacket> advancements = packet -> {
    };
    private static Consumer<RewardOptionSyncPacket> rewardOptions = packet -> {
    };
    private static Consumer<PersonalDatePresetSyncPacket> personalDatePresets = packet -> {
    };
    private static Consumer<CommonConfigSnapshotPacket> commonConfig = packet -> {
    };
    private static BiConsumer<LotteryPoolSyncPacket, Object> lotteryPools = (packet, origin) -> {
    };
    private static BiConsumer<LotteryRevealPacket, Object> lotteryReveal = (packet, origin) -> {
    };
    private static BiConsumer<LotteryQuotePacket, Object> lotteryQuote = (packet, origin) -> {
    };
    private static BiConsumer<LotteryDrawOutcomePacket, Object> lotteryOutcome = (packet, origin) -> {
    };
    private static Consumer<Boolean> rewardUploadResult = success -> {
    };

    private SakuraClientPacketHandlers() {
    }

    public static void register(Consumer<PlayerDataSyncPacket> playerSummaryHandler,
                                Consumer<PlayerMonthSyncPacket> playerMonthHandler,
                                Consumer<AdvancementPacket> advancementHandler,
                                Consumer<RewardOptionSyncPacket> rewardOptionsHandler,
                                Consumer<PersonalDatePresetSyncPacket> personalDatePresetsHandler,
                                Consumer<CommonConfigSnapshotPacket> commonConfigHandler,
                                BiConsumer<LotteryPoolSyncPacket, Object> lotteryPoolsHandler,
                                BiConsumer<LotteryRevealPacket, Object> lotteryRevealHandler,
                                BiConsumer<LotteryQuotePacket, Object> lotteryQuoteHandler,
                                BiConsumer<LotteryDrawOutcomePacket, Object> lotteryOutcomeHandler,
                                Consumer<Boolean> rewardUploadResultHandler) {
        playerSummary = playerSummaryHandler;
        playerMonth = playerMonthHandler;
        advancements = advancementHandler;
        rewardOptions = rewardOptionsHandler;
        personalDatePresets = personalDatePresetsHandler;
        commonConfig = commonConfigHandler;
        lotteryPools = lotteryPoolsHandler;
        lotteryReveal = lotteryRevealHandler;
        lotteryQuote = lotteryQuoteHandler;
        lotteryOutcome = lotteryOutcomeHandler;
        rewardUploadResult = rewardUploadResultHandler;
    }

    public static void handle(PlayerDataSyncPacket packet) {
        playerSummary.accept(packet);
    }

    public static void handle(PlayerMonthSyncPacket packet) {
        playerMonth.accept(packet);
    }

    public static void handle(AdvancementPacket packet) {
        advancements.accept(packet);
    }

    // 仅下行的配置分片必须先检查方向，避免服务端接收的片段进入合包缓存。
    public static <T extends SplitPacket> void handleDownload(T part, BaniraNetworkContext context,
                                                              Consumer<T> receiver) {
        if (context.isClientSide()) {
            T packet = SplitPacket.merge(SplitPacket.handle(part));
            if (packet != null) {
                context.enqueueWork(() -> receiver.accept(packet));
            }
        }
        context.markHandled();
    }

    public static void handle(RewardOptionSyncPacket packet) {
        rewardOptions.accept(packet);
    }

    public static void handle(PersonalDatePresetSyncPacket packet) {
        personalDatePresets.accept(packet);
    }

    public static void handle(CommonConfigSnapshotPacket packet) {
        commonConfig.accept(packet);
    }

    public static void handle(LotteryPoolSyncPacket packet, Object origin) {
        lotteryPools.accept(packet, origin);
    }

    public static void handle(LotteryRevealPacket packet, Object origin) {
        lotteryReveal.accept(packet, origin);
    }

    public static void handle(LotteryQuotePacket packet, Object origin) {
        lotteryQuote.accept(packet, origin);
    }

    public static void handle(LotteryDrawOutcomePacket packet, Object origin) {
        lotteryOutcome.accept(packet, origin);
    }

    public static void handleRewardUploadResult(boolean success) {
        rewardUploadResult.accept(success);
    }
}
