package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import repository.MarketDataRepository;
import simulation.SimulationClock;

public final class StartImportCommand implements Command {
    private String timestamp;

    public StartImportCommand(final String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public void execute(final SimulationClock clock,
                 final MarketDataRepository repository,
                 final ArrayNode output) {
        clock.startImport(this.timestamp);
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final String timestamp) {
        this.timestamp = timestamp;
    }
}
