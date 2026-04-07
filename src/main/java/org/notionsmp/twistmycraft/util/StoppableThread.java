package org.notionsmp.twistmycraft.util;

import java.util.concurrent.atomic.AtomicBoolean;

public abstract class StoppableThread extends Thread {
    private final AtomicBoolean running = new AtomicBoolean(true);

    protected StoppableThread(String name) {
        super(name);
        setDaemon(true);
    }

    public final void shutdown() {
        if (!running.getAndSet(false)) {
            return;
        }
        interrupt();
        onShutdown();
    }

    protected boolean isRunning() {
        return running.get();
    }

    protected void onShutdown() {
    }
}

