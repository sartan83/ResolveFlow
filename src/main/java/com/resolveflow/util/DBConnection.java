package com.resolveflow.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerApi;
import com.mongodb.ServerApiVersion;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class DBConnection {

    private static final String DEFAULT_DATABASE = "resolveflow";

    private static volatile MongoClient mongoClient;
    private static volatile String databaseName;

    private DBConnection() {
    }

    public static MongoClient getClient() {
        if (mongoClient == null) {
            synchronized (DBConnection.class) {
                if (mongoClient == null) {
                    Properties props = loadProperties();
                    String uri = resolveConfig("mongodb.uri", "MONGODB_URI", props);
                    if (uri == null || uri.isBlank()) {
                        throw new IllegalStateException(
                                "MongoDB URI is not configured. Set MONGODB_URI, "
                                + "-Dmongodb.uri, or provide db.properties.");
                    }

                    String db = resolveConfig("mongodb.database", "MONGODB_DATABASE", props);
                    databaseName = (db == null || db.isBlank()) ? DEFAULT_DATABASE : db.trim();

                    ServerApi serverApi = ServerApi.builder()
                            .version(ServerApiVersion.V1)
                            .build();

                    MongoClientSettings settings = MongoClientSettings.builder()
                            .applyConnectionString(new ConnectionString(uri.trim()))
                            .serverApi(serverApi)
                            .build();

                    mongoClient = MongoClients.create(settings);
                }
            }
        }
        return mongoClient;
    }

    public static MongoDatabase getDatabase() {
        MongoClient client = getClient();
        return client.getDatabase(databaseName != null ? databaseName : DEFAULT_DATABASE);
    }

    public static synchronized void close() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            databaseName = null;
        }
    }

    private static String resolveConfig(String propKey, String envKey, Properties props) {
        String sysVal = System.getProperty(propKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal;
        }
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal;
        }
        if (props != null) {
            String fileVal = props.getProperty(propKey);
            if (fileVal != null && !fileVal.isBlank()) {
                return fileVal;
            }
        }
        return null;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();

        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
                return props;
            }
        } catch (IOException ignored) {
        }

        File localFile = new File("db.properties");
        if (localFile.isFile()) {
            try (InputStream in = new FileInputStream(localFile)) {
                props.load(in);
                return props;
            } catch (IOException ignored) {
            }
        }

        String catalinaBase = System.getProperty("catalina.base");
        if (catalinaBase != null && !catalinaBase.isBlank()) {
            File tomcatFile = new File(catalinaBase, "conf/db.properties");
            if (tomcatFile.isFile()) {
                try (InputStream in = new FileInputStream(tomcatFile)) {
                    props.load(in);
                    return props;
                } catch (IOException ignored) {
                }
            }
        }

        return props;
    }
}
