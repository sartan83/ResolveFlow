package com.resolveflow.util;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;

public class SeedDatabase {

    public static void main(String[] args) {
        try {
            MongoDatabase db = DBConnection.getDatabase();

            MongoCollection<Document> users = db.getCollection("users");
            MongoCollection<Document> tickets = db.getCollection("tickets");
            MongoCollection<Document> comments = db.getCollection("ticket_comments");
            MongoCollection<Document> counters = db.getCollection("counters");

            users.createIndex(Indexes.ascending("email"), new IndexOptions().unique(true));
            users.createIndex(Indexes.ascending("userId"), new IndexOptions().unique(true));
            tickets.createIndex(Indexes.ascending("ticketId"), new IndexOptions().unique(true));
            comments.createIndex(Indexes.ascending("ticketId"));

            upsertUser(users, 1, "Alice Employee", "employee@resolveflow.com", "pass123", "EMPLOYEE");
            upsertUser(users, 2, "Bob Technician", "tech@resolveflow.com", "pass123", "TECHNICIAN");
            upsertUser(users, 3, "Carol Technician", "tech2@resolveflow.com", "pass123", "TECHNICIAN");

            initCounter(counters, "ticket_id");
            initCounter(counters, "comment_id");

            System.out.println("Seeded ResolveFlow database '" + db.getName() + "':");
            System.out.println("  users=" + users.countDocuments()
                    + ", tickets=" + tickets.countDocuments()
                    + ", ticket_comments=" + comments.countDocuments()
                    + ", counters=" + counters.countDocuments());
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        } finally {
            DBConnection.close();
        }
    }

    private static void upsertUser(
            MongoCollection<Document> users,
            int userId,
            String name,
            String email,
            String passwordHash,
            String role) {
        users.updateOne(
                Filters.eq("userId", userId),
                Updates.combine(
                        Updates.setOnInsert("userId", userId),
                        Updates.set("name", name),
                        Updates.set("email", email),
                        Updates.set("passwordHash", passwordHash),
                        Updates.set("role", role)),
                new UpdateOptions().upsert(true));
    }

    private static void initCounter(MongoCollection<Document> counters, String id) {
        counters.updateOne(
                Filters.eq("_id", id),
                Updates.setOnInsert("seq", 0),
                new UpdateOptions().upsert(true));
    }
}
