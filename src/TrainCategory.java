public enum TrainCategory {
    SUBURBAN("Пригородный"),
    INTERCITY("Междугородний"),
    HIGH_SPEED("Скоростной");

    private final String label;

    TrainCategory(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
