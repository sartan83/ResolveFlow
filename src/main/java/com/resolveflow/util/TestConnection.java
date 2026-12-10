package com.resolveflow.util;

import org.bson.Document;

import com.mongodb.client.MongoDatabase;

public class TestConnection {

    public static void main(String[] args) {
        try {
            MongoDatabase db = DBConnection.getDatabase();
            Document result = db.runCommand(new Document("ping", 1));
            System.out.println("MongoDB connection successful! Database: "
                    + db.getName() + " | ping=" + result.toJson());
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        } finally {
            DBConnection.close();
        }
    }
}
