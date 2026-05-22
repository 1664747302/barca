package com.barca.dto;

import com.barca.entity.Player;

import java.time.LocalDateTime;
import java.util.List;

public class MatchInfoDTO {

    private Integer id;
    private String opponent;
    private LocalDateTime matchTime;
    private String competition;
    private Integer barcaScore;
    private Integer opponentScore;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<Player> players;
    private List<MatchCommentInfoDTO> comments;
    private List<PlayerRatingInfoDTO> ratings;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOpponent() {
        return opponent;
    }

    public void setOpponent(String opponent) {
        this.opponent = opponent;
    }

    public LocalDateTime getMatchTime() {
        return matchTime;
    }

    public void setMatchTime(LocalDateTime matchTime) {
        this.matchTime = matchTime;
    }

    public String getCompetition() {
        return competition;
    }

    public void setCompetition(String competition) {
        this.competition = competition;
    }

    public Integer getBarcaScore() {
        return barcaScore;
    }

    public void setBarcaScore(Integer barcaScore) {
        this.barcaScore = barcaScore;
    }

    public Integer getOpponentScore() {
        return opponentScore;
    }

    public void setOpponentScore(Integer opponentScore) {
        this.opponentScore = opponentScore;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public List<MatchCommentInfoDTO> getComments() {
        return comments;
    }

    public void setComments(List<MatchCommentInfoDTO> comments) {
        this.comments = comments;
    }

    public List<PlayerRatingInfoDTO> getRatings() {
        return ratings;
    }

    public void setRatings(List<PlayerRatingInfoDTO> ratings) {
        this.ratings = ratings;
    }
}
