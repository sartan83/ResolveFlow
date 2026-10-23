
package com.resolveflow.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.resolveflow.service.TicketService;

@WebServlet("/updateTicketStatus")
public class UpdateTicketStatusServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TicketService ticketService =
            new TicketService();

    private static final List<String> ALLOWED_STATUSES =
            Arrays.asList(
                    "OPEN",
                    "IN_PROGRESS",
                    "RESOLVED",
                    "CLOSED");

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Check login
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null
                || session.getAttribute("userRole") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // 2. Allow only technicians
        Object roleObject = session.getAttribute("userRole");

        if (!(roleObject instanceof String)
                || !"TECHNICIAN".equals(roleObject)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only technicians can update ticket status.");
            return;
        }

        try {
            // 3. Validate ticket ID
            String ticketIdParam =
                    request.getParameter("ticketId");

            if (ticketIdParam == null
                    || ticketIdParam.trim().isEmpty()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Ticket ID is required.");
                return;
            }

            int ticketId = Integer.parseInt(
                    ticketIdParam.trim());

            if (ticketId <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Ticket ID must be a positive number.");
                return;
            }

            // 4. Validate requested status
            String status = request.getParameter("status");

            if (status == null
                    || !ALLOWED_STATUSES.contains(status.trim())) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid ticket status.");
                return;
            }

            status = status.trim();

            // 5. Update ticket status
            boolean updated =
                    ticketService.updateTicketStatus(
                            ticketId, status);

            if (updated) {
                response.sendRedirect(
                        request.getContextPath() + "/ticketList");
            } else {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Unable to update ticket status. Check the ticket ID.");
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Ticket ID must be a valid number.");
        }
    }
}
