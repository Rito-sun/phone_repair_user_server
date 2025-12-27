package com.phonerepair.service;

import com.phonerepair.dto.ForgetPasswordDTO;
import com.phonerepair.dto.LoginDTO;
import com.phonerepair.dto.RegisterDTO;
import com.phonerepair.vo.Result;

public interface AuthService {
    /**
     * 用户登录
     * @param loginDTO 登录参数
     * @return 登录结果
     */
    Result login(LoginDTO loginDTO);

    /**
     * 用户注册
     * @param registerDTO
     * @return
     */
    Result register(RegisterDTO registerDTO);

    /**
     * 检查是否存在该邮箱
     * @param email
     * @return
     */
    Result sendCaptCha(String email);

    /**
     * 验证验证码
     * @param email
     * @return
     */
    Result verifyCaptcha(String email);

    /**
     * 忘记密码时重置
     * @param forgetPasswordDTO
     * @return
     */
    Result resetPassword(ForgetPasswordDTO forgetPasswordDTO);

//    /**
//     * 用户登出
//     * @param token JWT令牌
//     * @return 登出结果
//     */
//    Result logout(String token);
//
//    /**
//     * 获取当前用户信息
//     * @param token JWT令牌
//     * @return 用户信息
//     */
//    Result getCurrentUser(String token);
//
//    /**
//     * 刷新Token
//     * @param token 旧的Token
//     * @return 新的Token
//     */
//    Result refreshToken(String token);
}
