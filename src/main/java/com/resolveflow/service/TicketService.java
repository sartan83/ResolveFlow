package com.resolveflow.service;

import java.util.List;

import com.resolveflow.dao.TicketDAO;
import com.resolveflow.model.TicketBean;

public class TicketService {

    private TicketDAO ticketDAO = new TicketDAO();

    public boolean createTicket(TicketBean ticket) {

        if (ticket.getTitle() == null
                || ticket.getTitle().trim().isEmpty()) {
            return false;
        }

        if (ticket.getCreatedBy() <= 0) {
            return false;
        }

        if (ticket.getPriority() == null
                || !(ticket.getPriority().equals("LOW")
                || ticket.getPriority().equals("MEDIUM")
                || ticket.getPriority().equals("HIGH")
                || ticket.getPriority().equals("CRITICAL"))) {
            ticket.setPriority("MEDIUM");
        }

        return ticketDAO.createTicket(ticket);
    }
    public List<TicketBean> getAllTickets() {
        return ticketDAO.getAllTickets();
    }
    public boolean assignTicket(int ticketId, int technicianId) {
        if (ticketId <= 0 || technicianId <= 0) {
            return false;
        }

        return ticketDAO.assignTicket(ticketId, technicianId);
    }

public boolean updateTicketStatus(int ticketId, String status) {
    if (ticketId <= 0 || status == null) {
        return false;
    }

    if (!status.equals("OPEN")
            && !status.equals("IN_PROGRESS")
            && !status.equals("RESOLVED")
            && !status.equals("CLOSED")) {
        return false;
    }

    return ticketDAO.updateTicketStatus(ticketId, status);
}
public List<TicketBean> filterTickets(String status, String priority) {

    if (status != null && status.trim().isEmpty()) {
        status = null;
    }

    if (priority != null && priority.trim().isEmpty()) {
        priority = null;
    }

    return ticketDAO.filterTickets(status, priority);
}

public List<TicketBean> getTicketsByUser(int userId, String role) {
    return ticketDAO.getTicketsByUser(userId, role);
}

public int getTicketCountByStatus(
        int userId, String role, String status) {

    return ticketDAO.getTicketCountByStatus(
            userId, role, status);
}

}