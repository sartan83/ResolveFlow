
package com.resolveflow.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.resolveflow.service.TicketService;

@WebServlet("/assignTicket")
public class AssignTicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TicketService ticketService =
            new TicketService();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Check login and session attributes
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null
                || session.getAttribute("userRole") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        Object roleObject = session.getAttribute("userRole");

        if (!(roleObject instanceof String)
                || !"TECHNICIAN".equals(roleObject)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only technicians can assign tickets.");
            return;
        }

        try {
            // 2. Read request parameters
            String ticketIdParam =
                    request.getParameter("ticketId");

            String technicianIdParam =
                    request.getParameter("technicianId");

            // 3. Validate required fields
            if (ticketIdParam == null
                    || ticketIdParam.trim().isEmpty()
                    || technicianIdParam == null
                    || technicianIdParam.trim().isEmpty()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Ticket ID and technician ID are required.");
                return;
            }

            // 4. Convert IDs to integers
            int ticketId = Integer.parseInt(
                    ticketIdParam.trim());

            int technicianId = Integer.parseInt(
                    technicianIdParam.trim());

            // 5. Validate positive IDs
            if (ticketId <= 0 || technicianId <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "IDs must be positive numbers.");
                return;
            }

            // 6. Assign ticket
            boolean assigned = ticketService.assignTicket(
                    ticketId, technicianId);

            if (assigned) {
                response.sendRedirect(
                        request.getContextPath() + "/ticketList");
            } else {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Assignment failed. Verify that the ticket and technician exist.");
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Ticket ID and technician ID must be valid numbers.");
        }
    }
}
