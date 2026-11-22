package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import repository.MarketDataRepository;
import simulation.SimulationClock;

public class StopImportCommand implements Command {
    private String timestamp;

    public StopImportCommand(final String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public void execute(SimulationClock clock,
                        MarketDataRepository repository,
                        ArrayNode output) {
        clock.stopImport(this.timestamp);
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final String timestamp) {
        this.timestamp = timestamp;
    }
}
