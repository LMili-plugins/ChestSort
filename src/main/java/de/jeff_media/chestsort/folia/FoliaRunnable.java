package de.jeff_media.chestsort.folia;

import de.jeff_media.chestsort.lmili.scheduler.Cancellable;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.scheduler.BukkitRunnable;

public class FoliaRunnable extends BukkitRunnable {

    private ScheduledTask foliaTask;
    private Cancellable cancellableTask;

    @Override
    public synchronized void cancel() throws IllegalStateException {
        if(foliaTask != null) foliaTask.cancel();
        if(cancellableTask != null) cancellableTask.cancel();
    }

    @Override
    public void run() {
    }

    public void setScheduledTask(ScheduledTask task) {
        this.foliaTask = task;
    }

    /** Handle for tasks scheduled through the LMili/Bukkit adapter. */
    public void setCancellableTask(Cancellable task) {
        this.cancellableTask = task;
    }
}
