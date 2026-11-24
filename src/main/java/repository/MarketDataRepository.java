package repository;

import model.DailyDocument;
import java.util.HashMap;
import java.util.Map;

public final class MarketDataRepository {
    private Map<String, Map<String, DailyDocument>> storage;

    public MarketDataRepository() {
        this.storage = new HashMap<>();
    }

    /** imi returneaza datele */
    public DailyDocument select(final String dataType, final String period) {
        Map<String, DailyDocument> documentsByPeriod = storage.get(dataType);

        if (documentsByPeriod == null) {
            return null;
        }

        return documentsByPeriod.get(period);
    }

    /** apoi asta imi insereaza datele */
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

    /** iar asta imi actualizeaza datele din acea perioada */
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
