package com.triage.company.dto;



public class TriageSummuryDTO {
    private long red;
    private long yellow;
    private long green;
    private long black;

    public TriageSummuryDTO() {}

    // getters/setters
    public long getRed() { return red; }
    public void setRed(long red) { this.red = red; }

    public long getYellow() { return yellow; }
    public void setYellow(long yellow) { this.yellow = yellow; }

    public long getGreen() { return green; }
    public void setGreen(long green) { this.green = green; }

    public long getBlack() { return black; }
    public void setBlack(long black) { this.black = black; }
}

