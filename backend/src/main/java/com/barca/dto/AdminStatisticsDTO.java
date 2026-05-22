package com.barca.dto;

public class AdminStatisticsDTO {

    private Long userTotal;
    private Long postTotal;
    private Long commentTotal;
    private Long noticeTotal;

    public Long getUserTotal() {
        return userTotal;
    }

    public void setUserTotal(Long userTotal) {
        this.userTotal = userTotal;
    }

    public Long getPostTotal() {
        return postTotal;
    }

    public void setPostTotal(Long postTotal) {
        this.postTotal = postTotal;
    }

    public Long getCommentTotal() {
        return commentTotal;
    }

    public void setCommentTotal(Long commentTotal) {
        this.commentTotal = commentTotal;
    }

    public Long getNoticeTotal() {
        return noticeTotal;
    }

    public void setNoticeTotal(Long noticeTotal) {
        this.noticeTotal = noticeTotal;
    }
}
