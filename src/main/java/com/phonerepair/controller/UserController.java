package com.phonerepair.controller;

import com.phonerepair.dto.UpdatePasswordDTO;
import com.phonerepair.dto.UpdateProfileDTO;
import com.phonerepair.service.UserService;
import com.phonerepair.util.JwtUtil;
import com.phonerepair.vo.Result;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UserController {

    @Autowired
    private UserService userService;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 获取用户信息
     */
    @GetMapping("/profile")
    public Result getProfile(@RequestHeader("Authorization") String token) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("获取用户信息: userId={}", userId);
            return userService.getUserProfile(userId);
        } catch (Exception e) {
            log.error("获取用户信息失败: ", e);
            return Result.error("获取用户信息失败");
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/profile")
    public Result updateProfile(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody UpdateProfileDTO updateProfileDTO) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("更新用户信息: userId={}, data={}", userId, updateProfileDTO);
            Result result = userService.updateUserProfile(userId, updateProfileDTO);

            log.info("更新用户信息结果: {}", result);
            return result;
        } catch (Exception e) {
            log.error("更新用户信息失败: ", e);
            return Result.error("更新用户信息失败");
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result updatePassword(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody UpdatePasswordDTO updatePasswordDTO) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("修改密码: userId={}", userId);
            return userService.updatePassword(userId, updatePasswordDTO);
        } catch (Exception e) {
            log.error("修改密码失败: ", e);
            return Result.error("修改密码失败");
        }
    }

    /**
     * 更新头像
     */
    @PostMapping("/avatar")
    public Result updateAvatar(
            @RequestHeader("Authorization") String token,
            @RequestBody UpdateAvatarDTO updateAvatarDTO) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("更新头像: userId={}, avatarUrl={}", userId, updateAvatarDTO.getAvatarUrl());
            return userService.updateAvatar(userId, updateAvatarDTO.getAvatarUrl());
        } catch (Exception e) {
            log.error("更新头像失败: ", e);
            return Result.error("更新头像失败");
        }
    }

    // 内部类用于接收头像URL
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateAvatarDTO {
        private String avatarUrl;
    }
}