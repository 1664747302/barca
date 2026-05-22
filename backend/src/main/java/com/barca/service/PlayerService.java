package com.barca.service;

import com.barca.dto.PlayerDTO;
import com.barca.entity.Player;
import com.barca.utils.Result;

import java.util.List;

public interface PlayerService {

    Result<List<Player>> list();

    Result<Player> getById(Integer id);

    Result<Player> create(PlayerDTO playerDTO);

    Result<Player> update(Integer id, PlayerDTO playerDTO);

    Result<Void> delete(Integer id, Integer userId, String role);
}
