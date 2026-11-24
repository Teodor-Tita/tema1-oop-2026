package main;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ArrayNode;
import command.Command;
import command.GetCommand;
import command.ImportCommand;
import command.PatchCommand;
import command.StartImportCommand;
import command.StopImportCommand;
import fileio.InputLoader;

import java.io.File;
import java.io.IOException;

import fileio.CommandInput;
import repository.MarketDataRepository;
import simulation.SimulationClock;

/**
 * The entry point to this homework. It runs the checker that tests your implementation.
 */
public final class Main {

    private Main() {
    }

    private static final ObjectMapper MAPPER = new ObjectMapper();
    public static final ObjectWriter WRITER = MAPPER.writer().withDefaultPrettyPrinter();

    /**
     * @param inputPath input file path
     * @param outputPath output file path
     * @throws IOException when files cannot be loaded.
     */
    public static void action(final String inputPath,
                              final String outputPath) throws IOException {

        InputLoader inputLoader = new InputLoader(inputPath);
        ArrayNode output = MAPPER.createArrayNode();

        /*
         * TODO Implement your function here
         *
         * How to add output to the output array?
         * There are multiple ways to do this, here is one example:
         *
         *
         * ObjectNode objectNode = MAPPER.createObjectNode();
         * objectNode.put("field_name", "field_value");
         *
         * ArrayNode arrayNode = MAPPER.createArrayNode();
         * arrayNode.add(objectNode);
         *
         * output.add(arrayNode);
         * output.add(objectNode);
         *
         */

        SimulationClock clock = new SimulationClock();
        MarketDataRepository repository = new MarketDataRepository();

        for (int i = 0; i < inputLoader.getCommands().size(); i++) {
            CommandInput cmdInput = inputLoader.getCommands().get(i);
            Command command = null;
            String cmdName = cmdInput.getCommand();

            if ("startImport".equals(cmdName)) {
                command = new StartImportCommand(cmdInput.getTimestamp());
            } else if ("stopImport".equals(cmdName)) {
                command = new StopImportCommand(cmdInput.getTimestamp());
            } else if ("import".equals(cmdName) && cmdInput.getParameters() != null) {
                command = new ImportCommand(cmdInput.getTimestamp(),
                        cmdInput.getParameters().getData());
            } else if ("patch".equals(cmdName) && cmdInput.getParameters() != null) {
                command = new PatchCommand(cmdInput.getTimestamp(),
                        cmdInput.getParameters().getData());
            } else if ("get".equals(cmdName) && cmdInput.getParameters() != null) {
                command = new GetCommand(cmdInput.getTimestamp(),
                        cmdInput.getParameters());
            }

            if (command != null) {
                command.execute(clock, repository, output);
            }
        }

        File outputFile = new File(outputPath);
        outputFile.getParentFile().mkdirs();
        WRITER.writeValue(outputFile, output);
    }
}
