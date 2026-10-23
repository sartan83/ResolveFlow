package com.resolveflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.resolveflow.model.TicketBean;
import com.resolveflow.util.DBConnection;

public class TicketDAO {
   
	public boolean createTicket(TicketBean ticket) {

	    String sql = "INSERT INTO TICKETS "
	            + "(TITLE, DESCRIPTION, PRIORITY, STATUS, CREATED_BY) "
	            + "VALUES (?, ?, ?, ?, ?)";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, ticket.getTitle());
	        ps.setString(2, ticket.getDescription());
	        ps.setString(3, ticket.getPriority());
	        ps.setString(4, "OPEN");
	        ps.setInt(5, ticket.getCreatedBy());

	        return ps.executeUpdate() > 0;

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
	public List<TicketBean> getAllTickets() {

	    List<TicketBean> tickets = new ArrayList<>();

	    String sql = "SELECT TICKET_ID, TITLE, DESCRIPTION, "
	            + "PRIORITY, STATUS, CREATED_BY, ASSIGNED_TO, CREATED_AT "
	            + "FROM TICKETS ORDER BY TICKET_ID DESC";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            TicketBean ticket = new TicketBean();

	            ticket.setTicketId(rs.getInt("TICKET_ID"));
	            ticket.setTitle(rs.getString("TITLE"));
	            ticket.setDescription(rs.getString("DESCRIPTION"));
	            ticket.setPriority(rs.getString("PRIORITY"));
	            ticket.setStatus(rs.getString("STATUS"));
	            ticket.setCreatedBy(rs.getInt("CREATED_BY"));

	            int assignedTo = rs.getInt("ASSIGNED_TO");
	            ticket.setAssignedTo(rs.wasNull() ? null : assignedTo);

	            ticket.setCreatedAt(rs.getTimestamp("CREATED_AT"));

	            tickets.add(ticket);
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return tickets;
	}
	public boolean assignTicket(int ticketId, int technicianId) {

	    String sql =
	        "UPDATE TICKETS SET ASSIGNED_TO = ? "
	        + "WHERE TICKET_ID = ? "
	        + "AND EXISTS ("
	        + "SELECT 1 FROM USERS "
	        + "WHERE USER_ID = ? AND ROLE = 'TECHNICIAN'"
	        + ")";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setInt(1, technicianId);
	        ps.setInt(2, ticketId);
	        ps.setInt(3, technicianId);

	        return ps.executeUpdate() > 0;

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}


public boolean updateTicketStatus(int ticketId, String status) {
    String sql = "UPDATE TICKETS SET STATUS = ? WHERE TICKET_ID = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, status);
        ps.setInt(2, ticketId);

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
public List<TicketBean> filterTickets(String status, String priority) {

    List<TicketBean> tickets = new ArrayList<>();
    String sql = "SELECT TICKET_ID, TITLE, DESCRIPTION, PRIORITY, "
            + "STATUS, CREATED_BY, ASSIGNED_TO, CREATED_AT "
            + "FROM TICKETS "
            + "WHERE (STATUS = ? OR ? IS NULL) "
            + "AND (PRIORITY = ? OR ? IS NULL) "
            + "ORDER BY CREATED_AT DESC";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, status);
        ps.setString(2, status);
        ps.setString(3, priority);
        ps.setString(4, priority);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TicketBean ticket = new TicketBean();

                ticket.setTicketId(rs.getInt("TICKET_ID"));
                ticket.setTitle(rs.getString("TITLE"));
                ticket.setDescription(rs.getString("DESCRIPTION"));
                ticket.setPriority(rs.getString("PRIORITY"));
                ticket.setStatus(rs.getString("STATUS"));
                ticket.setCreatedBy(rs.getInt("CREATED_BY"));

                int assignedTo = rs.getInt("ASSIGNED_TO");
                ticket.setAssignedTo(
                    rs.wasNull() ? null : assignedTo
                );

                ticket.setCreatedAt(rs.getTimestamp("CREATED_AT"));

                tickets.add(ticket);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return tickets;
}

public List<TicketBean> getTicketsByUser(int userId, String role) {

    List<TicketBean> tickets = new ArrayList<>();

    String sql;

    if ("EMPLOYEE".equals(role)) {
        sql = "SELECT * FROM TICKETS WHERE CREATED_BY = ? "
            + "ORDER BY CREATED_AT DESC";
    } else if ("TECHNICIAN".equals(role)) {
        sql = "SELECT * FROM TICKETS "
            + "WHERE ASSIGNED_TO = ? OR ASSIGNED_TO IS NULL "
            + "ORDER BY CREATED_AT DESC";
    } else {
        return tickets;
    }

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TicketBean ticket = new TicketBean();

                ticket.setTicketId(rs.getInt("TICKET_ID"));
                ticket.setTitle(rs.getString("TITLE"));
                ticket.setDescription(rs.getString("DESCRIPTION"));
                ticket.setPriority(rs.getString("PRIORITY"));
                ticket.setStatus(rs.getString("STATUS"));
                ticket.setCreatedBy(rs.getInt("CREATED_BY"));

                int assignedTo = rs.getInt("ASSIGNED_TO");
                ticket.setAssignedTo(
                    rs.wasNull() ? null : assignedTo
                );

                ticket.setCreatedAt(rs.getTimestamp("CREATED_AT"));

                tickets.add(ticket);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return tickets;
}

public int getTicketCountByStatus(
        int userId, String role, String status) {

    String sql;

    if ("EMPLOYEE".equals(role)) {
        sql = "SELECT COUNT(*) FROM TICKETS "
            + "WHERE CREATED_BY = ? AND STATUS = ?";
    } else if ("TECHNICIAN".equals(role)) {
        sql = "SELECT COUNT(*) FROM TICKETS "
            + "WHERE (ASSIGNED_TO = ? OR ASSIGNED_TO IS NULL) "
            + "AND STATUS = ?";
    } else {
        return 0;
    }

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setString(2, status);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return 0;
}


}