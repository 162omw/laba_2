import java.util.*;

public final class TicketOffice implements AutoCloseable {
    private final Map<String, Tariff> tariffs = new HashMap<>();
    private final Map<String, Passenger> passengers = new HashMap<>();
    private final List<TicketPurchase> purchases = new ArrayList<>();

    private TicketOffice() {}

    private static class Holder {
        private static final TicketOffice INSTANCE = new TicketOffice();
    }

    public static TicketOffice getInstance() {
        return Holder.INSTANCE;
    }

    private static String tariffKey(String direction, TrainCategory category) {
        return direction.trim().toLowerCase(Locale.ROOT) + "|" + category.name();
    }

    public void setTariff(String direction, TrainCategory category, double pricePerTicket) {
        String key = tariffKey(direction, category);
        tariffs.put(key, new Tariff(direction.trim(), category, pricePerTicket));
    }

    public Tariff getTariff(String direction, TrainCategory category) {
        return tariffs.get(tariffKey(direction, category));
    }

    public Collection<Tariff> listTariffs() {
        return Collections.unmodifiableCollection(tariffs.values());
    }

    public Passenger addOrGetPassenger(String passportId, String fullName) {
        Passenger existing = passengers.get(passportId);
        if (existing != null) return existing;
        Passenger p = new Passenger(passportId, fullName.trim());
        passengers.put(passportId, p);
        return p;
    }

    public Passenger getPassenger(String passportId) {
        return passengers.get(passportId);
    }

    public Collection<Passenger> listPassengers() {
        return Collections.unmodifiableCollection(passengers.values());
    }

    public TicketPurchase buyTickets(String passportId, String direction, TrainCategory category, int quantity) {
        Passenger p = passengers.get(passportId);
        if (p == null) throw new IllegalArgumentException("Пассажир не зарегистрирован.");

        Tariff t = getTariff(direction, category);
        if (t == null) throw new IllegalArgumentException("Тариф для этого направления/категории не найден.");

        double total = t.getPricePerTicket() * quantity;
        TicketPurchase purchase = new TicketPurchase(passportId, t, quantity, total);
        purchases.add(purchase);
        return purchase;
    }

    public List<TicketPurchase> listPurchases() {
        return Collections.unmodifiableList(purchases);
    }

    public double calcTotalForPassenger(String passportId) {
        double sum = 0.0;
        for (TicketPurchase p : purchases) {
            if (p.getPassengerPassportId().equals(passportId)) sum += p.getTotalCost();
        }
        return sum;
    }


    public List<Passenger> listPassengersByDirection(String direction) {
        String needle = direction.trim().toLowerCase(Locale.ROOT);
        Set<String> uniqPassport = new LinkedHashSet<>();
        for (TicketPurchase purchase : purchases) {
            String d = purchase.getTariff().getDirection().trim().toLowerCase(Locale.ROOT);
            if (d.equals(needle)) uniqPassport.add(purchase.getPassengerPassportId());
        }

        List<Passenger> result = new ArrayList<>();
        for (String passportId : uniqPassport) {
            Passenger p = passengers.get(passportId);
            if (p != null) result.add(p);
        }
        return result;
    }

    public void close() {
        tariffs.clear();
        passengers.clear();
        purchases.clear();
    }

    protected void finalize() throws Throwable {
        try {
            close();
        } finally {
            super.finalize();
        }
    }
}
