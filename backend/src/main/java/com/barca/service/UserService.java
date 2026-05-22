package com.barca.service;

import com.barca.dto.LoginDTO;
import com.barca.dto.RegisterDTO;
import com.barca.dto.UpdateUserDTO;
import com.barca.dto.UserInfoDTO;
import com.barca.utils.Result;

public interface UserService {

    Result<UserInfoDTO> register(RegisterDTO registerDTO);

    Result<UserInfoDTO> login(LoginDTO loginDTO);

    Result<UserInfoDTO> getInfo(Integer id);

    Result<UserInfoDTO> update(UpdateUserDTO updateUserDTO);
}
