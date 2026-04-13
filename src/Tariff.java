public class Tariff {
    private final String direction;
    private final TrainCategory category;
    private final double pricePerTicket;

    public Tariff(String direction, TrainCategory category, double pricePerTicket) {
        this.direction = direction;
        this.category = category;
        this.pricePerTicket = pricePerTicket;
    }

    public String getDirection() {
        return direction;
    }

    public TrainCategory getCategory() {
        return category;
    }

    public double getPricePerTicket() {
        return pricePerTicket;
    }
}
