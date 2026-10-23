
package com.resolveflow.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.resolveflow.model.TicketCommentBean;
import com.resolveflow.util.DBConnection;

public class TicketCommentDAO {

    public boolean addComment(TicketCommentBean comment) {

        String sql = "INSERT INTO TICKET_COMMENTS "
                + "(TICKET_ID, USER_ID, COMMENT_TEXT) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, comment.getTicketId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getCommentText());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

public List<TicketCommentBean> getCommentsByTicketId(int ticketId) {

    List<TicketCommentBean> comments = new ArrayList<>();

    String sql = "SELECT COMMENT_ID, TICKET_ID, USER_ID, "
            + "COMMENT_TEXT, COMMENTED_AT "
            + "FROM TICKET_COMMENTS "
            + "WHERE TICKET_ID = ? "
            + "ORDER BY COMMENTED_AT ASC";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, ticketId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TicketCommentBean comment = new TicketCommentBean();

                comment.setCommentId(rs.getInt("COMMENT_ID"));
                comment.setTicketId(rs.getInt("TICKET_ID"));
                comment.setUserId(rs.getInt("USER_ID"));
                comment.setCommentText(rs.getString("COMMENT_TEXT"));
                comment.setCommentedAt(rs.getTimestamp("COMMENTED_AT"));

                comments.add(comment);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return comments;
}

}
