package com.barca.service;

import com.barca.dto.PlayerDTO;
import com.barca.entity.Player;
import com.barca.mapper.PlayerMapper;
import com.barca.serviceImpl.PlayerServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerServiceImplTest {

    @Test
    void listReturnsNormalPlayersForGuests() {
        PlayerMapper playerMapper = mock(PlayerMapper.class);
        Player player = player(1, "Pedri", 8);
        when(playerMapper.selectList()).thenReturn(List.of(player));
        PlayerService playerService = new PlayerServiceImpl(playerMapper);

        Result<List<Player>> result = playerService.list();

        assertEquals(200, result.getCode());
        assertEquals("Pedri", result.getData().get(0).getName());
    }

    @Test
    void createRejectsNonAdminUser() {
        PlayerMapper playerMapper = mock(PlayerMapper.class);
        PlayerService playerService = new PlayerServiceImpl(playerMapper);
        PlayerDTO dto = playerDTO("Lamine Yamal", 10, 18, "Forward", 2, "user");

        Result<Player> result = playerService.create(dto);

        assertEquals(403, result.getCode());
        assertNull(result.getData());
        verify(playerMapper, never()).insert(any(Player.class));
    }

    @Test
    void createSavesPlayerWhenAdmin() {
        PlayerMapper playerMapper = mock(PlayerMapper.class);
        doAnswer(invocation -> {
            Player player = invocation.getArgument(0);
            player.setId(10);
            return 1;
        }).when(playerMapper).insert(any(Player.class));
        Player created = player(10, "Gavi", 6);
        when(playerMapper.selectById(10)).thenReturn(created);
        PlayerService playerService = new PlayerServiceImpl(playerMapper);
        PlayerDTO dto = playerDTO("Gavi", 6, 21, "Midfielder", 1, "admin");

        Result<Player> result = playerService.create(dto);

        assertEquals(200, result.getCode());
        assertEquals(10, result.getData().getId());
        verify(playerMapper).insert(any(Player.class));
    }

    @Test
    void createSavesPlayerPhotoWhenAdmin() {
        PlayerMapper playerMapper = mock(PlayerMapper.class);
        doAnswer(invocation -> {
            Player player = invocation.getArgument(0);
            player.setId(11);
            assertEquals("/player-images/08_Pedri.jpg", player.getPhoto());
            return 1;
        }).when(playerMapper).insert(any(Player.class));
        Player created = player(11, "Pedri", 8);
        created.setPhoto("/player-images/08_Pedri.jpg");
        when(playerMapper.selectById(11)).thenReturn(created);
        PlayerService playerService = new PlayerServiceImpl(playerMapper);
        PlayerDTO dto = playerDTO("Pedri", 8, 23, "Midfielder", 1, "admin");
        dto.setPhoto(" /player-images/08_Pedri.jpg ");

        Result<Player> result = playerService.create(dto);

        assertEquals(200, result.getCode());
        assertEquals("/player-images/08_Pedri.jpg", result.getData().getPhoto());
    }

    @Test
    void deleteUsesLogicalDeleteWhenAdmin() {
        PlayerMapper playerMapper = mock(PlayerMapper.class);
        when(playerMapper.selectById(8)).thenReturn(player(8, "Raphinha", 11));
        PlayerService playerService = new PlayerServiceImpl(playerMapper);

        Result<Void> result = playerService.delete(8, 1, "admin");

        assertEquals(200, result.getCode());
        verify(playerMapper).deleteById(8);
    }

    private PlayerDTO playerDTO(String name, Integer number, Integer age, String position, Integer userId, String role) {
        PlayerDTO dto = new PlayerDTO();
        dto.setName(name);
        dto.setNumber(number);
        dto.setAge(age);
        dto.setPosition(position);
        dto.setUserId(userId);
        dto.setRole(role);
        return dto;
    }

    private Player player(Integer id, String name, Integer number) {
        Player player = new Player();
        player.setId(id);
        player.setName(name);
        player.setNumber(number);
        player.setAge(20);
        player.setPosition("Midfielder");
        player.setStatus(1);
        return player;
    }
}
