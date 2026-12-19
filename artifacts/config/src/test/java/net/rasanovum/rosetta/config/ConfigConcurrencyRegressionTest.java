package net.rasanovum.rosetta.config;

//? if fabric && =1.20.1 {
/*import eu.midnightdust.lib.config.MidnightConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ConfigConcurrencyRegressionTest {
    private static final CountDownLatch RELOAD_STARTED = new CountDownLatch(1);
    private static final CountDownLatch RESUME_RELOAD = new CountDownLatch(1);
    private static volatile boolean pauseReload;
    private static Path configDirectory;

    public static class FirstConfig extends MidnightConfig {
        @Entry public static int value = 1;

        @Override public Path getJsonFilePath() {
            if (pauseReload) {
                RELOAD_STARTED.countDown();
                try {
                    assertTrue(RESUME_RELOAD.await(15, TimeUnit.SECONDS), "Reload was not resumed");
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(error);
                }
            }
            return configDirectory.resolve("first.json");
        }
    }

    public static class SecondConfig extends MidnightConfig {
        @Entry public static int value = 2;

        @Override public Path getJsonFilePath() {
            return configDirectory.resolve("second.json");
        }
    }

    @Test
    void registrationWaitsForConcurrentReload(@TempDir Path directory) throws Exception {
        configDirectory = directory;
        MidnightConfig.init("concurrency_first", FirstConfig.class);
        Files.writeString(directory.resolve("first.json"), "{\"value\":7}");
        Files.writeString(directory.resolve("second.json"), "{\"value\":9}");
        MidnightConfig first = MidnightConfig.configInstances.get("concurrency_first");
        var reload = new FutureTask<Void>(first::loadValuesFromJson, null);
        var registration = new FutureTask<Void>(() -> {
            MidnightConfig.init("concurrency_second", SecondConfig.class);
            MidnightConfig.write("concurrency_second");
        }, null);
        Thread reloadWorker = new Thread(reload, "config-reload-test");
        Thread registrationWorker = new Thread(registration, "config-registration-test");
        reloadWorker.setDaemon(true);
        registrationWorker.setDaemon(true);
        pauseReload = true;
        reloadWorker.start();
        try {
            assertTrue(RELOAD_STARTED.await(5, TimeUnit.SECONDS), "Reload did not start");
            registrationWorker.start();
            var threads = ManagementFactory.getThreadMXBean();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            boolean waitingForReload = false;
            while (!registration.isDone() && System.nanoTime() < deadline) {
                var info = threads.getThreadInfo(registrationWorker.getId());
                if (info != null && info.getLockOwnerId() == reloadWorker.getId()
                        && info.getLockInfo().getIdentityHashCode() == System.identityHashCode(MidnightConfig.class)) {
                    waitingForReload = true;
                    break;
                }
                Thread.sleep(1);
            }
            assertTrue(waitingForReload, "Registration must share the reload monitor");
        } finally {
            pauseReload = false;
            RESUME_RELOAD.countDown();
        }
        reload.get(5, TimeUnit.SECONDS);
        registration.get(5, TimeUnit.SECONDS);
        assertEquals(7, FirstConfig.value);
        assertEquals(9, SecondConfig.value);
        assertEquals(2, MidnightConfig.getDefaultValue("concurrency_second", "value"));
    }
}
*///?}
