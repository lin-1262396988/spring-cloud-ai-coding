package com.springcloud.ai.system.controller;

import com.springcloud.ai.common.result.Result;
import com.springcloud.ai.system.dto.LoginDTO;
import com.springcloud.ai.system.dto.RegisterDTO;
import com.springcloud.ai.system.service.AuthService;
import com.springcloud.ai.system.service.UserService;
import com.springcloud.ai.system.vo.LoginVO;
import com.springcloud.ai.system.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return userService.register(dto);
    }

    @GetMapping("/userInfo")
    public Result<UserVO> getUserInfo(@RequestHeader("X-User-Name") String username) {
        return userService.getUserInfo(username);
    }

}
