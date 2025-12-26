package com.phonerepair.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.phonerepair.dto.LoginDTO;
import com.phonerepair.dto.RegisterDTO;
import com.phonerepair.mapper.UserMapper;
import com.phonerepair.pojo.User;
import com.phonerepair.service.AuthService;
import com.phonerepair.util.JwtUtil;
import com.phonerepair.vo.Result;
import com.phonerepair.vo.UserVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public Result login(LoginDTO loginDTO) {
        log.info("用户登录请求: email={}", loginDTO.getEmail());

        try {
            // 1. 使用 MyBatis-Plus Lambda 查询
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUserEmail, loginDTO.getEmail())
                    .eq(User::getIsActive, 1);  // 只查询状态正常的用户

            User user = userMapper.selectOne(queryWrapper);

            if (user == null) {
                log.warn("登录失败: 用户不存在或已被禁用, email={}", loginDTO.getEmail());
                return Result.error("用户不存在或账号已被禁用");
            }

            // 2. 验证密码（MD5加密比对）
            String inputPassword = DigestUtils.md5DigestAsHex(
                    loginDTO.getPassword().getBytes()
            );

            if (!inputPassword.equals(user.getUserPassword())) {
                log.warn("登录失败: 密码错误, email={}", loginDTO.getEmail());
                return Result.error("密码错误");
            }

            // 3. 生成JWT Token
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", user.getUserId());
            claims.put("email", user.getUserEmail());
            claims.put("username", user.getUserName());

            String token = jwtUtil.generateToken(claims);
            log.info("登录成功, 生成Token: userId={}, email={}", user.getUserId(), user.getUserEmail());

            // 4. 转换VO并返回
            UserVO userVO = UserVO.convertToVO(user);

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", userVO);

            return Result.success("登录成功", data);

        } catch (Exception e) {
            log.error("登录异常: email={}, error={}", loginDTO.getEmail(), e.getMessage(), e);
            return Result.error("登录失败，系统异常");
        }
    }

    @Override
    public Result register(RegisterDTO registerDTO) {
        log.info("用户注册请求: email={}, username={}",
                registerDTO.getUserEmail(), registerDTO.getUserName());

        try {
            // 1. 检查邮箱是否已存在
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getUserEmail, registerDTO.getUserEmail());
            User existingUser = userMapper.selectOne(emailQuery);

            if (existingUser != null) {
                log.warn("注册失败: 邮箱已存在, email={}", registerDTO.getUserEmail());
                return Result.error("该邮箱已被注册");
            }

            // 2. 检查手机号是否已存在（如果提供了手机号）
            if (registerDTO.getUserPhone() != null && !registerDTO.getUserPhone().isEmpty()) {
                LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
                phoneQuery.eq(User::getUserPhone, registerDTO.getUserPhone());
                User phoneUser = userMapper.selectOne(phoneQuery);

                if (phoneUser != null) {
                    log.warn("注册失败: 手机号已存在, phone={}", registerDTO.getUserPhone());
                    return Result.error("该手机号已被注册");
                }
            }

            // 3. 创建新用户
            User newUser = new User();
            newUser.setUserName(registerDTO.getUserName());
            newUser.setUserEmail(registerDTO.getUserEmail());

            // 密码加密存储
            String encryptedPassword = DigestUtils.md5DigestAsHex(
                    registerDTO.getUserPassword().getBytes()
            );
            newUser.setUserPassword(encryptedPassword);

            newUser.setUserPhone(registerDTO.getUserPhone());
            newUser.setUserGender("secret"); // 默认性别为保密
            newUser.setIsActive(true);
            newUser.setCreatedAt(LocalDateTime.now());
            newUser.setUpdatedAt(LocalDateTime.now());

            // 4. 保存到数据库
            int result = userMapper.insert(newUser);

            if (result <= 0) {
                log.error("注册失败: 数据库插入失败, email={}", registerDTO.getUserEmail());
                return Result.error("注册失败，请稍后重试");
            }

            log.info("注册成功: userId={}, email={}", newUser.getUserId(), newUser.getUserEmail());

            // 5. 自动登录：生成token
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", newUser.getUserId());
            claims.put("email", newUser.getUserEmail());
            claims.put("username", newUser.getUserName());

            String token = jwtUtil.generateToken(claims);

            // 6. 返回用户信息和token
            UserVO userVO = UserVO.convertToVO(newUser);

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", userVO);

            return Result.success("注册成功", data);

        } catch (Exception e) {
            log.error("注册异常: email={}, error={}",
                    registerDTO.getUserEmail(), e.getMessage(), e);
            return Result.error("注册失败，系统异常");
        }
    }

}