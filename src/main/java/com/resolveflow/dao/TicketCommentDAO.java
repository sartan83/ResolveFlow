package com.resolveflow.dao;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.InsertOneResult;
import com.resolveflow.model.TicketCommentBean;
import com.resolveflow.util.DBConnection;

public class TicketCommentDAO {

    private static final String COMMENTS_COLLECTION = "ticket_comments";
    private static final String COUNTERS_COLLECTION = "counters";
    private static final String COMMENT_SEQUENCE_ID = "comment_id";

    private int nextCommentId(MongoDatabase db) {
        MongoCollection<Document> counters = db.getCollection(COUNTERS_COLLECTION);
        Document updated = counters.findOneAndUpdate(
                Filters.eq("_id", COMMENT_SEQUENCE_ID),
                Updates.inc("seq", 1),
                new FindOneAndUpdateOptions()
                        .upsert(true)
                        .returnDocument(ReturnDocument.AFTER));
        return updated.getInteger("seq");
    }

    public boolean addComment(TicketCommentBean comment) {
        try {
            MongoDatabase db = DBConnection.getDatabase();
            MongoCollection<Document> comments = db.getCollection(COMMENTS_COLLECTION);

            int commentId = nextCommentId(db);
            Date now = new Date();

            Document doc = new Document()
                    .append("commentId", commentId)
                    .append("ticketId", comment.getTicketId())
                    .append("userId", comment.getUserId())
                    .append("commentText", comment.getCommentText())
                    .append("commentedAt", now);

            InsertOneResult result = comments.insertOne(doc);
            if (result.wasAcknowledged()) {
                comment.setCommentId(commentId);
                comment.setCommentedAt(new Timestamp(now.getTime()));
                return true;
            }
            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<TicketCommentBean> getCommentsByTicketId(int ticketId) {
        List<TicketCommentBean> comments = new ArrayList<>();

        try {
            MongoCollection<Document> collection =
                    DBConnection.getDatabase().getCollection(COMMENTS_COLLECTION);

            for (Document doc : collection
                    .find(Filters.eq("ticketId", ticketId))
                    .sort(Sorts.ascending("commentedAt"))) {

                TicketCommentBean comment = new TicketCommentBean();
                Integer commentId = doc.getInteger("commentId");
                if (commentId != null) {
                    comment.setCommentId(commentId);
                }
                Integer docTicketId = doc.getInteger("ticketId");
                if (docTicketId != null) {
                    comment.setTicketId(docTicketId);
                }
                Integer userId = doc.getInteger("userId");
                if (userId != null) {
                    comment.setUserId(userId);
                }
                comment.setCommentText(doc.getString("commentText"));

                Date commentedAt = doc.getDate("commentedAt");
                if (commentedAt != null) {
                    comment.setCommentedAt(new Timestamp(commentedAt.getTime()));
                }

                comments.add(comment);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return comments;
    }
}
