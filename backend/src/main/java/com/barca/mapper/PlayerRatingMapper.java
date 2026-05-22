package com.barca.mapper;

import com.barca.dto.PlayerRatingInfoDTO;
import com.barca.entity.PlayerRating;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PlayerRatingMapper {

    int insert(PlayerRating playerRating);

    PlayerRating selectUserRating(@Param("matchId") Integer matchId,
                                  @Param("playerId") Integer playerId,
                                  @Param("userId") Integer userId);

    List<PlayerRatingInfoDTO> selectAverageByMatchId(@Param("matchId") Integer matchId,
                                                     @Param("userId") Integer userId);
}
