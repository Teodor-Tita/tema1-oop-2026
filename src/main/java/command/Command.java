package command;

import com.fasterxml.jackson.databind.node.ArrayNode;
import repository.MarketDataRepository;
import simulation.SimulationClock;

public interface Command {
    /** metoda ce e folosita in celelalte clase si adaptata */
    void execute(SimulationClock clock,
                 MarketDataRepository repository,
                 ArrayNode output);
}
