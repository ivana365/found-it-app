package com.example.founditapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class DatabaseHelper {

    private SQLiteDatabase db;

    public DatabaseHelper(Context context) {
        db = context.openOrCreateDatabase("founditapp", Context.MODE_PRIVATE, null);

        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT, " +
                "email TEXT, " +
                "password TEXT, " +
                "photo TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, "
                + "description TEXT, "
                + "category TEXT, "
                + "date TEXT, "
                + "location TEXT, "
                + "phone TEXT, "
                + "lat REAL, "
                + "lng REAL, "
                + "type TEXT, "
                + "photo TEXT, "
                + "user_id INTEGER, "
                + "resolved INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS favourites ("
                + "user_id INTEGER, "
                + "item_id INTEGER)");

        db.execSQL("CREATE TABLE IF NOT EXISTS messages ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "sender_id INTEGER, "
                + "receiver_id INTEGER, "
                + "item_id INTEGER, "
                + "text TEXT, "
                + "time TEXT)");

        seedDemoData(); //demo podatoci vo konstruktor
    }

    //korisnici

    //dali postoi email
    public boolean emailExists(String email) {
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    //vrakja -1 ako postoi email, ili id ako ne postoi
    public int registerUser(String username, String email, String password) {
        if (emailExists(email)) {
            return -1;
        }
        ContentValues cvalues = new ContentValues();
        cvalues.put("username", username);
        cvalues.put("email", email);
        cvalues.put("password", password);
        long newId = db.insert("users", null, cvalues);
        return (int) newId;
    }

    //vrakja id ili -1 ako nesto ne e tocno
    public int loginUser(String email, String password) {
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ? AND password = ?",
                new String[]{email, password});
        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    //vrakja username, email i slika na korisnik
    public String[] getUser(int id) {
        Cursor cursor = db.rawQuery("SELECT username, email, photo FROM users WHERE id = ?",
                new String[]{String.valueOf(id)});
        String[] result = null;
        if (cursor.moveToFirst()) {
            String photo = cursor.getString(2);
            if (photo == null) {
                photo = "";
            }
            result = new String[]{cursor.getString(0), cursor.getString(1), photo};
        }
        cursor.close();
        return result;
    }

    //oglasi

    //se dodava nov oglas so site vrednosti
    public long insertItem(String name, String description, String category, String date,
                           String location, String phone, String type, String photo,
                           int userId, double lat, double lng) {
        ContentValues cvalues = new ContentValues();
        cvalues.put("name", name);
        cvalues.put("description", description);
        cvalues.put("category", category);
        cvalues.put("date", date);
        cvalues.put("location", location);
        cvalues.put("phone", phone);
        cvalues.put("type", type);
        cvalues.put("photo", photo);
        cvalues.put("user_id", userId);
        cvalues.put("lat", lat);
        cvalues.put("lng", lng);
        return db.insert("items", null, cvalues);
    }

    //od red vo baza pravi Item i go vrakja
    private Item cursorToItem(Cursor cursor) {
        Item item = new Item(
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("category")),
                cursor.getString(cursor.getColumnIndexOrThrow("location")),
                cursor.getString(cursor.getColumnIndexOrThrow("type")),
                "",
                R.drawable.logo,
                cursor.getString(cursor.getColumnIndexOrThrow("date")));
        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        item.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        item.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
        item.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        item.setLat(cursor.getDouble(cursor.getColumnIndexOrThrow("lat")));
        item.setLng(cursor.getDouble(cursor.getColumnIndexOrThrow("lng")));
        item.setPhoto(cursor.getString(cursor.getColumnIndexOrThrow("photo")));
        return item;
    }

    //vrakja lista so items spored tip (lost, found, null-site)
    public List<Item> getItems(String type) {
        List<Item> items = new ArrayList<Item>();
        Cursor cursor;
        if (type == null) {
            cursor = db.rawQuery("SELECT * FROM items WHERE resolved = 0 ORDER BY id DESC", null);
        } else {
            cursor = db.rawQuery("SELECT * FROM items WHERE resolved = 0 AND type = ? ORDER BY id DESC",
                    new String[]{type});
        }
        if (cursor.moveToFirst()) {
            do {
                items.add(cursorToItem(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    //go vakja item so pomos na gornata funkcija
    public Item getItem(int id) {
        Cursor cursor = db.rawQuery("SELECT * FROM items WHERE id = ?",
                new String[]{String.valueOf(id)});
        Item item = null;
        if (cursor.moveToFirst()) {
            item = cursorToItem(cursor);
        }
        cursor.close();
        return item;
    }

    //gi dava site oglasi od korisnik koi ne se razreseni
    public List<Item> getItemsByUser(int userId) {
        List<Item> items = new ArrayList<Item>();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM items WHERE user_id = ? AND resolved = 0 ORDER BY id DESC",
                new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                items.add(cursorToItem(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    //brisi oglas
    public void deleteItem(int id) {
        db.delete("items", "id = ?", new String[]{String.valueOf(id)});
    }

    //oznacuva kako razresen
    public void markResolved(int id) {
        ContentValues cvalues = new ContentValues();
        cvalues.put("resolved", 1);
        db.update("items", cvalues, "id = ?", new String[]{String.valueOf(id)});
    }

    //pravi update
    public void updateItem(int id, String name, String description, String category,
                           String date, String location, String phone, String type,
                           String photo, double lat, double lng) {
        ContentValues cvalues = new ContentValues();
        cvalues.put("name", name);
        cvalues.put("description", description);
        cvalues.put("category", category);
        cvalues.put("date", date);
        cvalues.put("location", location);
        cvalues.put("phone", phone);
        cvalues.put("type", type);
        cvalues.put("photo", photo);
        cvalues.put("lat", lat);
        cvalues.put("lng", lng);
        db.update("items", cvalues, "id = ?", new String[]{String.valueOf(id)});
    }

    //favourites

    //dodava favs
    public void addFavourite(int userId, int itemId) {
        ContentValues cvalues = new ContentValues();
        cvalues.put("user_id", userId);
        cvalues.put("item_id", itemId);
        db.insert("favourites", null, cvalues);
    }

    //otstranuva favs
    public void removeFavourite(int userId, int itemId) {
        db.delete("favourites", "user_id = ? AND item_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(itemId)});
    }

    //gleda dali oglasot e fav od korisnikot
    public boolean isFavourite(int userId, int itemId) {
        Cursor cursor = db.rawQuery("SELECT * FROM favourites WHERE user_id = ? AND item_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(itemId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    //vrakja lista od favs na korisnikot
    public List<Item> getFavourites(int userId) {
        List<Item> items = new ArrayList<Item>();
        Cursor cursor = db.rawQuery("SELECT * FROM items WHERE resolved = 0 AND id IN "
                        + "(SELECT item_id FROM favourites WHERE user_id = ?) ORDER BY id DESC",
                new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                items.add(cursorToItem(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    //messages

    //prakjanje poraka
    public void insertMessage(int senderId, int receiverId, int itemId, String text, String time) {
        ContentValues cvalues = new ContentValues();
        cvalues.put("sender_id", senderId);
        cvalues.put("receiver_id", receiverId);
        cvalues.put("item_id", itemId);
        cvalues.put("text", text);
        cvalues.put("time", time);
        db.insert("messages", null, cvalues);
    }

    //vrakja lista od poraki pomegju dva korisnici
    public List<Message> getMessages(int myId, int otherId, int itemId) {
        List<Message> messages = new ArrayList<Message>();
        Cursor cursor = db.rawQuery("SELECT * FROM messages WHERE item_id = ? AND "
                        + "((sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)) "
                        + "ORDER BY id",
                new String[]{String.valueOf(itemId),
                        String.valueOf(myId), String.valueOf(otherId),
                        String.valueOf(otherId), String.valueOf(myId)});
        if (cursor.moveToFirst()) {
            do {
                int sender = cursor.getInt(cursor.getColumnIndexOrThrow("sender_id"));
                messages.add(new Message(
                        cursor.getString(cursor.getColumnIndexOrThrow("text")),
                        cursor.getString(cursor.getColumnIndexOrThrow("time")),
                        sender == myId));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return messages;
    }

    //vrakja lista od razgovorite na korisnikot
    public List<Conversation> getConversations(int myId) {
        List<Conversation> conversations = new ArrayList<Conversation>();
        HashSet<String> seen = new HashSet<String>();

        Cursor cursor = db.rawQuery("SELECT * FROM messages WHERE sender_id = ? OR receiver_id = ? "
                        + "ORDER BY id DESC",
                new String[]{String.valueOf(myId), String.valueOf(myId)});
        if (cursor.moveToFirst()) {
            do {
                int sender = cursor.getInt(cursor.getColumnIndexOrThrow("sender_id"));
                int receiver = cursor.getInt(cursor.getColumnIndexOrThrow("receiver_id"));
                int itemId = cursor.getInt(cursor.getColumnIndexOrThrow("item_id"));
                int otherId = (sender == myId) ? receiver : sender;

                String key = itemId + "_" + otherId;
                if (!seen.contains(key)) {
                    seen.add(key);
                    conversations.add(new Conversation(
                            getUser(otherId)[0],
                            cursor.getString(cursor.getColumnIndexOrThrow("text")),
                            cursor.getString(cursor.getColumnIndexOrThrow("time")),
                            itemId,
                            otherId));
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return conversations;
    }

    //search i filtri

    //vrakja spored tip, kategorija, datum i search tie so ne se resolved
    public List<Item> getItems(String type, String categories, String date, String search) {
        List<Item> items = new ArrayList<Item>();

        String sql = "SELECT * FROM items WHERE resolved = 0";
        List<String> args = new ArrayList<String>();

        if (type != null) {
            sql += " AND type = ?";
            args.add(type);
        }

        if (categories != null && categories.length() > 0) {
            String[] list = categories.split(",");
            sql += " AND category IN (";
            for (int i = 0; i < list.length; i++) {
                if (i > 0) {
                    sql += ",";
                }
                sql += "?";
                args.add(list[i]);
            }
            sql += ")";
        }

        if (date != null && date.length() > 0) {
            sql += " AND date = ?";
            args.add(date);
        }

        if (search != null && search.length() > 0) {
            sql += " AND (name LIKE ? OR description LIKE ?)";
            args.add("%" + search + "%");
            args.add("%" + search + "%");
        }

        sql += " ORDER BY id DESC";

        Cursor cursor = db.rawQuery(sql, args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                items.add(cursorToItem(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    //sliki

    //dodavanje slika za korisnik
    public void setUserPhoto(int userId, String photo) {
        ContentValues values = new ContentValues();
        values.put("photo", photo);
        db.update("users", values, "id = ?", new String[]{String.valueOf(userId)});
    }


    // demo data: added only when there are no users yet
    private void seedDemoData() {
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM users", null);
        c.moveToFirst();
        int count = c.getInt(0);
        c.close();

        if (count > 0) {
            return;
        }

        String base = "android.resource://com.example.founditapp/drawable/";

        // users (password for both: 1234)
        int ana = registerUser("Ana", "ana@test.com", "1234");
        int marko = registerUser("Marko", "marko@test.com", "1234");
        setUserPhoto(ana, base + "demo_ana");
        setUserPhoto(marko, base + "demo_marko");

        // Ana's posts
        long keys = insertItem("Car keys", "Black Toyota key with a red keychain.",
                "Keys", "10.12.2026", "Skopje City Mall", "070 123 456",
                "Lost", base + "demo_keys", ana, 42.0042, 21.3921);
        long backpack = insertItem("Blue backpack", "Blue backpack with a laptop inside.",
                "Other", "11.12.2026", "Train station, Skopje", "070 123 456",
                "Lost", base + "demo_backpack", ana, 41.9898, 21.4474);
        long jacket = insertItem("Black jacket", "Black winter jacket, size M, found on a bench.",
                "Clothes", "12.12.2026", "City Park, Skopje", "070 123 456",
                "Found", base + "demo_jacket", ana, 41.9981, 21.4254);
        long wallet = insertItem("Brown wallet", "Brown leather wallet with a few cards.",
                "Other", "08.12.2026", "Old Bazaar, Skopje", "070 123 456",
                "Lost", base + "demo_wallet", ana, 41.9990, 21.4380);

        // Marko's posts
        long idCard = insertItem("Student ID card", "ID card found near the faculty entrance.",
                "Documents", "12.12.2026", "FEEIT campus", "071 222 333",
                "Found", base + "demo_id", marko, 42.0043, 21.4087);
        long ring = insertItem("Silver ring", "Small silver ring found on a bench.",
                "Jewelry", "11.12.2026", "Kale Fortress", "071 222 333",
                "Found", base + "demo_ring", marko, 42.0000, 21.4366);
        long headphones = insertItem("Wireless headphones", "White headphones in a black case.",
                "Electronics", "09.12.2026", "Stone Bridge, Skopje", "071 222 333",
                "Lost", base + "demo_headphones", marko, 41.9965, 21.4314);
        long phone = insertItem("Found phone", "Black smartphone with a cracked screen.",
                "Electronics", "10.12.2026", "Skopje City Mall", "071 222 333",
                "Found", base + "demo_phone", marko, 42.0042, 21.3921);

        // favourites
        addFavourite(ana, (int) idCard);
        addFavourite(ana, (int) ring);
        addFavourite(ana, (int) phone);
        addFavourite(marko, (int) keys);
        addFavourite(marko, (int) jacket);

        // conversations
        insertMessage(marko, ana, (int) keys, "Hi, I think I found your keys!", "10:20");
        insertMessage(ana, marko, (int) keys, "Really? Where did you find them?", "10:22");
        insertMessage(marko, ana, (int) keys, "Near the main entrance of the mall.", "10:25");

        insertMessage(ana, marko, (int) idCard, "Hello, is the ID card still available?", "09:10");
        insertMessage(marko, ana, (int) idCard, "Yes, you can pick it up at the faculty.", "09:30");

        insertMessage(ana, marko, (int) headphones, "Hi! I think I saw these headphones yesterday.", "18:05");
    }
}