
package com.resolveflow.controller;

import java.io.IOException;
import java.util.List;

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

@WebServlet("/addTicketComment")
public class AddTicketCommentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TicketCommentService commentService =
            new TicketCommentService();

    private TicketService ticketService =
            new TicketService();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // 1. Check login
        if (session == null
                || session.getAttribute("userId") == null
                || session.getAttribute("userRole") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // 2. Validate user ID and role
        Object userIdObject = session.getAttribute("userId");
        Object userRoleObject = session.getAttribute("userRole");

        if (!(userIdObject instanceof Integer)
                || !(userRoleObject instanceof String)) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid session. Please log in again.");
            return;
        }

        int userId = (Integer) userIdObject;
        String userRole = (String) userRoleObject;

        if (!"EMPLOYEE".equals(userRole)
                && !"TECHNICIAN".equals(userRole)) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not allowed to add comments.");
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

            // 4. Validate comment text
            String commentText =
                    request.getParameter("commentText");

            if (commentText == null
                    || commentText.trim().isEmpty()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Comment cannot be empty.");
                return;
            }

            commentText = commentText.trim();

            if (commentText.length() > 1000) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Comment cannot exceed 1000 characters.");
                return;
            }

            // 5. Check whether the user can access this ticket
            List<TicketBean> tickets =
                    ticketService.getTicketsByUser(
                            userId, userRole);

            boolean ticketAccessible = false;

            if (tickets != null) {
                for (TicketBean ticket : tickets) {
                    if (ticket.getTicketId() == ticketId) {
                        ticketAccessible = true;
                        break;
                    }
                }
            }

            if (!ticketAccessible) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You cannot comment on this ticket.");
                return;
            }

            // 6. Create and save the comment
            TicketCommentBean comment =
                    new TicketCommentBean();

            comment.setTicketId(ticketId);
            comment.setUserId(userId);
            comment.setCommentText(commentText);

            boolean added =
                    commentService.addComment(comment);

            if (added) {
                response.sendRedirect(
                        request.getContextPath() + "/ticketList");
            } else {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Unable to add comment.");
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Ticket ID must be a valid number.");
        }
    }
}
