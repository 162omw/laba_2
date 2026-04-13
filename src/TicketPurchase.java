import java.time.LocalDateTime;

public class TicketPurchase {
    private final String passengerPassportId;
    private final Tariff tariff;
    private final int quantity;
    private final double totalCost;
    private final LocalDateTime createdAt;

    public TicketPurchase(String passengerPassportId, Tariff tariff, int quantity, double totalCost) {
        this.passengerPassportId = passengerPassportId;
        this.tariff = tariff;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.createdAt = LocalDateTime.now();
    }

    public String getPassengerPassportId() {
        return passengerPassportId;
    }

    public Tariff getTariff() {
        return tariff;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
