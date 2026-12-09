package com.resolveflow.util;

import org.bson.Document;

public class TestConnection {

    public static void main(String[] args) {
        try {
            Document result = MongoDBUtil.getDatabase().runCommand(new Document("ping", 1));
            System.out.println("MongoDB connection successful: " + result.toJson());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            MongoDBUtil.close();
        }
    }
}
