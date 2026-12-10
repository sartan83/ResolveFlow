package com.resolveflow.dao;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.resolveflow.model.TicketBean;
import com.resolveflow.util.DBConnection;

public class TicketDAO {

    private static final String TICKETS_COLLECTION = "tickets";
    private static final String USERS_COLLECTION = "users";
    private static final String COUNTERS_COLLECTION = "counters";
    private static final String TICKET_SEQUENCE_ID = "ticket_id";

    private int nextTicketId(MongoDatabase db) {
        MongoCollection<Document> counters = db.getCollection(COUNTERS_COLLECTION);
        Document updated = counters.findOneAndUpdate(
                Filters.eq("_id", TICKET_SEQUENCE_ID),
                Updates.inc("seq", 1),
                new FindOneAndUpdateOptions()
                        .upsert(true)
                        .returnDocument(ReturnDocument.AFTER));
        return updated.getInteger("seq");
    }

    private TicketBean toTicketBean(Document doc) {
        TicketBean ticket = new TicketBean();
        Integer ticketId = doc.getInteger("ticketId");
        if (ticketId != null) {
            ticket.setTicketId(ticketId);
        }
        ticket.setTitle(doc.getString("title"));
        ticket.setDescription(doc.getString("description"));
        ticket.setPriority(doc.getString("priority"));
        ticket.setStatus(doc.getString("status"));

        Integer createdBy = doc.getInteger("createdBy");
        if (createdBy != null) {
            ticket.setCreatedBy(createdBy);
        }

        ticket.setAssignedTo(doc.getInteger("assignedTo"));

        Date createdAt = doc.getDate("createdAt");
        if (createdAt != null) {
            ticket.setCreatedAt(new Timestamp(createdAt.getTime()));
        }

        return ticket;
    }

    public boolean createTicket(TicketBean ticket) {
        try {
            MongoDatabase db = DBConnection.getDatabase();
            MongoCollection<Document> tickets = db.getCollection(TICKETS_COLLECTION);

            int ticketId = nextTicketId(db);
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

            InsertOneResult result = tickets.insertOne(doc);
            if (result.wasAcknowledged()) {
                ticket.setTicketId(ticketId);
                ticket.setStatus("OPEN");
                ticket.setCreatedAt(new Timestamp(now.getTime()));
                return true;
            }
            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<TicketBean> getAllTickets() {
        List<TicketBean> tickets = new ArrayList<>();

        try {
            MongoCollection<Document> collection =
                    DBConnection.getDatabase().getCollection(TICKETS_COLLECTION);

            for (Document doc : collection.find().sort(Sorts.descending("ticketId"))) {
                tickets.add(toTicketBean(doc));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public boolean assignTicket(int ticketId, int technicianId) {
        try {
            MongoDatabase db = DBConnection.getDatabase();
            MongoCollection<Document> users = db.getCollection(USERS_COLLECTION);

            Document technician = users.find(
                    Filters.and(
                            Filters.eq("userId", technicianId),
                            Filters.eq("role", "TECHNICIAN")))
                    .first();

            if (technician == null) {
                return false;
            }

            MongoCollection<Document> tickets = db.getCollection(TICKETS_COLLECTION);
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
                    DBConnection.getDatabase().getCollection(TICKETS_COLLECTION);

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
                    DBConnection.getDatabase().getCollection(TICKETS_COLLECTION);

            List<Bson> filters = new ArrayList<>();
            if (status != null) {
                filters.add(Filters.eq("status", status));
            }
            if (priority != null) {
                filters.add(Filters.eq("priority", priority));
            }

            Bson query = filters.isEmpty() ? new Document() : Filters.and(filters);

            for (Document doc : collection.find(query).sort(Sorts.descending("createdAt"))) {
                tickets.add(toTicketBean(doc));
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
                    DBConnection.getDatabase().getCollection(TICKETS_COLLECTION);

            for (Document doc : collection.find(filter).sort(Sorts.descending("createdAt"))) {
                tickets.add(toTicketBean(doc));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public int getTicketCountByStatus(int userId, String role, String status) {
        Bson roleFilter;
        if ("EMPLOYEE".equals(role)) {
            roleFilter = Filters.eq("createdBy", userId);
        } else if ("TECHNICIAN".equals(role)) {
            roleFilter = Filters.or(
                    Filters.eq("assignedTo", userId),
                    Filters.eq("assignedTo", null));
        } else {
            return 0;
        }

        try {
            MongoCollection<Document> collection =
                    DBConnection.getDatabase().getCollection(TICKETS_COLLECTION);

            Bson filter = Filters.and(roleFilter, Filters.eq("status", status));
            return (int) collection.countDocuments(filter);

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
