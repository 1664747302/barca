package com.barca.mapper;

import com.barca.entity.MatchPlayer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MatchPlayerMapper {

    int insert(MatchPlayer matchPlayer);

    int deleteByMatchId(Integer matchId);

    List<Integer> selectPlayerIdsByMatchId(Integer matchId);

    int exists(@Param("matchId") Integer matchId, @Param("playerId") Integer playerId);
}
