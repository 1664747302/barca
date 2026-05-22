package com.barca.service;

import com.barca.dto.MatchCommentDTO;
import com.barca.dto.MatchCommentInfoDTO;
import com.barca.dto.MatchInfoDTO;
import com.barca.dto.MatchRecordDTO;
import com.barca.dto.PageResult;
import com.barca.dto.PlayerRatingDTO;
import com.barca.dto.PlayerRatingInfoDTO;
import com.barca.entity.MatchRecord;
import com.barca.utils.Result;

import java.util.List;

public interface MatchRecordService {

    Result<PageResult<MatchRecord>> list(Integer pageNum, Integer pageSize);

    Result<MatchInfoDTO> getDetail(Integer id, Integer userId);

    Result<MatchInfoDTO> create(MatchRecordDTO matchRecordDTO);

    Result<MatchInfoDTO> update(Integer id, MatchRecordDTO matchRecordDTO);

    Result<Void> delete(Integer id, Integer userId, String role);

    Result<List<MatchCommentInfoDTO>> listComments(Integer matchId);

    Result<MatchCommentInfoDTO> createComment(Integer matchId, MatchCommentDTO matchCommentDTO);

    Result<Void> deleteComment(Integer commentId, Integer userId, String role);

    Result<Void> saveRating(Integer matchId, PlayerRatingDTO playerRatingDTO);

    Result<List<PlayerRatingInfoDTO>> listRatings(Integer matchId, Integer userId);
}
