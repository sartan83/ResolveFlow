package com.resolveflow.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import com.resolveflow.model.TicketBean;
import com.resolveflow.util.MongoDBUtil;

public class TicketDAO {

    public boolean createTicket(TicketBean ticket) {
        try {
            MongoCollection<Document> tickets =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            int ticketId = MongoDBUtil.getNextSequence(MongoDBUtil.COLLECTION_TICKETS);
            Date now = new Date();

            Document doc = new Document()
                    .append("ticketId", ticketId)
                    .append("title", ticket.getTitle())
                    .append("description", ticket.getDescription())
                    .append("priority", ticket.getPriority())
                    .append("status", "OPEN")
                    .append("createdBy", ticket.getCreatedBy())
                    .append("assignedTo", null)
                    .append("createdAt", now);

            tickets.insertOne(doc);

            ticket.setTicketId(ticketId);
            ticket.setStatus("OPEN");
            ticket.setCreatedAt(now);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<TicketBean> getAllTickets() {
        List<TicketBean> tickets = new ArrayList<>();

        try {
            MongoCollection<Document> collection =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            for (Document doc : collection.find().sort(Sorts.descending("ticketId"))) {
                tickets.add(mapTicket(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public boolean assignTicket(int ticketId, int technicianId) {
        try {
            MongoCollection<Document> users =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_USERS);

            Document technician = users.find(
                    Filters.and(
                            Filters.eq("userId", technicianId),
                            Filters.eq("role", "TECHNICIAN")))
                    .first();

            if (technician == null) {
                return false;
            }

            MongoCollection<Document> tickets =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            UpdateResult result = tickets.updateOne(
                    Filters.eq("ticketId", ticketId),
                    Updates.set("assignedTo", technicianId));

            return result.getMatchedCount() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateTicketStatus(int ticketId, String status) {
        try {
            MongoCollection<Document> tickets =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            UpdateResult result = tickets.updateOne(
                    Filters.eq("ticketId", ticketId),
                    Updates.set("status", status));

            return result.getMatchedCount() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<TicketBean> filterTickets(String status, String priority) {
        List<TicketBean> tickets = new ArrayList<>();

        try {
            MongoCollection<Document> collection =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            List<Bson> conditions = new ArrayList<>();
            if (status != null) {
                conditions.add(Filters.eq("status", status));
            }
            if (priority != null) {
                conditions.add(Filters.eq("priority", priority));
            }

            Bson filter = conditions.isEmpty() ? new Document() : Filters.and(conditions);

            for (Document doc : collection.find(filter).sort(Sorts.descending("createdAt"))) {
                tickets.add(mapTicket(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public List<TicketBean> getTicketsByUser(int userId, String role) {
        List<TicketBean> tickets = new ArrayList<>();

        Bson filter;
        if ("EMPLOYEE".equals(role)) {
            filter = Filters.eq("createdBy", userId);
        } else if ("TECHNICIAN".equals(role)) {
            filter = Filters.or(
                    Filters.eq("assignedTo", userId),
                    Filters.eq("assignedTo", null));
        } else {
            return tickets;
        }

        try {
            MongoCollection<Document> collection =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            for (Document doc : collection.find(filter).sort(Sorts.descending("createdAt"))) {
                tickets.add(mapTicket(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public int getTicketCountByStatus(int userId, String role, String status) {
        Bson filter;
        if ("EMPLOYEE".equals(role)) {
            filter = Filters.and(
                    Filters.eq("createdBy", userId),
                    Filters.eq("status", status));
        } else if ("TECHNICIAN".equals(role)) {
            filter = Filters.and(
                    Filters.or(
                            Filters.eq("assignedTo", userId),
                            Filters.eq("assignedTo", null)),
                    Filters.eq("status", status));
        } else {
            return 0;
        }

        try {
            MongoCollection<Document> collection =
                    MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_TICKETS);

            return (int) collection.countDocuments(filter);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private TicketBean mapTicket(Document doc) {
        TicketBean ticket = new TicketBean();
        ticket.setTicketId(MongoDBUtil.getInt(doc, "ticketId"));
        ticket.setTitle(doc.getString("title"));
        ticket.setDescription(doc.getString("description"));
        ticket.setPriority(doc.getString("priority"));
        ticket.setStatus(doc.getString("status"));
        ticket.setCreatedBy(MongoDBUtil.getInt(doc, "createdBy"));
        ticket.setAssignedTo(MongoDBUtil.getNullableInt(doc, "assignedTo"));
        ticket.setCreatedAt(doc.getDate("createdAt"));
        return ticket;
    }
}
