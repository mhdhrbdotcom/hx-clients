package dev.hx;

public enum Category {
    WALKA("Walka"), RUCH("Ruch"), GRACZ("Gracz"), WIDOK("Widok"), INFO("Info");

    public final String label;

    Category(String label) { this.label = label; }
}
