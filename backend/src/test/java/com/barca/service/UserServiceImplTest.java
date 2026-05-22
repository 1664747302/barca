package com.barca.service;

import com.barca.dto.LoginDTO;
import com.barca.dto.RegisterDTO;
import com.barca.dto.UpdateUserDTO;
import com.barca.dto.UserInfoDTO;
import com.barca.entity.User;
import com.barca.mapper.UserMapper;
import com.barca.serviceImpl.UserServiceImpl;
import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    @Test
    void registerCreatesNormalUserWhenUsernameIsAvailable() {
        UserMapper userMapper = mock(UserMapper.class);
        when(userMapper.selectByUsername("messi")).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenReturn(1);
        UserService userService = new UserServiceImpl(userMapper);

        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("messi");
        registerDTO.setPassword("123456");
        registerDTO.setNickname("Leo");

        Result<UserInfoDTO> result = userService.register(registerDTO);

        assertEquals(200, result.getCode());
        assertEquals("messi", result.getData().getUsername());
        assertEquals("Leo", result.getData().getNickname());
        assertEquals("user", result.getData().getRole());
    }

    @Test
    void registerRejectsExistingUsername() {
        UserMapper userMapper = mock(UserMapper.class);
        when(userMapper.selectByUsername("admin")).thenReturn(existingUser(1, "admin", "admin", 1));
        UserService userService = new UserServiceImpl(userMapper);

        RegisterDTO registerDTO = new RegisterDTO();
        registerDTO.setUsername("admin");
        registerDTO.setPassword("123456");
        registerDTO.setNickname("管理员");

        Result<UserInfoDTO> result = userService.register(registerDTO);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void loginReturnsUserInfoWhenPasswordAndStatusAreValid() {
        UserMapper userMapper = mock(UserMapper.class);
        when(userMapper.selectByUsername("admin")).thenReturn(existingUser(1, "admin", "admin", 1));
        UserService userService = new UserServiceImpl(userMapper);

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("123456");

        Result<UserInfoDTO> result = userService.login(loginDTO);

        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().getId());
        assertEquals("admin", result.getData().getRole());
    }

    @Test
    void loginRejectsDisabledUser() {
        UserMapper userMapper = mock(UserMapper.class);
        when(userMapper.selectByUsername("xavi")).thenReturn(existingUser(2, "xavi", "user", 0));
        UserService userService = new UserServiceImpl(userMapper);

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("xavi");
        loginDTO.setPassword("123456");

        Result<UserInfoDTO> result = userService.login(loginDTO);

        assertEquals(500, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void updateChangesNicknameAndPasswordOnly() {
        UserMapper userMapper = mock(UserMapper.class);
        User existing = existingUser(3, "pedri", "user", 1);
        when(userMapper.selectById(3)).thenReturn(existing);
        when(userMapper.update(any(User.class))).thenReturn(1);
        UserService userService = new UserServiceImpl(userMapper);

        UpdateUserDTO updateUserDTO = new UpdateUserDTO();
        updateUserDTO.setId(3);
        updateUserDTO.setPassword("654321");
        updateUserDTO.setNickname("Pedri");

        Result<UserInfoDTO> result = userService.update(updateUserDTO);

        assertEquals(200, result.getCode());
        assertEquals("pedri", result.getData().getUsername());
        assertEquals("Pedri", result.getData().getNickname());
        assertEquals("user", result.getData().getRole());
    }

    private User existingUser(Integer id, String username, String role, Integer status) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword("123456");
        user.setNickname(username);
        user.setRole(role);
        user.setStatus(status);
        return user;
    }
}
