package com.barca.mapper;

import com.barca.entity.Player;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PlayerMapper {

    int insert(Player player);

    int update(Player player);

    int deleteById(Integer id);

    Player selectById(Integer id);

    List<Player> selectList();

    List<Player> selectByMatchId(Integer matchId);
}
