package dev.mastertig.tigerpack;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TigerLivePack implements DedicatedServerModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("LionCraft Live Pack");
    private static final int POLL_SECONDS = 60;
    private final HttpClient http = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(Duration.ofSeconds(10))
        .build();
    private ScheduledExecutorService poller;
    // Accessed only on the server thread.
    private ReleasePack appliedRelease;

    @Override
    public void onInitializeServer() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            appliedRelease = null;
            poller = Executors.newSingleThreadScheduledExecutor(work -> {
                var thread = new Thread(work, "tiger-pack-poller");
                thread.setDaemon(true);
                return thread;
            });
            poller.scheduleWithFixedDelay(() -> poll(server), 5, POLL_SECONDS, TimeUnit.SECONDS);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (poller != null) {
                poller.shutdownNow();
            }
        });
    }

    private void poll(MinecraftServer server) {
        try {
            var request = HttpRequest.newBuilder(ReleasePack.MANIFEST)
                .timeout(Duration.ofSeconds(15))
                .header("Cache-Control", "no-cache")
                .build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (var body = response.body()) {
                if (response.statusCode() != 200) {
                    throw new IOException("Latest pack manifest returned HTTP " + response.statusCode());
                }
                ReleasePack release = ReleasePack.parse(body.readNBytes(ReleasePack.MAX_BYTES + 1));
                server.execute(() -> applyRelease(server, release));
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Keeping the currently configured pack. {}", error.getMessage());
        }
    }

    private void applyRelease(MinecraftServer server, ReleasePack release) {
        if (appliedRelease != null && release.sha1().equals(appliedRelease.sha1())) {
            return;
        }

        try {
            var configured = server.getServerResourcePack().orElseThrow(
                () -> new IllegalStateException("Set a working resource-pack URL in server.properties first")
            );
            // SHA1 Runtime persists the URL and hash used for new connections.
            var source = server.createCommandSourceStack();
            var commands = server.getCommands().getDispatcher();
            commands.execute("setpackurl " + release.url(), source);
            commands.execute("updatehash " + release.sha1(), source);

            var packet = new ClientboundResourcePackPushPacket(
                configured.id(), release.url(), release.sha1(), configured.isRequired(),
                Optional.ofNullable(configured.prompt()).or(() -> Optional.of(
                    Component.literal("LionCraft resource pack updated")
                ))
            );
            // SHA1 Runtime overrides these two accessors from its config files.
            if (!release.url().equals(packet.url()) || !release.sha1().equals(packet.hash())) {
                throw new IllegalStateException("SHA1 Runtime did not persist the new URL and hash");
            }
            for (var player : server.getPlayerList().getPlayers()) {
                player.connection.send(packet);
            }
            appliedRelease = release;
            LOGGER.info("Applied LionCraft resource pack {}", release.sha1());
        } catch (CommandSyntaxException | RuntimeException error) {
            LOGGER.error("Could not apply LionCraft resource pack. Will retry at the next check.", error);
        }
    }
}
