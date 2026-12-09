package com.resolveflow.util;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;

public final class MongoDBUtil {

    public static final String ENV_MONGODB_URI = "MONGODB_URI";
    public static final String ENV_MONGODB_DATABASE = "MONGODB_DATABASE";
    public static final String PARAM_MONGODB_URI = "mongodb.uri";
    public static final String PARAM_MONGODB_DATABASE = "mongodb.database";
    public static final String DEFAULT_DATABASE = "resolveflow";

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_TICKETS = "tickets";
    public static final String COLLECTION_TICKET_COMMENTS = "ticket_comments";
    public static final String COLLECTION_COUNTERS = "counters";

    private static volatile MongoClient mongoClient;
    private static volatile String configuredUri;
    private static volatile String configuredDatabase;

    private MongoDBUtil() {
    }

    public static synchronized void configure(String uri, String databaseName) {
        if (uri != null && !uri.isBlank()) {
            configuredUri = uri.trim();
        }
        if (databaseName != null && !databaseName.isBlank()) {
            configuredDatabase = databaseName.trim();
        }
    }

    public static MongoClient getClient() {
        MongoClient client = mongoClient;
        if (client == null) {
            synchronized (MongoDBUtil.class) {
                client = mongoClient;
                if (client == null) {
                    String uri = resolveUri();
                    client = MongoClients.create(uri);
                    mongoClient = client;
                }
            }
        }
        return client;
    }

    public static MongoDatabase getDatabase() {
        return getClient().getDatabase(resolveDatabaseName());
    }

    public static MongoCollection<Document> getCollection(String collectionName) {
        return getDatabase().getCollection(collectionName);
    }

    public static int getNextSequence(String name) {
        MongoCollection<Document> counters = getCollection(COLLECTION_COUNTERS);
        FindOneAndUpdateOptions options = new FindOneAndUpdateOptions()
                .upsert(true)
                .returnDocument(ReturnDocument.AFTER);

        Document updated = counters.findOneAndUpdate(
                Filters.eq("_id", name),
                Updates.inc("seq", 1),
                options);

        if (updated == null || !(updated.get("seq") instanceof Number)) {
            throw new IllegalStateException("Failed to generate next sequence for: " + name);
        }
        return ((Number) updated.get("seq")).intValue();
    }

    public static int getInt(Document doc, String field) {
        Object value = doc.get(field);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }

    public static Integer getNullableInt(Document doc, String field) {
        Object value = doc.get(field);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    public static synchronized void close() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }

    private static String resolveUri() {
        String uri = firstNonBlank(
                System.getProperty(PARAM_MONGODB_URI),
                System.getenv(ENV_MONGODB_URI),
                configuredUri);
        if (uri == null) {
            throw new IllegalStateException(
                    "MongoDB Atlas URI is not configured. Set the "
                            + ENV_MONGODB_URI
                            + " environment variable or the "
                            + PARAM_MONGODB_URI
                            + " context-param in web.xml.");
        }
        return uri;
    }

    private static String resolveDatabaseName() {
        String dbName = firstNonBlank(
                System.getProperty(PARAM_MONGODB_DATABASE),
                System.getenv(ENV_MONGODB_DATABASE),
                configuredDatabase);
        return dbName != null ? dbName : DEFAULT_DATABASE;
    }

    private static String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate.trim();
            }
        }
        return null;
    }
}
