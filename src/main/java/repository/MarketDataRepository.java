package repository;

import model.DailyDocument;
import java.util.HashMap;
import java.util.Map;

public class MarketDataRepository {
    private Map<String, Map<String, DailyDocument>> storage;

    public MarketDataRepository() {
        this.storage = new HashMap<>();
    }

    public DailyDocument select(final String dataType, final String period) {
        Map<String, DailyDocument> documentsByPeriod = storage.get(dataType);

        if (documentsByPeriod == null) {
            return null;
        }

        return documentsByPeriod.get(period);
    }

    public void insert(final String dataType, final String period,
                       final DailyDocument document) {
        if (!this.storage.containsKey(dataType)) {
            storage.put(dataType, new HashMap<>());
        }

        Map<String, DailyDocument> documentsByPeriod = storage.get(dataType);

        if (documentsByPeriod == null) {
            return;
        }

        documentsByPeriod.put(period, document);
    }

    public void update(final String dataType, final String period,
                       final DailyDocument document) {
        Map<String, DailyDocument> documentsByPeriod = storage.get(dataType);

        if (documentsByPeriod == null) {
            return;
        }

        if (documentsByPeriod.containsKey(period)) {
            documentsByPeriod.put(period, document);
        }
    }

    public Map<String, Map<String, DailyDocument>> getStorage() {
        return storage;
    }

    public void setStorage(final Map<String, Map<String, DailyDocument>> storage) {
        this.storage = storage;
    }
}
