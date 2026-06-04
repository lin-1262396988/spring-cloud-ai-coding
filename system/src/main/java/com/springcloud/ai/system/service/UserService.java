package com.springcloud.ai.system.service;

import com.springcloud.ai.system.entity.User;
import com.springcloud.ai.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.springcloud.ai.system.dto.RegisterDTO;
import com.springcloud.ai.system.vo.UserVO;
import com.springcloud.ai.common.result.ResultCode;
import com.springcloud.ai.common.result.Result;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException(ResultCode.USER_NOT_EXIST.getMessage());
        }
        return user;
    }

    public Result<UserVO> register(RegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            return Result.fail(ResultCode.USER_ALREADY_EXIST.getCode(), ResultCode.USER_ALREADY_EXIST.getMessage());
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setEnabled(true);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        user = userRepository.save(user);
        return Result.success(convertToVO(user));
    }

    public Result<UserVO> getUserInfo(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return Result.fail(ResultCode.USER_NOT_EXIST.getCode(), ResultCode.USER_NOT_EXIST.getMessage());
        }
        return Result.success(convertToVO(user));
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

}
