package com.barca.controller;

import com.barca.dto.PlayerDTO;
import com.barca.entity.Player;
import com.barca.service.PlayerService;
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
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/api/players")
    public Result<List<Player>> list() {
        return playerService.list();
    }

    @GetMapping("/api/players/{id}")
    public Result<Player> getById(@PathVariable Integer id) {
        return playerService.getById(id);
    }

    @PostMapping("/api/admin/players")
    public Result<Player> create(@RequestBody PlayerDTO playerDTO) {
        return playerService.create(playerDTO);
    }

    @PutMapping("/api/admin/players/{id}")
    public Result<Player> update(@PathVariable Integer id, @RequestBody PlayerDTO playerDTO) {
        return playerService.update(id, playerDTO);
    }

    @DeleteMapping("/api/admin/players/{id}")
    public Result<Void> delete(@PathVariable Integer id,
                               @RequestParam Integer userId,
                               @RequestParam String role) {
        return playerService.delete(id, userId, role);
    }
}
