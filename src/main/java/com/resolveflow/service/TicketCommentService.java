
package com.resolveflow.service;

import java.util.List;

import com.resolveflow.dao.TicketCommentDAO;
import com.resolveflow.model.TicketCommentBean;

public class TicketCommentService {

    private TicketCommentDAO commentDAO = new TicketCommentDAO();

    public boolean addComment(TicketCommentBean comment) {

        if (comment == null
                || comment.getTicketId() <= 0
                || comment.getUserId() <= 0
                || comment.getCommentText() == null
                || comment.getCommentText().trim().isEmpty()) {
            return false;
        }

        if (comment.getCommentText().trim().length() > 1000) {
            return false;
        }

        comment.setCommentText(comment.getCommentText().trim());

        return commentDAO.addComment(comment);
    }

public List<TicketCommentBean> getCommentsByTicketId(int ticketId) {
    if (ticketId <= 0) {
        return new java.util.ArrayList<>();
    }

    return commentDAO.getCommentsByTicketId(ticketId);
}

}
