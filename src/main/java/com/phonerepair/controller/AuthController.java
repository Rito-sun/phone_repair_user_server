package com.phonerepair.controller;

import com.phonerepair.dto.LoginDTO;
import com.phonerepair.dto.RegisterDTO;
import com.phonerepair.service.AuthService;
import com.phonerepair.vo.Result;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


/*
*   @Slf4j 是 Lombok 注解，它会自动生成日志对象
*
* */
@Slf4j
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")  // 添加这里
public class AuthController {

    @Resource
    private AuthService authService;

    /**
     *
     * @param loginDTO
     * @return
     */
    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("收到登录请求，邮箱：{}", loginDTO.getEmail());
        return authService.login(loginDTO);
    }

    /**
     * 只是将token传回来了，我并没有对后端的token做什么实际性处理，但前端的已经清除掉
     *
     * @param authHeader
     * @return
     */
    @PostMapping("/logout")
    public Result logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // 添加required=false，避免没有header时报错

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                // 安全地记录日志
                log.info("用户退出，token长度: {}", token.length());

                // 这里可以添加真正的退出逻辑  黑名单

            } catch (Exception e) {
                log.warn("处理退出请求时异常", e);
            }
        }

        // 总是返回成功
        return Result.success("退出成功");
    }

    /**
     *
     * @param registerDTO
     * @param bindingResult
     * @return
     */
        @PostMapping("/register")
        public Result register(@Valid @RequestBody RegisterDTO registerDTO) {
            log.info("收到注册请求: email={}, username={}", registerDTO.getUserEmail(), registerDTO.getUserName());
            return authService.register(registerDTO);
        }
}
