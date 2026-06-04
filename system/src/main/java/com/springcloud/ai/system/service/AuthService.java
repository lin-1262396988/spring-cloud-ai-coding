package com.springcloud.ai.system.service;

import com.springcloud.ai.common.constant.SecurityConstants;
import com.springcloud.ai.common.result.Result;
import com.springcloud.ai.common.result.ResultCode;
import com.springcloud.ai.common.util.JwtUtil;
import com.springcloud.ai.system.dto.LoginDTO;
import com.springcloud.ai.system.entity.User;
import com.springcloud.ai.system.vo.LoginVO;
import com.springcloud.ai.system.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final UserService userService;

    public Result<LoginVO> login(LoginDTO dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );

            User user = (User) authentication.getPrincipal();
            String token = JwtUtil.generateToken(user.getUsername());

            LoginVO vo = new LoginVO();
            vo.setToken(token);
            vo.setTokenType("Bearer");
            vo.setExpiresIn(SecurityConstants.JWT_EXPIRATION / 1000);

            UserVO userVO = new UserVO();
            userVO.setId(user.getId());
            userVO.setUsername(user.getUsername());
            userVO.setNickname(user.getNickname());
            userVO.setEmail(user.getEmail());
            userVO.setPhone(user.getPhone());
            userVO.setCreateTime(user.getCreateTime());
            vo.setUser(userVO);

            return Result.success(vo);
        } catch (AuthenticationException e) {
            return Result.fail(ResultCode.USERNAME_OR_PASSWORD_ERROR.getCode(), ResultCode.USERNAME_OR_PASSWORD_ERROR.getMessage());
        }
    }

}
