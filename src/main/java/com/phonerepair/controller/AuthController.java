package com.phonerepair.controller;

import com.phonerepair.dto.ForgetPasswordDTO;
import com.phonerepair.dto.LoginDTO;
import com.phonerepair.dto.RegisterDTO;
import com.phonerepair.service.AuthService;
import com.phonerepair.vo.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.*;

import java.util.Map;


/*
*   @Slf4j 是 Lombok 注解，它会自动生成日志对象
*
* */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")  // 添加这里
public class AuthController {

    //spring推荐构造函数注入，
    //使用Lombok的注解自动生成构造函数，
    //加上final就表示必须在初始化时赋值，巧妙的用到这个必备构造器注解，必然会生成这个注解
    private final AuthService authService;

    //Spring不推荐字段注入
//    @Autowired
//    private AuthService authService;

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
     * @return
     */
        @PostMapping("/register")
        public Result register(@Valid @RequestBody RegisterDTO registerDTO) {
            log.info("收到注册请求: email={}, username={}", registerDTO.getUserEmail(), registerDTO.getUserName());
            return authService.register(registerDTO);
        }

    /**
     *   发送验证码
     *
     * 如果接收@RequestBody String email
     *实际上接收到的是："{\"email\":\"user@example.com\"}"（一个JSON字符串）
     * @param requestMap
     * @return
     */
        @PostMapping("/sendCaptCha")
        public  Result  sendCaptCha(@RequestBody Map<String, String> requestMap){
            String email = requestMap.get("email");
            log.info("邮箱存在检测 email={}", email);

            if (email == null || email.trim().isEmpty()) {
                return Result.error("邮箱不能为空");
            }

            return authService.sendCaptCha(email);
        }


    /**
     * 校验验证码
     * @param requestMap
     * @return
     */
    @PostMapping("/verifyCaptcha")
        public Result verifyCaptcha(@RequestBody Map<String, String> requestMap){
            String email = requestMap.get("email");
            log.info("邮箱 email={}", email);

            return authService.verifyCaptcha(email);

        }


        @PostMapping("/resetPassword")
        public Result resetPassword(@Valid @RequestBody ForgetPasswordDTO forgetPasswordDTO){
            log.info("收到忘记密码请求: email={},newPassword={},confirmPassword={}", forgetPasswordDTO.getEmail(),forgetPasswordDTO.getNewPassword(),
                    forgetPasswordDTO.getConfirmPassword());
            return authService.resetPassword(forgetPasswordDTO);
        }
}
