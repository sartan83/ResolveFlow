
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Map" %>
<%@ page import="com.resolveflow.model.TicketBean" %>
<%@ page import="com.resolveflow.model.TicketCommentBean" %>

<%!
    // Escape untrusted text before displaying it in HTML.
    public String escapeHtml(Object value) {
        if (value == null) {
            return "";
        }

        String text = String.valueOf(value);
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            switch (c) {
                case '&': result.append("&amp;"); break;
                case '<': result.append("&lt;"); break;
                case '>': result.append("&gt;"); break;
                case '"': result.append("&quot;"); break;
                case '\'': result.append("&#x27;"); break;
                default: result.append(c);
            }
        }

        return result.toString();
    }
%>

<%
    Integer userId = (Integer) session.getAttribute("userId");
    String userRole = (String) session.getAttribute("userRole");
    String userName = (String) session.getAttribute("userName");

    if (userId == null || userRole == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    if (!"EMPLOYEE".equals(userRole)
            && !"TECHNICIAN".equals(userRole)) {
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return;
    }

    List<TicketBean> tickets =
        (List<TicketBean>) request.getAttribute("tickets");

    Map<Integer, List<TicketCommentBean>> commentsByTicket =
        (Map<Integer, List<TicketCommentBean>>)
            request.getAttribute("commentsByTicket");

    String selectedStatus = request.getParameter("status");
    String selectedPriority = request.getParameter("priority");
    String keyword = request.getParameter("keyword");

    if (selectedStatus == null) selectedStatus = "";
    if (selectedPriority == null) selectedPriority = "";
    if (keyword == null) keyword = "";

    Object openCount = request.getAttribute("openCount");
    Object inProgressCount = request.getAttribute("inProgressCount");
    Object resolvedCount = request.getAttribute("resolvedCount");
%>

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>ResolveFlow | Ticket Dashboard</title>

<style>
* {
    box-sizing: border-box;
}

body {
    margin: 0;
    padding: 25px;
    font-family: Arial, sans-serif;
    background: #f4f6fa;
    color: #263247;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
    margin-bottom: 25px;
}

h1 {
    margin: 0 0 5px;
    color: #243b64;
}

h3 {
    margin-top: 0;
}

.subtitle {
    color: #667085;
    margin: 0;
}

.panel {
    background: white;
    padding: 20px;
    border-radius: 10px;
    margin-bottom: 22px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.summary-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 18px;
    margin-bottom: 22px;
}

.summary-card {
    background: white;
    padding: 20px;
    border-radius: 10px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.summary-card p {
    color: #667085;
    margin: 0 0 10px;
}

.summary-card h2 {
    margin: 0;
    color: #3159a5;
    font-size: 28px;
}

.filters {
    display: flex;
    align-items: end;
    flex-wrap: wrap;
    gap: 15px;
}

.field {
    display: flex;
    flex-direction: column;
    gap: 7px;
    flex: 1;
    min-width: 150px;
}

label {
    font-weight: bold;
    font-size: 13px;
}

select,
input,
textarea {
    padding: 9px;
    border: 1px solid #ccd3df;
    border-radius: 5px;
    font-size: 14px;
    max-width: 100%;
}

button,
.link-button {
    display: inline-block;
    border: none;
    border-radius: 5px;
    padding: 10px 13px;
    cursor: pointer;
    text-decoration: none;
    font-size: 13px;
    font-weight: bold;
}

.primary {
    background: #3159a5;
    color: white;
}

.secondary {
    background: #e9edf5;
    color: #263247;
}

.logout-button {
    background: #dc3545;
    color: white;
    padding: 11px 18px;
    border-radius: 6px;
    text-decoration: none;
    font-weight: bold;
}

.table-wrapper {
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
    background: white;
}

th,
td {
    padding: 13px;
    border-bottom: 1px solid #e7eaf0;
    text-align: left;
    vertical-align: top;
    font-size: 13px;
}

th {
    background: #edf1f8;
    color: #263c63;
    white-space: nowrap;
}

.ticket-title {
    font-weight: bold;
    min-width: 160px;
}

.description {
    min-width: 180px;
    overflow-wrap: anywhere;
}

.action-form {
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-width: 130px;
}

.comments {
    min-width: 240px;
}

.comment {
    background: #f5f7fb;
    border-radius: 6px;
    padding: 10px;
    margin-bottom: 9px;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
}

.comment-meta {
    font-size: 11px;
    color: #667085;
    margin-top: 6px;
}

.comment-form {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin-top: 12px;
}

textarea {
    min-height: 65px;
    resize: vertical;
}

.priority-high {
    color: #b42318;
    font-weight: bold;
}

.priority-medium {
    color: #b54708;
    font-weight: bold;
}

.priority-low {
    color: #027a48;
    font-weight: bold;
}

.empty {
    text-align: center;
    padding: 25px;
    color: #667085;
}

@media (max-width: 700px) {
    body {
        padding: 12px;
    }

    .summary-grid {
        grid-template-columns: 1fr;
    }

    .filters {
        align-items: stretch;
    }

    .field {
        width: 100%;
    }
}
</style>
</head>

<body>

<div class="header">
    <div>
        <h1>ResolveFlow</h1>
        <p class="subtitle">Smart IT Service Desk — Ticket Dashboard</p>
        <% if (userName != null) { %>
            <p>Welcome, <strong><%= escapeHtml(userName) %></strong>
            (<%= escapeHtml(userRole) %>)</p>
        <% } %>
    </div>

    <a href="<%= request.getContextPath() %>/logout"
       class="logout-button"
       onclick="return confirm('Are you sure you want to logout?');">
        Logout
    </a>
</div>

<!-- Dashboard summary cards -->
<div class="summary-grid">
    <div class="summary-card">
        <p>Open Tickets</p>
        <h2><%= escapeHtml(openCount == null ? 0 : openCount) %></h2>
    </div>

    <div class="summary-card">
        <p>In Progress</p>
        <h2><%= escapeHtml(inProgressCount == null ? 0 : inProgressCount) %></h2>
    </div>

    <div class="summary-card">
        <p>Resolved Tickets</p>
        <h2><%= escapeHtml(resolvedCount == null ? 0 : resolvedCount) %></h2>
    </div>
</div>

<!-- Employee-only ticket creation -->
<% if ("EMPLOYEE".equals(userRole)) { %>
<div class="panel">
    <h3>Create New Ticket</h3>

    <form action="<%= request.getContextPath() %>/createTicket"
          method="post"
          class="filters">

        <div class="field">
            <label for="title">Ticket Title</label>
            <input type="text"
                   id="title"
                   name="title"
                   maxlength="150"
                   required>
        </div>

        <div class="field">
            <label for="description">Description</label>
            <input type="text"
                   id="description"
                   name="description"
                   maxlength="1000"
                   required>
        </div>

        <div class="field">
            <label for="newPriority">Priority</label>
            <select id="newPriority" name="priority" required>
                <option value="LOW">Low</option>
                <option value="MEDIUM" selected>Medium</option>
                <option value="HIGH">High</option>
            </select>
        </div>

        <button type="submit" class="primary">Create Ticket</button>
    </form>
</div>
<% } %>

<!-- Search and filters -->
<div class="panel">
    <h3>Search and Filter Tickets</h3>

    <form action="<%= request.getContextPath() %>/ticketList"
          method="get"
          class="filters">

        <div class="field">
            <label for="keyword">Search by keyword</label>
            <input type="text"
                   id="keyword"
                   name="keyword"
                   maxlength="100"
                   placeholder="Search title or description"
                   value="<%= escapeHtml(keyword) %>">
        </div>

        <div class="field">
            <label for="status">Status</label>
            <select name="status" id="status">
                <option value=""
                    <%= selectedStatus.isEmpty() ? "selected" : "" %>>
                    All Statuses
                </option>
                <option value="OPEN"
                    <%= "OPEN".equals(selectedStatus) ? "selected" : "" %>>
                    Open
                </option>
                <option value="IN_PROGRESS"
                    <%= "IN_PROGRESS".equals(selectedStatus) ? "selected" : "" %>>
                    In Progress
                </option>
                <option value="RESOLVED"
                    <%= "RESOLVED".equals(selectedStatus) ? "selected" : "" %>>
                    Resolved
                </option>
                <option value="CLOSED"
                    <%= "CLOSED".equals(selectedStatus) ? "selected" : "" %>>
                    Closed
                </option>
            </select>
        </div>

        <div class="field">
            <label for="priority">Priority</label>
            <select name="priority" id="priority">
                <option value=""
                    <%= selectedPriority.isEmpty() ? "selected" : "" %>>
                    All Priorities
                </option>
                <option value="LOW"
                    <%= "LOW".equals(selectedPriority) ? "selected" : "" %>>
                    Low
                </option>
                <option value="MEDIUM"
                    <%= "MEDIUM".equals(selectedPriority) ? "selected" : "" %>>
                    Medium
                </option>
                <option value="HIGH"
                    <%= "HIGH".equals(selectedPriority) ? "selected" : "" %>>
                    High
                </option>
            </select>
        </div>

        <button type="submit" class="primary">Apply Filters</button>

        <a href="<%= request.getContextPath() %>/ticketList"
           class="link-button secondary">
            Clear Filters
        </a>
    </form>
</div>

<!-- Ticket table -->
<div class="panel">
    <h3>Support Tickets</h3>

    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Description</th>
                    <th>Priority</th>
                    <th>Status</th>
                    <th>Created By</th>
                    <th>Assigned To</th>

                    <% if ("TECHNICIAN".equals(userRole)) { %>
                        <th>Assign Technician</th>
                        <th>Update Status</th>
                    <% } %>

                    <th>Ticket Comments</th>
                </tr>
            </thead>

            <tbody>
            <% if (tickets != null && !tickets.isEmpty()) {
                   for (TicketBean ticket : tickets) {
                       List<TicketCommentBean> ticketComments =
                           commentsByTicket == null
                               ? null
                               : commentsByTicket.get(ticket.getTicketId());
            %>
                <tr>
                    <td><%= ticket.getTicketId() %></td>

                    <td class="ticket-title">
                        <%= escapeHtml(ticket.getTitle()) %>
                    </td>

                    <td class="description">
                        <%= escapeHtml(ticket.getDescription()) %>
                    </td>

                    <td>
                        <span class="<%=
                            "HIGH".equals(ticket.getPriority())
                                ? "priority-high"
                                : "MEDIUM".equals(ticket.getPriority())
                                    ? "priority-medium"
                                    : "priority-low"
                        %>">
                            <%= escapeHtml(ticket.getPriority()) %>
                        </span>
                    </td>

                    <td>
                        <%= escapeHtml(ticket.getStatus()) %>
                    </td>

                    <td>
                        <%= ticket.getCreatedBy() %>
                    </td>

                    <td>
                        <%= ticket.getAssignedTo() == null
                            ? "Unassigned"
                            : ticket.getAssignedTo() %>
                    </td>

                    <% if ("TECHNICIAN".equals(userRole)) { %>

                    <td>
                        <form action="<%= request.getContextPath() %>/assignTicket"
                              method="post"
                              class="action-form">

                            <input type="hidden"
                                   name="ticketId"
                                   value="<%= ticket.getTicketId() %>">

                            <input type="number"
                                   name="technicianId"
                                   min="1"
                                   placeholder="Technician ID"
                                   value="<%= ticket.getAssignedTo() == null
                                       ? ""
                                       : ticket.getAssignedTo() %>"
                                   required>

                            <button type="submit" class="primary">
                                Assign
                            </button>
                        </form>
                    </td>

                    <td>
                        <form action="<%= request.getContextPath() %>/updateTicketStatus"
                              method="post"
                              class="action-form">

                            <input type="hidden"
                                   name="ticketId"
                                   value="<%= ticket.getTicketId() %>">

                            <select name="status" required>
                                <option value="OPEN"
                                    <%= "OPEN".equals(ticket.getStatus())
                                        ? "selected" : "" %>>
                                    Open
                                </option>

                                <option value="IN_PROGRESS"
                                    <%= "IN_PROGRESS".equals(ticket.getStatus())
                                        ? "selected" : "" %>>
                                    In Progress
                                </option>

                                <option value="RESOLVED"
                                    <%= "RESOLVED".equals(ticket.getStatus())
                                        ? "selected" : "" %>>
                                    Resolved
                                </option>

                                <option value="CLOSED"
                                    <%= "CLOSED".equals(ticket.getStatus())
                                        ? "selected" : "" %>>
                                    Closed
                                </option>
                            </select>

                            <button type="submit" class="primary">
                                Update Status
                            </button>
                        </form>
                    </td>

                    <% } %>

                    <td class="comments">

                        <% if (ticketComments != null
                                && !ticketComments.isEmpty()) {
                               for (TicketCommentBean comment : ticketComments) {
                        %>

                            <div class="comment">
                                <strong>
                                    User <%= comment.getUserId() %>:
                                </strong>

                                <%= escapeHtml(comment.getCommentText()) %>

                                <div class="comment-meta">
                                    <%= escapeHtml(comment.getCommentedAt()) %>
                                </div>
                            </div>

                        <%     }
                           } else { %>

                            <p>No comments yet.</p>

                        <% } %>

                        <form action="<%= request.getContextPath() %>/addTicketComment"
                              method="post"
                              class="comment-form">

                            <input type="hidden"
                                   name="ticketId"
                                   value="<%= ticket.getTicketId() %>">

                            <textarea name="commentText"
                                      maxlength="1000"
                                      placeholder="Add a comment..."
                                      required></textarea>

                            <button type="submit" class="primary">
                                Add Comment
                            </button>
                        </form>

                    </td>
                </tr>

            <%     }
               } else { %>

                <tr>
                    <td colspan="<%= "TECHNICIAN".equals(userRole) ? 9 : 7 %>"
                        class="empty">
                        No tickets found for the selected filters.
                    </td>
                </tr>

            <% } %>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>
