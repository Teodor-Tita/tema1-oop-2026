package simulation;

import java.time.Duration;
import java.time.LocalDateTime;

public class SimulationClock {
    private LocalDateTime currentTime;
    private boolean toImport;
    private long totalTicks;

    public SimulationClock() {
        this.currentTime = null;
        this.toImport = false;
        this.totalTicks = 0;
    }

    public SimulationClock(final LocalDateTime currentTime, final boolean toImport,
                           final long totalTicks) {
        this.currentTime = currentTime;
        this.toImport = toImport;
        this.totalTicks = totalTicks;
    }

    public long advancing(final String nextTime) {
        LocalDateTime nextTimeWhichCanBeSeen = LocalDateTime.parse(nextTime);

        if (this.currentTime == null) {
            this.currentTime = nextTimeWhichCanBeSeen;
            return 0;
        }

        long elapsedMinutes = Duration.between(this.currentTime, nextTimeWhichCanBeSeen).toMinutes();

        if (elapsedMinutes < 0) {
            return 0;
        }

        this.totalTicks = this.totalTicks + elapsedMinutes;

        this.currentTime = nextTimeWhichCanBeSeen;

        return elapsedMinutes;
    }

    public void startImport(final String timestamp) {
        advancing(timestamp);
        this.toImport = true;
    }

    public void stopImport(final String timestamp) {
        advancing(timestamp);
        this.toImport = false;
    }

    public LocalDateTime getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(final LocalDateTime currentTime) {
        this.currentTime = currentTime;
    }

    public boolean isToImport() {
        return toImport;
    }

    public void setToImport(final boolean toImport) {
        this.toImport = toImport;
    }

    public long getTotalTicks() {
        return totalTicks;
    }

    public void setTotalTicks(final long totalTicks) {
        this.totalTicks = totalTicks;
    }
}
