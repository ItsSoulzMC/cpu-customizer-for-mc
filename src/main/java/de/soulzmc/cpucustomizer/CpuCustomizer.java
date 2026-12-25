package de.soulzmc.cpucustomizer;

import net.fabricmc.api.ClientModInitializer;

public class CpuCustomizer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Settings.load();
        Affinity.apply(Settings.core); // laeuft hier auf dem Haupt-Thread
        Thread t = new Thread(CpuCustomizer::run, "cpucustomizer");
        t.setDaemon(true);
        t.start();
    }

    private static void run() {
        boolean active = false;
        while (true) {
            boolean wanted = Settings.priorities;
            if (wanted || active) {
                ThreadGroup root = Thread.currentThread().getThreadGroup();
                while (root.getParent() != null) root = root.getParent();
                Thread[] threads = new Thread[root.activeCount() + 64];
                int count = root.enumerate(threads, true);
                for (int i = 0; i < count; i++) tune(threads[i], wanted);
                active = wanted;
            }
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private static void tune(Thread t, boolean on) {
        int offset;
        if (t.getName().equals("Render thread")) offset = 2;
        else if (t.getName().equals("Server thread")) offset = 1;
        else return;
        t.setPriority(Thread.NORM_PRIORITY + (on ? offset : 0));
    }
}
