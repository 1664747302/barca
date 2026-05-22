package com.barca.serviceImpl;

import com.barca.dto.PlayerDTO;
import com.barca.entity.Player;
import com.barca.mapper.PlayerMapper;
import com.barca.service.PlayerService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlayerServiceImpl implements PlayerService {

    private static final String ROLE_ADMIN = "admin";
    private static final int STATUS_NORMAL = 1;

    private final PlayerMapper playerMapper;

    public PlayerServiceImpl(PlayerMapper playerMapper) {
        this.playerMapper = playerMapper;
    }

    @Override
    public Result<List<Player>> list() {
        return Result.success(playerMapper.selectList());
    }

    @Override
    public Result<Player> getById(Integer id) {
        if (id == null) {
            return Result.error("player id cannot be empty");
        }
        Player player = playerMapper.selectById(id);
        if (player == null) {
            return Result.error("player does not exist");
        }
        return Result.success(player);
    }

    @Override
    public Result<Player> create(PlayerDTO playerDTO) {
        Result<Void> permission = checkAdmin(playerDTO == null ? null : playerDTO.getUserId(),
                playerDTO == null ? null : playerDTO.getRole());
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        Result<Void> checkResult = checkPlayerData(playerDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }

        Player player = new Player();
        fillPlayer(player, playerDTO);
        player.setStatus(STATUS_NORMAL);
        playerMapper.insert(player);
        return Result.success(playerMapper.selectById(player.getId()));
    }

    @Override
    public Result<Player> update(Integer id, PlayerDTO playerDTO) {
        Result<Void> permission = checkAdmin(playerDTO == null ? null : playerDTO.getUserId(),
                playerDTO == null ? null : playerDTO.getRole());
        if (permission.getCode() != 200) {
            return Result.error(permission.getCode(), permission.getMessage());
        }
        if (id == null) {
            return Result.error("player id cannot be empty");
        }
        Result<Void> checkResult = checkPlayerData(playerDTO);
        if (checkResult.getCode() != 200) {
            return Result.error(checkResult.getCode(), checkResult.getMessage());
        }
        Player existing = playerMapper.selectById(id);
        if (existing == null) {
            return Result.error("player does not exist");
        }

        fillPlayer(existing, playerDTO);
        playerMapper.update(existing);
        return Result.success(playerMapper.selectById(id));
    }

    @Override
    public Result<Void> delete(Integer id, Integer userId, String role) {
        Result<Void> permission = checkAdmin(userId, role);
        if (permission.getCode() != 200) {
            return permission;
        }
        if (id == null) {
            return Result.error("player id cannot be empty");
        }
        if (playerMapper.selectById(id) == null) {
            return Result.error("player does not exist");
        }
        playerMapper.deleteById(id);
        return Result.success();
    }

    private void fillPlayer(Player player, PlayerDTO playerDTO) {
        player.setName(playerDTO.getName().trim());
        player.setNumber(playerDTO.getNumber());
        player.setAge(playerDTO.getAge());
        player.setPhoto(playerDTO.getPhoto() == null ? null : playerDTO.getPhoto().trim());
        player.setPosition(playerDTO.getPosition() == null ? null : playerDTO.getPosition().trim());
    }

    private Result<Void> checkPlayerData(PlayerDTO playerDTO) {
        if (playerDTO == null || isBlank(playerDTO.getName())) {
            return Result.error("player name cannot be empty");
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
