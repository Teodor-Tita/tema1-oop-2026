package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import repository.MarketDataRepository;
import simulation.SimulationClock;

public interface Command {
    void execute(SimulationClock clock,
                 MarketDataRepository repository,
                 ArrayNode output);
}
