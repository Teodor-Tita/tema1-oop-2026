package command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fileio.CommandParametersInput;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GetCommand implements Command {
    public static final int INTERVALS_PER_HOUR = 4;
    public static final int MINUTES_PER_INTERVAL = 15;
    public static final int HOURS_FORMAT_LIMIT = 10;

    private String timestamp;
    private CommandParametersInput params;

    public GetCommand(final String timestamp, final CommandParametersInput params) {
        this.timestamp = timestamp;
        this.params = params;
    }

    private LocalDateTime findLatestInterval(final MarketDataRepository repository,
                                             final String dataType) {
        Map<String, DailyDocument> docsByDate = repository.getStorage().get(dataType);
        if (docsByDate == null || docsByDate.isEmpty()) {
            return null;
        }

        List<String> dates = new ArrayList<>(docsByDate.keySet());
        Collections.sort(dates);

        for (int i = dates.size() - 1; i >= 0; i--) {
            String dateStr = dates.get(i);
            DailyDocument document = docsByDate.get(dateStr);

            if (document == null) {
                continue;
            }

            for (int j = DailyDocument.INTERVALS_IN_ONE_DAY; j >= 1; j--) {
                MarketDataPoint point = document.getPoint(j);
                if (point != null) {
                    int totalMinutes = (j - 1) * MINUTES_PER_INTERVAL;
                    int hour = totalMinutes / (INTERVALS_PER_HOUR * MINUTES_PER_INTERVAL);
                    int minute = totalMinutes % (INTERVALS_PER_HOUR * MINUTES_PER_INTERVAL);

                    String hourStr;
                    if (hour < HOURS_FORMAT_LIMIT) {
                        hourStr = "0" + hour;
                    } else {
                        hourStr = String.valueOf(hour);
                    }

                    String minStr;
                    if (minute < HOURS_FORMAT_LIMIT) {
                        minStr = "0" + minute;
                    } else {
                        minStr = String.valueOf(minute);
                    }

                    return LocalDateTime.parse(dateStr + "T" + hourStr + ":" + minStr);
                }
            }
        }

        return null;
    }

    private ObjectNode createPointNode(final ObjectMapper mapper, final MarketDataPoint point) {
        ObjectNode node = mapper.createObjectNode();
        node.put("interval", point.getInterval());
        node.put("intervalIndex", point.getIntervalIndex());

        if (point instanceof DamPricePoint) {
            node.put("priceAmount", ((DamPricePoint) point).getPriceAmount());
        } else if (point instanceof GridLoadPoint) {
            node.put("quantity", ((GridLoadPoint) point).getQuantity());
        } else if (point instanceof GridLoadPredictionPoint) {
            node.put("quantity", ((GridLoadPredictionPoint) point).getQuantity());
        } else if (point instanceof DamPricePredictionPoint) {
            DamPricePredictionPoint pred = (DamPricePredictionPoint) point;
            node.put("predictedPriceEurMwh", pred.getPredictedPriceEurMwh());
            node.put("spikeProbability", pred.getSpikeProbability());
        } else if (point instanceof ImbalancePricePoint) {
            ImbalancePricePoint imb = (ImbalancePricePoint) point;
            node.put("positiveImbalancePrice", imb.getPositiveImbalancePrice());
            node.put("negativeImbalancePrice", imb.getNegativeImbalancePrice());
        } else if (point instanceof ImbalanceVolumePoint) {
            ImbalanceVolumePoint vol = (ImbalanceVolumePoint) point;
            node.put("positiveImbalanceVol", vol.getPositiveImbalanceVol());
            node.put("negativeImbalanceVol", vol.getNegativeImbalanceVol());
        }

        return node;
    }

    @Override
    public void execute(final SimulationClock clock,
                        final MarketDataRepository repository,
                        final ArrayNode output) {
        clock.advancing(this.timestamp);

        if (this.params == null) {
            return;
        }

        String dataType = this.params.getDataType();
        LocalDateTime from = null;
        LocalDateTime to = null;

        if (this.params.getStart() != null && this.params.getEnd() != null) {
            from = LocalDateTime.parse(this.params.getStart());
            to = LocalDateTime.parse(this.params.getEnd());
        } else if ("LATEST".equals(this.params.getTarget())) {
            from = findLatestInterval(repository, dataType);
            if (from != null) {
                to = from.plusMinutes(MINUTES_PER_INTERVAL);
            }
        } else if (this.params.getTarget() != null) {
            from = LocalDateTime.parse(this.params.getTarget());
            to = from.plusMinutes(MINUTES_PER_INTERVAL);
        }

        ObjectMapper mapper = new ObjectMapper();

        if ("FREE".equals(this.params.getClientTier())
                && "DAM_PRICE_PREDICTION".equals(dataType)) {
            ObjectNode errorNode = mapper.createObjectNode();
            errorNode.put("command", "get");
            errorNode.put("timestamp", this.timestamp);
            errorNode.put("status", "ERROR");

            if (from == null) {
                errorNode.putNull("from");
            } else {
                errorNode.put("from", from.toString());
            }

            if (to == null) {
                errorNode.putNull("to");
            } else {
                errorNode.put("to", to.toString());
            }

            errorNode.put("message",
                    "Access denied: DAM_PRICE_PREDICTION requires PREMIUM subscription.");
            output.add(errorNode);
            return;
        }

        Map<String, List<MarketDataPoint>> groupedPoints = new LinkedHashMap<>();

        if (from != null && to != null) {
            LocalDateTime current = from;
            while (current.isBefore(to)) {
                String dateStr = current.toLocalDate().toString();
                // +1 pt ca indexul intervalelor incepe de la 1
                int idx = current.getHour() * INTERVALS_PER_HOUR
                        + (current.getMinute() / MINUTES_PER_INTERVAL) + 1;

                DailyDocument document = repository.select(dataType, dateStr);
                if (document != null) {
                    MarketDataPoint point = document.getPoint(idx);
                    if (point != null) {
                        if (!groupedPoints.containsKey(dateStr)) {
                            List<MarketDataPoint> list = new ArrayList<>();
                            list.add(point);
                            groupedPoints.put(dateStr, list);
                        } else {
                            groupedPoints.get(dateStr).add(point);
                        }
                    }
                }
                current = current.plusMinutes(MINUTES_PER_INTERVAL);
            }
        }

        if (groupedPoints.isEmpty()) {
            ObjectNode warningNode = mapper.createObjectNode();
            warningNode.put("command", "get");
            warningNode.put("timestamp", this.timestamp);
            warningNode.put("status", "WARNING");

            if (from == null) {
                warningNode.putNull("from");
            } else {
                warningNode.put("from", from.toString());
            }

            if (to == null) {
                warningNode.putNull("to");
            } else {
                warningNode.put("to", to.toString());
            }

            warningNode.putNull("data");
            warningNode.put("message", "Data is not yet available. Try again later.");
            output.add(warningNode);
        } else {
            ObjectNode successNode = mapper.createObjectNode();
            successNode.put("command", "get");
            successNode.put("timestamp", this.timestamp);
            successNode.put("status", "SUCCESS");

            if (from == null) {
                successNode.putNull("from");
            } else {
                successNode.put("from", from.toString());
            }

            if (to == null) {
                successNode.putNull("to");
            } else {
                successNode.put("to", to.toString());
            }

            ArrayNode outerData = mapper.createArrayNode();
            List<String> dates = new ArrayList<>(groupedPoints.keySet());

            for (int i = 0; i < dates.size(); i++) {
                String currentDate = dates.get(i);
                ObjectNode dayNode = mapper.createObjectNode();
                dayNode.put("id", dataType);
                dayNode.put("date", currentDate);

                ArrayNode pointsArray = mapper.createArrayNode();
                List<MarketDataPoint> dayPoints = groupedPoints.get(currentDate);

                for (int j = 0; j < dayPoints.size(); j++) {
                    MarketDataPoint currentPoint = dayPoints.get(j);
                    pointsArray.add(createPointNode(mapper, currentPoint));
                }

                dayNode.set("data", pointsArray);
                outerData.add(dayNode);
            }

            successNode.set("data", outerData);
            output.add(successNode);
        }
    }

    public CommandParametersInput getParams() {
        return this.params;
    }

    public void setParams(final CommandParametersInput params) {
        this.params = params;
    }

    public String getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(final String timestamp) {
        this.timestamp = timestamp;
    }
}
