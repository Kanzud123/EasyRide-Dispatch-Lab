package easyride.ui;

public enum PageId {
    OVERVIEW("Overview"), BOOKING("Book a ride"), TRIPS("Trips & history"),
    MATCHING("Matching lab"), RIDERS("Riders"), FLEET("Fleet");
    private final String title;
    PageId(String title) { this.title = title; }
    public String title() { return title; }
}
