package com.barca.controller;

import com.barca.dto.LoginDTO;
import com.barca.dto.RegisterDTO;
import com.barca.dto.UpdateUserDTO;
import com.barca.dto.UserInfoDTO;
import com.barca.service.UserService;
import com.barca.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<UserInfoDTO> register(@RequestBody RegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }

    @PostMapping("/login")
    public Result<UserInfoDTO> login(@RequestBody LoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    @GetMapping("/info/{id}")
    public Result<UserInfoDTO> getInfo(@PathVariable Integer id) {
        return userService.getInfo(id);
    }

    @PutMapping("/update")
    public Result<UserInfoDTO> update(@RequestBody UpdateUserDTO updateUserDTO) {
        return userService.update(updateUserDTO);
    }
}
