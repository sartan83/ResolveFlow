
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>ResolveFlow | Login</title>

<style>
    * {
        box-sizing: border-box;
    }

    body {
        margin: 0;
        font-family: Arial, sans-serif;
        background: #f1f4f9;
        min-height: 100vh;
        display: flex;
        justify-content: center;
        align-items: center;
    }

    .login-card {
        width: 360px;
        max-width: 92%;
        padding: 32px;
        background: white;
        border-radius: 12px;
        box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
    }

    h1 {
        margin: 0 0 8px;
        color: #294c88;
        text-align: center;
    }

    .subtitle {
        text-align: center;
        color: #667085;
        margin-bottom: 28px;
    }

    label {
        display: block;
        margin-bottom: 7px;
        font-weight: bold;
        font-size: 14px;
    }

    input {
        width: 100%;
        padding: 12px;
        margin-bottom: 18px;
        border: 1px solid #ccd3df;
        border-radius: 6px;
        font-size: 14px;
    }

    input:focus {
        outline: 2px solid #b7cafa;
        border-color: #3159a5;
    }

    button {
        width: 100%;
        padding: 12px;
        background: #3159a5;
        color: white;
        border: none;
        border-radius: 6px;
        font-size: 15px;
        font-weight: bold;
        cursor: pointer;
    }

    button:hover {
        background: #244681;
    }

    .error {
        color: #b42318;
        text-align: center;
        margin-bottom: 15px;
    }
</style>
</head>

<body>

<div class="login-card">
    <h1>ResolveFlow</h1>
    <p class="subtitle">Smart IT Service Desk</p>

    <% if ("1".equals(request.getParameter("error"))) { %>
        <p class="error">Invalid email or password.</p>
    <% } %>
    <% if (request.getAttribute("errorMessage") != null) { %>
    <p style="color: red; text-align: center;">
        <%= request.getAttribute("errorMessage") %>
    </p>
<% } %>

    <form action="login" method="post">
        <label for="email">Email Address</label>
        <input type="email" id="email" name="email"
               placeholder="Enter your email"
               autocomplete="username" required>

        <label for="password">Password</label>
        <input type="password" id="password" name="password"
               placeholder="Enter your password"
               autocomplete="current-password" required>

        <button type="submit">Login</button>
    </form>
</div>

</body>
</html>
