package com.barca.service;

import com.barca.dto.MatchCommentDTO;
import com.barca.dto.MatchInfoDTO;
import com.barca.dto.PlayerRatingDTO;
import com.barca.entity.MatchComment;
import com.barca.entity.MatchRecord;
import com.barca.entity.PlayerRating;
import com.barca.entity.User;
import com.barca.mapper.MatchCommentMapper;
import com.barca.mapper.MatchPlayerMapper;
import com.barca.mapper.MatchRecordMapper;
import com.barca.mapper.PlayerMapper;
import com.barca.mapper.PlayerRatingMapper;
import com.barca.mapper.UserMapper;
import com.barca.serviceImpl.MatchRecordServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MatchRecordServiceImplTest {

    @Test
    void getDetailReturnsMatchPlayersCommentsAndRatingsForCurrentUser() {
        MatchRecordMapper matchRecordMapper = mock(MatchRecordMapper.class);
        MatchPlayerMapper matchPlayerMapper = mock(MatchPlayerMapper.class);
        PlayerMapper playerMapper = mock(PlayerMapper.class);
        MatchCommentMapper matchCommentMapper = mock(MatchCommentMapper.class);
        PlayerRatingMapper playerRatingMapper = mock(PlayerRatingMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        MatchRecordService service = new MatchRecordServiceImpl(
                matchRecordMapper, matchPlayerMapper, playerMapper,
                matchCommentMapper, playerRatingMapper, userMapper);
        MatchRecord match = match(1);
        when(matchRecordMapper.selectById(1)).thenReturn(match);
        when(playerMapper.selectByMatchId(1)).thenReturn(List.of());
        when(matchCommentMapper.selectInfoByMatchId(1)).thenReturn(List.of());
        when(playerRatingMapper.selectAverageByMatchId(1, 2)).thenReturn(List.of());

        Result<MatchInfoDTO> result = service.getDetail(1, 2);

        assertEquals(200, result.getCode());
        assertEquals("Real Madrid", result.getData().getOpponent());
        verify(playerMapper).selectByMatchId(1);
        verify(matchCommentMapper).selectInfoByMatchId(1);
        verify(playerRatingMapper).selectAverageByMatchId(1, 2);
    }

    @Test
    void createCommentRejectsGuest() {
        MatchRecordService service = serviceWithMocks();
        MatchCommentDTO dto = new MatchCommentDTO();
        dto.setContent("great match");

        Result<?> result = service.createComment(1, dto);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void deleteCommentRejectsNormalUserDeletingOthersComment() {
        MatchCommentMapper matchCommentMapper = mock(MatchCommentMapper.class);
        MatchComment comment = new MatchComment();
        comment.setId(5);
        comment.setMatchId(1);
        comment.setUserId(2);
        when(matchCommentMapper.selectById(5)).thenReturn(comment);
        MatchRecordService service = new MatchRecordServiceImpl(
                mock(MatchRecordMapper.class), mock(MatchPlayerMapper.class), mock(PlayerMapper.class),
                matchCommentMapper, mock(PlayerRatingMapper.class), mock(UserMapper.class));

        Result<Void> result = service.deleteComment(5, 3, "user");

        assertEquals(403, result.getCode());
        verify(matchCommentMapper, never()).deleteById(5);
    }

    @Test
    void saveRatingRejectsValueOutsideOneToFive() {
        PlayerRatingMapper playerRatingMapper = mock(PlayerRatingMapper.class);
        MatchRecordService service = new MatchRecordServiceImpl(
                mock(MatchRecordMapper.class), mock(MatchPlayerMapper.class), mock(PlayerMapper.class),
                mock(MatchCommentMapper.class), playerRatingMapper, mock(UserMapper.class));
        PlayerRatingDTO dto = new PlayerRatingDTO();
        dto.setPlayerId(8);
        dto.setUserId(2);
        dto.setRating(6);

        Result<Void> result = service.saveRating(1, dto);

        assertEquals(500, result.getCode());
        verify(playerRatingMapper, never()).insert(any(PlayerRating.class));
    }

    @Test
    void saveRatingRejectsExistingUserRating() {
        PlayerRatingMapper playerRatingMapper = mock(PlayerRatingMapper.class);
        PlayerRating existing = new PlayerRating();
        existing.setId(7);
        existing.setMatchId(1);
        existing.setPlayerId(8);
        existing.setUserId(2);
        existing.setRating(3);
        when(playerRatingMapper.selectUserRating(1, 8, 2)).thenReturn(existing);
        MatchRecordService service = new MatchRecordServiceImpl(
                mock(MatchRecordMapper.class), mock(MatchPlayerMapper.class), mock(PlayerMapper.class),
                mock(MatchCommentMapper.class), playerRatingMapper, mock(UserMapper.class));
        PlayerRatingDTO dto = new PlayerRatingDTO();
        dto.setPlayerId(8);
        dto.setUserId(2);
        dto.setRating(5);

        Result<Void> result = service.saveRating(1, dto);

        assertEquals(500, result.getCode());
        assertEquals("你已经给该球员评分，不能重复评分", result.getMessage());
        verify(playerRatingMapper, never()).insert(any(PlayerRating.class));
    }

    private MatchRecordService serviceWithMocks() {
        return new MatchRecordServiceImpl(
                mock(MatchRecordMapper.class), mock(MatchPlayerMapper.class), mock(PlayerMapper.class),
                mock(MatchCommentMapper.class), mock(PlayerRatingMapper.class), mock(UserMapper.class));
    }

    private MatchRecord match(Integer id) {
        MatchRecord match = new MatchRecord();
        match.setId(id);
        match.setOpponent("Real Madrid");
        match.setCompetition("La Liga");
        match.setBarcaScore(2);
        match.setOpponentScore(1);
        match.setDescription("Clásico");
        match.setStatus(1);
        return match;
    }
}
