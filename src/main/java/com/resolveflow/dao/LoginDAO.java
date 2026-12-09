package com.resolveflow.dao;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.resolveflow.model.UserBean;
import com.resolveflow.util.MongoDBUtil;

public class LoginDAO {

    public UserBean getUserByEmail(String email) {
        if (email == null) {
            return null;
        }

        try {
            MongoCollection<Document> users =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_USERS);
            Document doc = users.find(Filters.eq("email", email)).first();

            if (doc == null) {
                return null;
            }

            UserBean user = new UserBean();
            user.setUserId(MongoDBUtil.getInt(doc, "userId"));
            user.setName(doc.getString("name"));
            user.setEmail(doc.getString("email"));
            user.setPasswordHash(doc.getString("passwordHash"));
            user.setRole(doc.getString("role"));
            return user;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
