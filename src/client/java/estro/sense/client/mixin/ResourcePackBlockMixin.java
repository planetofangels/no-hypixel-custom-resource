package estro.sense.client.mixin;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import estro.sense.client.HypixelNoResourcesClient;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// fake accept + load
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ResourcePackBlockMixin {

	@Shadow
	public abstract void send(Packet<?> packet);

	@Inject(method = "handleResourcePackPush", at = @At("HEAD"), cancellable = true)
	private void hypixelNoResources$ignoreServerPack(ClientboundResourcePackPushPacket packet, CallbackInfo ci) {
		UUID id = packet.id();

		// POOPY WAY 
		// this.send(new ServerboundResourcePackPacket(id, Action.DECLINED));
		// ci.cancel();
		// return;

		this.send(new ServerboundResourcePackPacket(id, Action.ACCEPTED));

		// delay incase they wanna detect it for some reason
		long dl = ThreadLocalRandom.current().nextLong(400L, 1200L);
		long done = dl + ThreadLocalRandom.current().nextLong(600L, 1500L);
		later(dl, () -> this.send(new ServerboundResourcePackPacket(id, Action.DOWNLOADED)));
		later(done, () -> this.send(new ServerboundResourcePackPacket(id, Action.SUCCESSFULLY_LOADED)));

		HypixelNoResourcesClient.LOG.info("canceled a resource pack push id={} url={}", id, packet.url());
		ci.cancel();
	}

	private static void later(long ms, Runnable r) {
		CompletableFuture.delayedExecutor(ms, TimeUnit.MILLISECONDS).execute(r);
	}
}
