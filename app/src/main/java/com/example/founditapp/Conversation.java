package com.example.founditapp;

public class Conversation {
        private String name;
        private String lastMessage;
        private String time;
        private int itemId;
        private int otherId;

        public Conversation(String name, String lastMessage, String time, int itemId, int otherId) {
            this.name = name;
            this.lastMessage = lastMessage;
            this.time = time;
            this.itemId = itemId;
            this.otherId = otherId;
        }

        public String getName() { return name; }
        public String getLastMessage() { return lastMessage; }
        public String getTime() { return time; }
        public int getItemId() { return itemId; }
        public int getOtherId() { return otherId; }
}
