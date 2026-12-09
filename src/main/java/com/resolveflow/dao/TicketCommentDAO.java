package com.resolveflow.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.resolveflow.model.TicketCommentBean;
import com.resolveflow.util.MongoDBUtil;

public class TicketCommentDAO {

    public boolean addComment(TicketCommentBean comment) {
        try {
            MongoCollection<Document> comments =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKET_COMMENTS);

            int commentId = MongoDBUtil.getNextSequence(MongoDBUtil.COLLECTION_TICKET_COMMENTS);
            Date now = new Date();

            Document doc = new Document()
                    .append("commentId", commentId)
                    .append("ticketId", comment.getTicketId())
                    .append("userId", comment.getUserId())
                    .append("commentText", comment.getCommentText())
                    .append("commentedAt", now);

            comments.insertOne(doc);

            comment.setCommentId(commentId);
            comment.setCommentedAt(now);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<TicketCommentBean> getCommentsByTicketId(int ticketId) {
        List<TicketCommentBean> comments = new ArrayList<>();

        try {
            MongoCollection<Document> collection =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKET_COMMENTS);

            for (Document doc : collection.find(Filters.eq("ticketId", ticketId))
                    .sort(Sorts.ascending("commentedAt"))) {
                TicketCommentBean comment = new TicketCommentBean();
                comment.setCommentId(MongoDBUtil.getInt(doc, "commentId"));
                comment.setTicketId(MongoDBUtil.getInt(doc, "ticketId"));
                comment.setUserId(MongoDBUtil.getInt(doc, "userId"));
                comment.setCommentText(doc.getString("commentText"));
                comment.setCommentedAt(doc.getDate("commentedAt"));
                comments.add(comment);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return comments;
    }
}
