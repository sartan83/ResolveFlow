<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Create Ticket | ResolveFlow</title>
</head>
<body>

    <h2>ResolveFlow - Create IT Support Ticket</h2>

    <form action="${pageContext.request.contextPath}/createTicket"
          method="post">

        <label>Ticket Title:</label><br>
        <input type="text" name="title" required maxlength="200">
        <br><br>

        <label>Description:</label><br>
        <textarea name="description" rows="5" cols="40"
                  maxlength="1000"></textarea>
        <br><br>

        <label>Priority:</label><br>
        <select name="priority">
            <option value="LOW">Low</option>
            <option value="MEDIUM" selected>Medium</option>
            <option value="HIGH">High</option>
            <option value="CRITICAL">Critical</option>
        </select>
        <br><br>

        <button type="submit">Submit Ticket</button>

    </form>

</body>
</html>