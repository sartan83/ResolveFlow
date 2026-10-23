
package com.resolveflow.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.resolveflow.model.TicketBean;
import com.resolveflow.service.TicketService;

@WebServlet("/createTicket")
public class CreateTicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TicketService ticketService = new TicketService();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1: Check login
        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // Step 2: Check employee role
        String userRole = (String) session.getAttribute("userRole");

        if (!"EMPLOYEE".equals(userRole)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only employees can create tickets.");
            return;
        }

        // Step 3: Read and trim input
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority");

        if (title != null) {
            title = title.trim();
        }

        if (description != null) {
            description = description.trim();
        }

        // Step 4: Validate required fields
        if (title == null || title.isEmpty()
                || description == null || description.isEmpty()
                || priority == null || priority.trim().isEmpty()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Title, description, and priority are required.");
            return;
        }

        // Step 5: Validate maximum lengths
        if (title.length() > 150 || description.length() > 1000) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Title must be at most 150 characters and "
                    + "description at most 1000 characters.");
            return;
        }

        // Step 6: Validate priority against allowed values
        priority = priority.trim().toUpperCase();

        if (!"LOW".equals(priority)
                && !"MEDIUM".equals(priority)
                && !"HIGH".equals(priority)) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid priority. Choose LOW, MEDIUM, or HIGH.");
            return;
        }

        // Step 7: Create the ticket
        TicketBean ticket = new TicketBean();

        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setPriority(priority);

        int createdBy = (Integer) session.getAttribute("userId");
        ticket.setCreatedBy(createdBy);

        boolean created = ticketService.createTicket(ticket);

        // Step 8: Return the result
        if (created) {
            response.sendRedirect(
                    request.getContextPath() + "/ticketList");
        } else {
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ticket creation failed. Please try again.");
        }
    }
}
