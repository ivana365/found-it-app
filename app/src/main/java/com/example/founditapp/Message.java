package com.example.founditapp;

public class Message {
    private String text;
    private String time;
    private boolean sent;   // true=jas, false=drugiot

    public Message(String text, String time, boolean sent) {
        this.text = text;
        this.time = time;
        this.sent = sent;
    }

    public String getText() { return text; }
    public String getTime() { return time; }
    public boolean isSent() { return sent; }
}
