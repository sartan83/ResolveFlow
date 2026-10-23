
package com.resolveflow.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.resolveflow.model.TicketBean;
import com.resolveflow.model.TicketCommentBean;
import com.resolveflow.service.TicketCommentService;
import com.resolveflow.service.TicketService;

@WebServlet("/ticketList")
public class TicketListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TicketService ticketService = new TicketService();

    private TicketCommentService commentService =
            new TicketCommentService();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1: Check whether the user is logged in
        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // Step 2: Validate the user's role
        String userRole =
                (String) session.getAttribute("userRole");

        if (!"EMPLOYEE".equals(userRole)
                && !"TECHNICIAN".equals(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to access this dashboard.");
            return;
        }

        // Step 3: Get the logged-in user's ID
        int userId = (Integer) session.getAttribute("userId");

        // Step 4: Read search and filter parameters
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");
        String keyword = request.getParameter("keyword");

        if (status != null) {
            status = status.trim();
        }

        if (priority != null) {
            priority = priority.trim();
        }

        if (keyword == null) {
            keyword = "";
        }

        keyword = keyword.trim().toLowerCase();

        // Step 5: Fetch tickets visible to this user
        List<TicketBean> tickets =
                ticketService.getTicketsByUser(userId, userRole);

        // Step 6: Apply the status filter
        if (status != null && !status.isEmpty()) {
            String selectedStatus = status;

            tickets.removeIf(ticket ->
                    ticket.getStatus() == null ||
                    !selectedStatus.equalsIgnoreCase(
                            ticket.getStatus()));
        }

        // Step 7: Apply the priority filter
        if (priority != null && !priority.isEmpty()) {
            String selectedPriority = priority;

            tickets.removeIf(ticket ->
                    ticket.getPriority() == null ||
                    !selectedPriority.equalsIgnoreCase(
                            ticket.getPriority()));
        }

        // Step 8: Search ticket title and description
        if (!keyword.isEmpty()) {
            String searchText = keyword;

            tickets.removeIf(ticket -> {

                String title = ticket.getTitle();
                String description = ticket.getDescription();

                boolean titleMatches =
                        title != null &&
                        title.toLowerCase().contains(searchText);

                boolean descriptionMatches =
                        description != null &&
                        description.toLowerCase().contains(searchText);

                return !titleMatches && !descriptionMatches;
            });
        }

        // Step 9: Fetch comments for displayed tickets
        Map<Integer, List<TicketCommentBean>> commentsByTicket =
                new HashMap<>();

        for (TicketBean ticket : tickets) {
            commentsByTicket.put(
                    ticket.getTicketId(),
                    commentService.getCommentsByTicketId(
                            ticket.getTicketId())
            );
        }

        // Step 10: Calculate dashboard summary counts
        // Counts remain independent of the selected filters.
        int openCount = ticketService.getTicketCountByStatus(
                userId, userRole, "OPEN");

        int inProgressCount = ticketService.getTicketCountByStatus(
                userId, userRole, "IN_PROGRESS");

        int resolvedCount = ticketService.getTicketCountByStatus(
                userId, userRole, "RESOLVED");

        // Step 11: Send data to the JSP
        request.setAttribute("tickets", tickets);
        request.setAttribute("commentsByTicket", commentsByTicket);

        request.setAttribute("openCount", openCount);
        request.setAttribute("inProgressCount", inProgressCount);
        request.setAttribute("resolvedCount", resolvedCount);

        // Preserve search and filter selections in the JSP
        request.setAttribute("selectedStatus",
                status == null ? "" : status);

        request.setAttribute("selectedPriority",
                priority == null ? "" : priority);

        request.setAttribute("keyword", keyword);

        // Step 12: Display the dashboard
        request.getRequestDispatcher("/ticket-list.jsp")
                .forward(request, response);
    }
}
