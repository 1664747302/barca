package com.barca.mapper;

import com.barca.dto.MatchCommentInfoDTO;
import com.barca.entity.MatchComment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MatchCommentMapper {

    int insert(MatchComment matchComment);

    int deleteById(Integer id);

    MatchComment selectById(Integer id);

    MatchCommentInfoDTO selectInfoById(Integer id);

    List<MatchCommentInfoDTO> selectInfoByMatchId(Integer matchId);
}
