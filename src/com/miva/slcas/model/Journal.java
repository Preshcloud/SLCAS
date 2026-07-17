package com.miva.slcas.model;

public class Journal extends LibraryItem {

    private String volume;
    private String issn;

    public Journal(String id, String title, String author, int year, String volume, String issn) {
        super(id, title, author, year);
        this.volume = volume;
        this.issn = issn;
    }

    @Override
    public double getDailyLateFeeRate() {
        return 35.0; // journals sit between books and magazines in value
    }

    @Override
    public String getCategory() {
        return "Journal";
    }

    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }
    public String getIssn() { return issn; }
    public void setIssn(String issn) { this.issn = issn; }
}
