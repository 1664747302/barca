package com.barca.serviceImpl;

import com.barca.dto.LoginDTO;
import com.barca.dto.RegisterDTO;
import com.barca.dto.UpdateUserDTO;
import com.barca.dto.UserInfoDTO;
import com.barca.entity.User;
import com.barca.mapper.UserMapper;
import com.barca.service.UserService;
import com.barca.utils.Result;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private static final String ROLE_USER = "user";
    private static final int STATUS_NORMAL = 1;

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public Result<UserInfoDTO> register(RegisterDTO registerDTO) {
        if (registerDTO == null || isBlank(registerDTO.getUsername())
                || isBlank(registerDTO.getPassword()) || isBlank(registerDTO.getNickname())) {
            return Result.error("用户名、密码和昵称不能为空");
        }

        String username = registerDTO.getUsername().trim();
        User exists = userMapper.selectByUsername(username);
        if (exists != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(registerDTO.getPassword());
        user.setNickname(registerDTO.getNickname().trim());
        user.setRole(ROLE_USER);
        user.setStatus(STATUS_NORMAL);
        userMapper.insert(user);

        return Result.success(toUserInfoDTO(user));
    }

    @Override
    public Result<UserInfoDTO> login(LoginDTO loginDTO) {
        if (loginDTO == null || isBlank(loginDTO.getUsername()) || isBlank(loginDTO.getPassword())) {
            return Result.error("用户名和密码不能为空");
        }

        User user = userMapper.selectByUsername(loginDTO.getUsername().trim());
        if (user == null || !loginDTO.getPassword().equals(user.getPassword())) {
            return Result.error("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != STATUS_NORMAL) {
            return Result.error("账号已被禁用");
        }

        return Result.success(toUserInfoDTO(user));
    }

    @Override
    public Result<UserInfoDTO> getInfo(Integer id) {
        if (id == null) {
            return Result.error("用户编号不能为空");
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        return Result.success(toUserInfoDTO(user));
    }

    @Override
    public Result<UserInfoDTO> update(UpdateUserDTO updateUserDTO) {
        if (updateUserDTO == null || updateUserDTO.getId() == null) {
            return Result.error("用户编号不能为空");
        }

        User user = userMapper.selectById(updateUserDTO.getId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!isBlank(updateUserDTO.getPassword())) {
            user.setPassword(updateUserDTO.getPassword());
        }
        if (!isBlank(updateUserDTO.getNickname())) {
            user.setNickname(updateUserDTO.getNickname().trim());
        }

        userMapper.update(user);
        return Result.success(toUserInfoDTO(user));
    }

    private UserInfoDTO toUserInfoDTO(User user) {
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        return dto;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
