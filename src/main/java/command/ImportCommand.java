package command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fileio.MarketDataInput;
import model.DailyDocument;
import model.DamPricePoint;
import model.DamPricePredictionPoint;
import model.GridLoadPoint;
import model.GridLoadPredictionPoint;
import model.ImbalancePricePoint;
import model.ImbalanceVolumePoint;
import model.MarketDataPoint;
import repository.MarketDataRepository;
import simulation.SimulationClock;

import java.util.List;

public final class ImportCommand implements Command {
    public static final int INTERVALS_PER_HOUR = 4;
    public static final int MINUTES_PER_INTERVAL = 15;

    private String timestamp;
    private List<MarketDataInput> data;

    public ImportCommand(final String timestamp, final List<MarketDataInput> data) {
        this.timestamp = timestamp;
        this.data = data;
    }

    private String formatInterval(final String rawInterval) {
        String[] bounds = rawInterval.split("-");
        return bounds[0].trim() + " - " + bounds[1].trim();
    }

    private MarketDataPoint createPoint(final String dataType,
                                        final int index,
                                        final MarketDataInput item) {
        Double qty = null;

        if (item.quantity() != null) {
            qty = item.quantity().doubleValue();
        }

        if ("DAM_PRICE".equals(dataType)) {
            return new DamPricePoint(index, formatInterval(item.interval()), item.priceAmount());
        } else if ("DAM_PRICE_PREDICTION".equals(dataType)) {
            return new DamPricePredictionPoint(index, formatInterval(item.interval()),
                    item.predictedPriceEurMwh(), item.spikeProbability());
        } else if ("GRID_LOAD".equals(dataType)) {
            return new GridLoadPoint(index, formatInterval(item.interval()),
                    qty, item.reservesRequiredMW());
        } else if ("GRID_LOAD_PREDICTION".equals(dataType)) {
            return new GridLoadPredictionPoint(index, formatInterval(item.interval()),
                    qty, item.reservesRequiredMW());
        } else if ("IMBALANCE_PRICE".equals(dataType)) {
            return new ImbalancePricePoint(index, formatInterval(item.interval()),
                    item.positiveImbalancePrice(), item.negativeImbalancePrice());
        } else if ("IMBALANCE_VOLUME".equals(dataType)) {
            return new ImbalanceVolumePoint(index, formatInterval(item.interval()),
                    item.positiveImbalanceVol(), item.negativeImbalanceVol());
        }

        return null;
    }

    @Override
    public void execute(final SimulationClock clock,
                        final MarketDataRepository repository,
                        final ArrayNode output) {
        clock.advancing(this.timestamp);

        if (this.data == null || !clock.isToImport()) {
            return;
        }

        int[] intervalIndex = new int[this.data.size()];

        for (int i = 0; i < this.data.size(); i++) {
            MarketDataInput item = this.data.get(i);

            String startPart = item.interval().split("-")[0];
            String[] parts = startPart.split(":");

            int hour = Integer.parseInt(parts[0].trim());
            int minutes = Integer.parseInt(parts[1].trim());

            // +1 pt ca indexul intervalelor in template ul json incepe la 1 si se termina la 96
            intervalIndex[i] = hour * INTERVALS_PER_HOUR + (minutes / MINUTES_PER_INTERVAL) + 1;

            DailyDocument document = repository.select(item.id(), item.date());

            if (document == null) {
                document = new DailyDocument(item.id(), item.date());
                repository.insert(item.id(), item.date(), document);
            }

            MarketDataPoint point = createPoint(item.id(), intervalIndex[i], item);

            if (point == null) {
                continue;
            }

            String errorMessage = point.validate();

            if (errorMessage == null && point instanceof GridLoadPoint) {
                Double previousValidQuantity = null;

                for (int j = intervalIndex[i] - 1; j >= 1; j--) {
                    MarketDataPoint prevPoint = document.getPoint(j);
                    if (prevPoint != null) {
                        previousValidQuantity = ((GridLoadPoint) prevPoint).getQuantity();
                        break;
                    }
                }

                errorMessage = ((GridLoadPoint) point).validateChange(previousValidQuantity);
            }

            if (errorMessage != null) {
                document.setPoint(intervalIndex[i], null);
                ObjectMapper mapper = new ObjectMapper();
                ObjectNode warningNode = mapper.createObjectNode();
                warningNode.put("command", "import");
                warningNode.put("timestamp", this.timestamp);
                warningNode.put("status", "WARNING");
                warningNode.put("id", item.id());
                warningNode.put("date", item.date());
                warningNode.put("interval", formatInterval(item.interval()));
                warningNode.put("intervalIndex", intervalIndex[i]);
                warningNode.put("message", errorMessage);
                output.add(warningNode);
            } else {
                document.setPoint(intervalIndex[i], point);
            }
        }
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final String timestamp) {
        this.timestamp = timestamp;
    }

    public List<MarketDataInput> getData() {
        return data;
    }

    public void setData(final List<MarketDataInput> data) {
        this.data = data;
    }
}
