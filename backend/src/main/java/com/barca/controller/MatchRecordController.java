package com.barca.controller;

import com.barca.dto.MatchCommentDTO;
import com.barca.dto.MatchCommentInfoDTO;
import com.barca.dto.MatchInfoDTO;
import com.barca.dto.MatchRecordDTO;
import com.barca.dto.PageResult;
import com.barca.dto.PlayerRatingDTO;
import com.barca.dto.PlayerRatingInfoDTO;
import com.barca.entity.MatchRecord;
import com.barca.service.MatchRecordService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MatchRecordController {

    private final MatchRecordService matchRecordService;

    public MatchRecordController(MatchRecordService matchRecordService) {
        this.matchRecordService = matchRecordService;
    }

    @GetMapping("/api/matches")
    public Result<PageResult<MatchRecord>> list(@RequestParam(required = false) Integer pageNum,
                                                @RequestParam(required = false) Integer pageSize) {
        return matchRecordService.list(pageNum, pageSize);
    }

    @GetMapping("/api/matches/{id}")
    public Result<MatchInfoDTO> getDetail(@PathVariable Integer id,
                                          @RequestParam(required = false) Integer userId) {
        return matchRecordService.getDetail(id, userId);
    }

    @PostMapping("/api/admin/matches")
    public Result<MatchInfoDTO> create(@RequestBody MatchRecordDTO matchRecordDTO) {
        return matchRecordService.create(matchRecordDTO);
    }

    @PutMapping("/api/admin/matches/{id}")
    public Result<MatchInfoDTO> update(@PathVariable Integer id, @RequestBody MatchRecordDTO matchRecordDTO) {
        return matchRecordService.update(id, matchRecordDTO);
    }

    @DeleteMapping("/api/admin/matches/{id}")
    public Result<Void> delete(@PathVariable Integer id,
                               @RequestParam Integer userId,
                               @RequestParam String role) {
        return matchRecordService.delete(id, userId, role);
    }

    @GetMapping("/api/matches/{id}/comments")
    public Result<List<MatchCommentInfoDTO>> listComments(@PathVariable Integer id) {
        return matchRecordService.listComments(id);
    }

    @PostMapping("/api/matches/{id}/comments")
    public Result<MatchCommentInfoDTO> createComment(@PathVariable Integer id,
                                                     @RequestBody MatchCommentDTO matchCommentDTO) {
        return matchRecordService.createComment(id, matchCommentDTO);
    }

    @DeleteMapping("/api/matches/comments/{commentId}")
    public Result<Void> deleteComment(@PathVariable Integer commentId,
                                      @RequestParam Integer userId,
                                      @RequestParam(required = false) String role) {
        return matchRecordService.deleteComment(commentId, userId, role);
    }

    @PostMapping("/api/matches/{matchId}/ratings")
    public Result<Void> saveRating(@PathVariable Integer matchId,
                                   @RequestBody PlayerRatingDTO playerRatingDTO) {
        return matchRecordService.saveRating(matchId, playerRatingDTO);
    }

    @PostMapping("/api/matches/{matchId}/players/{playerId}/rating")
    public Result<Void> savePlayerRating(@PathVariable Integer matchId,
                                         @PathVariable Integer playerId,
                                         @RequestBody PlayerRatingDTO playerRatingDTO) {
        if (playerRatingDTO == null) {
            playerRatingDTO = new PlayerRatingDTO();
        }
        playerRatingDTO.setPlayerId(playerId);
        return matchRecordService.saveRating(matchId, playerRatingDTO);
    }

    @GetMapping("/api/matches/{matchId}/ratings")
    public Result<List<PlayerRatingInfoDTO>> listRatings(@PathVariable Integer matchId,
                                                         @RequestParam(required = false) Integer userId) {
        return matchRecordService.listRatings(matchId, userId);
    }
}
