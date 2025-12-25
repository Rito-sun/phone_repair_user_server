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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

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

            // 4. 更新最后登录时间（如果需要）
            // User updateUser = new User();
            // updateUser.setId(user.getId());
            // updateUser.setLastLoginTime(LocalDateTime.now());
            // userMapper.updateById(updateUser);

            // 5. 转换VO并返回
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


    return null;

    }


}
