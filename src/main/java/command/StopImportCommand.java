package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import repository.MarketDataRepository;
import simulation.SimulationClock;

public final class StopImportCommand implements Command {
    private String timestamp;

    public StopImportCommand(final String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public void execute(final SimulationClock clock,
                        final MarketDataRepository repository,
                        final ArrayNode output) {
        clock.stopImport(this.timestamp);
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final String timestamp) {
        this.timestamp = timestamp;
    }
}
