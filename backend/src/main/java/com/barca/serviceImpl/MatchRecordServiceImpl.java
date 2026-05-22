package com.barca.serviceImpl;

import com.barca.dto.MatchCommentDTO;
import com.barca.dto.MatchCommentInfoDTO;
import com.barca.dto.MatchInfoDTO;
import com.barca.dto.MatchRecordDTO;
import com.barca.dto.PageResult;
import com.barca.dto.PlayerRatingDTO;
import com.barca.dto.PlayerRatingInfoDTO;
import com.barca.entity.MatchComment;
import com.barca.entity.MatchPlayer;
import com.barca.entity.MatchRecord;
import com.barca.entity.PlayerRating;
import com.barca.entity.User;
import com.barca.mapper.MatchCommentMapper;
import com.barca.mapper.MatchPlayerMapper;
import com.barca.mapper.MatchRecordMapper;
import com.barca.mapper.PlayerMapper;
import com.barca.mapper.PlayerRatingMapper;
import com.barca.mapper.UserMapper;
import com.barca.service.MatchRecordService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MatchRecordServiceImpl implements MatchRecordService {

    private static final String ROLE_ADMIN = "admin";
    private static final int STATUS_NORMAL = 1;
    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final MatchRecordMapper matchRecordMapper;
    private final MatchPlayerMapper matchPlayerMapper;
    private final PlayerMapper playerMapper;
    private final MatchCommentMapper matchCommentMapper;
    private final PlayerRatingMapper playerRatingMapper;
    private final UserMapper userMapper;

    public MatchRecordServiceImpl(MatchRecordMapper matchRecordMapper,
                                  MatchPlayerMapper matchPlayerMapper,
                                  PlayerMapper playerMapper,
                                  MatchCommentMapper matchCommentMapper,
                                  PlayerRatingMapper playerRatingMapper,
                                  UserMapper userMapper) {
        this.matchRecordMapper = matchRecordMapper;
        this.matchPlayerMapper = matchPlayerMapper;
        this.playerMapper = playerMapper;
        this.matchCommentMapper = matchCommentMapper;
        this.playerRatingMapper = playerRatingMapper;
        this.userMapper = userMapper;
    }

    @Override
    public Result<PageResult<MatchRecord>> list(Integer pageNum, Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? DEFAULT_PAGE_NUM : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : pageSize;
        int offset = (safePageNum - 1) * safePageSize;
        List<MatchRecord> records = matchRecordMapper.selectPage(offset, safePageSize);
        Long total = matchRecordMapper.countList();
        return Result.success(new PageResult<>(records, total, safePageNum, safePageSize));
    }

    @Override
    public Result<MatchInfoDTO> getDetail(Integer id, Integer userId) {
        if (id == null) {
            return Result.error("match id cannot be empty");
        }
        MatchRecord matchRecord = matchRecordMapper.selectById(id);
        if (matchRecord == null) {
            return Result.error("match does not exist");
        }
        return Result.success(buildDetail(matchRecord, userId));
    }

    @Override
    @Transactional
    public Result<MatchInfoDTO> create(MatchRecordDTO matchRecordDTO) {
        Result<Void> permission = checkAdmin(matchRecordDTO == null ? null : matchRecordDTO.getUserId(),
                matchRecordDTO == null ? null : matchRecordDTO.getRole());
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        Result<Void> checkResult = checkMatchData(matchRecordDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }

        MatchRecord matchRecord = new MatchRecord();
        fillMatch(matchRecord, matchRecordDTO);
        matchRecord.setStatus(STATUS_NORMAL);
        matchRecordMapper.insert(matchRecord);
        saveMatchPlayers(matchRecord.getId(), matchRecordDTO.getPlayerIds());
        return getDetail(matchRecord.getId(), matchRecordDTO.getUserId());
    }

    @Override
    @Transactional
    public Result<MatchInfoDTO> update(Integer id, MatchRecordDTO matchRecordDTO) {
        Result<Void> permission = checkAdmin(matchRecordDTO == null ? null : matchRecordDTO.getUserId(),
                matchRecordDTO == null ? null : matchRecordDTO.getRole());
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        if (id == null) {
            return Result.error("match id cannot be empty");
        }
        Result<Void> checkResult = checkMatchData(matchRecordDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }
        MatchRecord existing = matchRecordMapper.selectById(id);
        if (existing == null) {
            return Result.error("match does not exist");
        }

        fillMatch(existing, matchRecordDTO);
        matchRecordMapper.update(existing);
        matchPlayerMapper.deleteByMatchId(id);
        saveMatchPlayers(id, matchRecordDTO.getPlayerIds());
        return getDetail(id, matchRecordDTO.getUserId());
    }

    @Override
    public Result<Void> delete(Integer id, Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return permission;
        }
        if (id == null) {
            return Result.error("match id cannot be empty");
        }
        if (matchRecordMapper.selectById(id) == null) {
            return Result.error("match does not exist");
        }
        matchRecordMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<MatchCommentInfoDTO>> listComments(Integer matchId) {
        if (matchId == null) {
            return Result.error("match id cannot be empty");
        }
        return Result.success(matchCommentMapper.selectInfoByMatchId(matchId));
    }

    @Override
    public Result<MatchCommentInfoDTO> createComment(Integer matchId, MatchCommentDTO matchCommentDTO) {
        if (matchId == null) {
            return Result.error("match id cannot be empty");
        }
        if (matchCommentDTO == null || matchCommentDTO.getUserId() == null) {
            return Result.error("please login first");
        }
        if (isBlank(matchCommentDTO.getContent())) {
            return Result.error("comment content cannot be empty");
        }
        User user = userMapper.selectById(matchCommentDTO.getUserId());
        if (user == null || user.getStatus() == null || user.getStatus() != STATUS_NORMAL) {
            return Result.error("user does not exist or disabled");
        }
        if (matchRecordMapper.selectById(matchId) == null) {
            return Result.error("match does not exist");
        }

        MatchComment comment = new MatchComment();
        comment.setMatchId(matchId);
        comment.setUserId(matchCommentDTO.getUserId());
        comment.setContent(matchCommentDTO.getContent().trim());
        comment.setStatus(STATUS_NORMAL);
        matchCommentMapper.insert(comment);
        return Result.success(matchCommentMapper.selectInfoById(comment.getId()));
    }

    @Override
    public Result<Void> deleteComment(Integer commentId, Integer userId, String role) {
        if (commentId == null) {
            return Result.error("comment id cannot be empty");
        }
        if (userId == null) {
            return Result.error("user id cannot be empty");
        }
        MatchComment existing = matchCommentMapper.selectById(commentId);
        if (existing == null) {
            return Result.error("comment does not exist");
        }
        if (!ROLE_ADMIN.equals(role) && !existing.getUserId().equals(userId)) {
            return Result.error(403, "no permission to delete this comment");
        }
        matchCommentMapper.deleteById(commentId);
        return Result.success();
    }

    @Override
    public Result<Void> saveRating(Integer matchId, PlayerRatingDTO playerRatingDTO) {
        if (matchId == null) {
            return Result.error("match id cannot be empty");
        }
        if (playerRatingDTO == null || playerRatingDTO.getUserId() == null) {
            return Result.error("please login first");
        }
        if (playerRatingDTO.getPlayerId() == null) {
            return Result.error("player id cannot be empty");
        }
        if (playerRatingDTO.getRating() == null || playerRatingDTO.getRating() < 1 || playerRatingDTO.getRating() > 5) {
            return Result.error("rating must be between 1 and 5");
        }

        PlayerRating existing = playerRatingMapper.selectUserRating(matchId, playerRatingDTO.getPlayerId(),
                playerRatingDTO.getUserId());
        if (existing != null) {
            return Result.error("你已经给该球员评分，不能重复评分");
        }

        PlayerRating rating = new PlayerRating();
        rating.setMatchId(matchId);
        rating.setPlayerId(playerRatingDTO.getPlayerId());
        rating.setUserId(playerRatingDTO.getUserId());
        rating.setRating(playerRatingDTO.getRating());
        playerRatingMapper.insert(rating);
        return Result.success();
    }

    @Override
    public Result<List<PlayerRatingInfoDTO>> listRatings(Integer matchId, Integer userId) {
        if (matchId == null) {
            return Result.error("match id cannot be empty");
        }
        return Result.success(playerRatingMapper.selectAverageByMatchId(matchId, userId));
    }

    private MatchInfoDTO buildDetail(MatchRecord matchRecord, Integer userId) {
        MatchInfoDTO dto = new MatchInfoDTO();
        dto.setId(matchRecord.getId());
        dto.setOpponent(matchRecord.getOpponent());
        dto.setMatchTime(matchRecord.getMatchTime());
        dto.setCompetition(matchRecord.getCompetition());
        dto.setBarcaScore(matchRecord.getBarcaScore());
        dto.setOpponentScore(matchRecord.getOpponentScore());
        dto.setDescription(matchRecord.getDescription());
        dto.setCreateTime(matchRecord.getCreateTime());
        dto.setUpdateTime(matchRecord.getUpdateTime());
        dto.setPlayers(playerMapper.selectByMatchId(matchRecord.getId()));
        dto.setComments(matchCommentMapper.selectInfoByMatchId(matchRecord.getId()));
        dto.setRatings(playerRatingMapper.selectAverageByMatchId(matchRecord.getId(), userId));
        return dto;
    }

    private void fillMatch(MatchRecord matchRecord, MatchRecordDTO matchRecordDTO) {
        matchRecord.setOpponent(matchRecordDTO.getOpponent().trim());
        matchRecord.setMatchTime(matchRecordDTO.getMatchTime());
        matchRecord.setCompetition(matchRecordDTO.getCompetition() == null ? null : matchRecordDTO.getCompetition().trim());
        matchRecord.setBarcaScore(matchRecordDTO.getBarcaScore());
        matchRecord.setOpponentScore(matchRecordDTO.getOpponentScore());
        matchRecord.setDescription(matchRecordDTO.getDescription() == null ? null : matchRecordDTO.getDescription().trim());
    }

    private void saveMatchPlayers(Integer matchId, List<Integer> playerIds) {
        if (playerIds == null) {
            return;
        }
        for (Integer playerId : playerIds) {
            if (playerId == null) {
                continue;
            }
            MatchPlayer matchPlayer = new MatchPlayer();
            matchPlayer.setMatchId(matchId);
            matchPlayer.setPlayerId(playerId);
            matchPlayerMapper.insert(matchPlayer);
        }
    }

    private Result<Void> checkMatchData(MatchRecordDTO matchRecordDTO) {
        if (matchRecordDTO == null || isBlank(matchRecordDTO.getOpponent())) {
            return Result.error("opponent cannot be empty");
        }
        return Result.success();
    }

    private Result<Void> checkAdmin(Integer userId, String role) {
        if (userId == null || !ROLE_ADMIN.equals(role)) {
            return Result.error(403, "admin permission required");
        }
        return Result.success();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
