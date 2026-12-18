package xin.vanilla.sakura.network.packet;

import org.junit.Test;
import xin.vanilla.banira.common.network.BaniraNetworkContext;
import xin.vanilla.sakura.config.reward.RewardConfig;
import xin.vanilla.sakura.enums.ERewardRule;
import xin.vanilla.sakura.network.data.RewardOptionSyncData;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class RewardOptionSyncPacketTest {
    @Test
    public void emptyDownloadStillReachesClient() {
        Context client = new Context(true);
        RewardOptionSyncPacket empty = new RewardOptionSyncPacket(Collections.emptyList());
        RewardOptionSyncPacket.handle(empty.splitPacket().get(0), client);
        assertEquals(1, client.queued);
        assertEquals(1, client.handled);
    }

    @Test
    public void obsoleteUploadNeverQueuesServerWork() {
        Context server = new Context(false);
        RewardOptionSyncPacket empty = new RewardOptionSyncPacket(Collections.emptyList());
        RewardOptionSyncPacket.handle(empty.splitPacket().get(0), server);
        assertEquals(0, server.queued);
        assertEquals(1, server.handled);
    }

    @Test
    public void personalDatePresetsOnlyReachTheClient() {
        Context server = new Context(false);
        Context client = new Context(true);
        PersonalDatePresetSyncPacket part = new PersonalDatePresetSyncPacket(Collections.emptyList())
                .splitPacket().get(0);
        PersonalDatePresetSyncPacket.handle(part, server);
        PersonalDatePresetSyncPacket.handle(part, client);
        assertEquals(0, server.queued);
        assertEquals(1, server.handled);
        assertEquals(1, client.queued);
        assertEquals(1, client.handled);
    }

    @Test
    public void onlyTheCompleteConfigurationCanBeUploaded() {
        Context server = new Context(false);
        Context client = new Context(true);
        LotteryPoolSyncPacket download = new LotteryPoolSyncPacket(Collections.emptyList(), 1);
        LotteryPoolSyncPacket upload = new LotteryPoolSyncPacket(new RewardConfig(), 1);
        LotteryPoolSyncPacket.handle(download, server);
        LotteryPoolSyncPacket.handle(upload, client);
        assertEquals(0, server.queued);
        assertEquals(0, client.queued);
        LotteryPoolSyncPacket.handle(upload, server);
        LotteryPoolSyncPacket.handle(download, client);
        assertEquals(1, server.queued);
        assertEquals(1, client.queued);
        assertEquals(2, server.handled);
        assertEquals(2, client.handled);
    }

    @Test
    public void serverFragmentCannotCompleteAClientDownload() {
        Context server = new Context(false);
        Context client = new Context(true);
        RewardOptionSyncData row = RewardOptionSyncData.emptyGroup(ERewardRule.MONTH_REWARD, "3");
        RewardOptionSyncPacket snapshot = new RewardOptionSyncPacket(Collections.nCopies(1025, row));
        List<RewardOptionSyncPacket> parts = snapshot.splitPacket();
        assertEquals(2, parts.size());

        RewardOptionSyncPacket.handle(parts.get(0), server);
        RewardOptionSyncPacket.handle(parts.get(1), client);
        assertEquals(0, client.queued);
        RewardOptionSyncPacket.handle(parts.get(0), client);
        assertEquals(1, client.queued);
        assertEquals(2, client.handled);
        assertEquals(0, server.queued);
        assertEquals(1, server.handled);
    }

    private static final class Context implements BaniraNetworkContext {
        private final boolean client;
        private int queued;
        private int handled;

        private Context(boolean client) {
            this.client = client;
        }

        @Override
        public void enqueueWork(Runnable work) {
            queued++;
        }

        @Override
        public void markHandled() {
            handled++;
        }

        @Override
        public boolean isClientSide() {
            return client;
        }

        @Override
        public boolean isServerSide() {
            return !client;
        }

        @Override
        public Object connectionKey() {
            return this;
        }

        @Override
        public Object sender() {
            throw new AssertionError("Download-only messages do not require a sender");
        }
    }
}
