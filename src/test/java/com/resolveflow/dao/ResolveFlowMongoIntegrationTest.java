package com.resolveflow.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.resolveflow.model.TicketBean;
import com.resolveflow.model.TicketCommentBean;
import com.resolveflow.model.UserBean;
import com.resolveflow.util.MongoDBUtil;

class ResolveFlowMongoIntegrationTest {

    private static final String TEST_DB = "resolveflow_test";

    private LoginDAO loginDAO;
    private TicketDAO ticketDAO;
    private TicketCommentDAO commentDAO;

    @BeforeAll
    static void initMongo() {
        String uri = System.getProperty(MongoDBUtil.PARAM_MONGODB_URI);
        if (uri == null || uri.isBlank()) {
            uri = System.getenv(MongoDBUtil.ENV_MONGODB_URI);
        }
        if (uri == null || uri.isBlank()) {
            uri = "mongodb://127.0.0.1:27017";
        }
        System.setProperty(MongoDBUtil.PARAM_MONGODB_URI, uri);
        System.setProperty(MongoDBUtil.PARAM_MONGODB_DATABASE, TEST_DB);
        MongoDBUtil.close();

        try {
            MongoDBUtil.getDatabase().runCommand(new Document("ping", 1));
        } catch (Exception e) {
            Assumptions.assumeTrue(false, "MongoDB not reachable for integration tests: " + e.getMessage());
        }
    }

    @AfterAll
    static void tearDownMongo() {
        try {
            MongoDBUtil.getDatabase().drop();
        } catch (Exception ignored) {
        } finally {
            MongoDBUtil.close();
            System.clearProperty(MongoDBUtil.PARAM_MONGODB_URI);
            System.clearProperty(MongoDBUtil.PARAM_MONGODB_DATABASE);
        }
    }

    @BeforeEach
    void resetCollections() {
        MongoDBUtil.getDatabase().drop();
        loginDAO = new LoginDAO();
        ticketDAO = new TicketDAO();
        commentDAO = new TicketCommentDAO();

        MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_USERS).insertMany(List.of(
                new Document("userId", 1)
                        .append("name", "Alice Employee")
                        .append("email", "alice@resolveflow.io")
                        .append("passwordHash", "emp123")
                        .append("role", "EMPLOYEE"),
                new Document("userId", 2)
                        .append("name", "Bob Technician")
                        .append("email", "bob@resolveflow.io")
                        .append("passwordHash", "tech123")
                        .append("role", "TECHNICIAN"),
                new Document("userId", 3)
                        .append("name", "Carol Technician")
                        .append("email", "carol@resolveflow.io")
                        .append("passwordHash", "tech456")
                        .append("role", "TECHNICIAN")));

        MongoDBUtil.getCollection(MongoDBUtil.COLLECTION_COUNTERS).insertOne(
                new Document("_id", "users").append("seq", 3));
    }

    @Test
    void loginDaoFindsExistingUserAndReturnsNullForUnknown() {
        UserBean alice = loginDAO.getUserByEmail("alice@resolveflow.io");
        assertNotNull(alice);
        assertEquals(1, alice.getUserId());
        assertEquals("Alice Employee", alice.getName());
        assertEquals("EMPLOYEE", alice.getRole());
        assertEquals("emp123", alice.getPasswordHash());

        assertNull(loginDAO.getUserByEmail("nobody@resolveflow.io"));
    }

    @Test
    void ticketLifecycleAssignStatusFilterCountsAndComments() {
        TicketBean t1 = new TicketBean();
        t1.setTitle("VPN disconnects frequently");
        t1.setDescription("Corporate VPN drops every 10 minutes.");
        t1.setPriority("HIGH");
        t1.setCreatedBy(1);
        assertTrue(ticketDAO.createTicket(t1));
        assertEquals(1, t1.getTicketId());
        assertEquals("OPEN", t1.getStatus());
        assertNotNull(t1.getCreatedAt());

        TicketBean t2 = new TicketBean();
        t2.setTitle("Monitor flickering");
        t2.setDescription("External display flickers over USB-C.");
        t2.setPriority("LOW");
        t2.setCreatedBy(1);
        assertTrue(ticketDAO.createTicket(t2));
        assertEquals(2, t2.getTicketId());

        List<TicketBean> all = ticketDAO.getAllTickets();
        assertEquals(2, all.size());
        assertEquals(2, all.get(0).getTicketId());

        // Assigning to non-technician (employee userId=1) must fail
        assertFalse(ticketDAO.assignTicket(1, 1));
        // Assigning to valid technician (userId=2) must succeed
        assertTrue(ticketDAO.assignTicket(1, 2));

        // Technician 2 sees ticket 1 (assigned to 2) + ticket 2 (unassigned)
        assertEquals(2, ticketDAO.getTicketsByUser(2, "TECHNICIAN").size());
        // Technician 3 sees only ticket 2 (unassigned)
        assertEquals(1, ticketDAO.getTicketsByUser(3, "TECHNICIAN").size());
        // Employee 1 sees both tickets they created
        assertEquals(2, ticketDAO.getTicketsByUser(1, "EMPLOYEE").size());

        // Status transitions: OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED
        assertTrue(ticketDAO.updateTicketStatus(1, "IN_PROGRESS"));
        assertEquals(1, ticketDAO.getTicketCountByStatus(1, "EMPLOYEE", "OPEN"));
        assertEquals(1, ticketDAO.getTicketCountByStatus(1, "EMPLOYEE", "IN_PROGRESS"));
        assertEquals(1, ticketDAO.getTicketCountByStatus(2, "TECHNICIAN", "IN_PROGRESS"));

        assertTrue(ticketDAO.updateTicketStatus(1, "RESOLVED"));
        assertEquals(1, ticketDAO.getTicketCountByStatus(2, "TECHNICIAN", "RESOLVED"));

        assertTrue(ticketDAO.updateTicketStatus(1, "CLOSED"));
        assertEquals(1, ticketDAO.getTicketCountByStatus(1, "EMPLOYEE", "CLOSED"));

        // Filter by status & priority
        List<TicketBean> filtered = ticketDAO.filterTickets("CLOSED", "HIGH");
        assertEquals(1, filtered.size());
        assertEquals(1, filtered.get(0).getTicketId());

        List<TicketBean> lowOnly = ticketDAO.filterTickets(null, "LOW");
        assertEquals(1, lowOnly.size());
        assertEquals(2, lowOnly.get(0).getTicketId());

        // Comments
        TicketCommentBean c1 = new TicketCommentBean();
        c1.setTicketId(1);
        c1.setUserId(2);
        c1.setCommentText("Investigating VPN gateway logs.");
        assertTrue(commentDAO.addComment(c1));
        assertEquals(1, c1.getCommentId());
        assertNotNull(c1.getCommentedAt());

        TicketCommentBean c2 = new TicketCommentBean();
        c2.setTicketId(1);
        c2.setUserId(1);
        c2.setCommentText("Thanks, issue is resolved now.");
        assertTrue(commentDAO.addComment(c2));
        assertEquals(2, c2.getCommentId());

        List<TicketCommentBean> comments = commentDAO.getCommentsByTicketId(1);
        assertEquals(2, comments.size());
        assertEquals("Investigating VPN gateway logs.", comments.get(0).getCommentText());
        assertEquals("Thanks, issue is resolved now.", comments.get(1).getCommentText());
    }
}
