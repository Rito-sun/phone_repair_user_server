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
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    // 正则表达式常量（与前端保持一致）
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PASSWORD_MIN_LENGTH = ".{6,}";
    private static final String USERNAME_REGEX = "^.{3,20}$";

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

    /**
     * 用户注册
     *   校验
     *      1.用户名，邮箱，密码，手机号非空 + 格式校验
     *
     *      2.校验数据库中数据，邮箱，用户名
     *
     *   插入数据
     *         插入用户名 邮箱  密码
     *         设置默认值
     *                   // 默认性别：保密
     *                  // 默认激活
     *                  // 空简介
     *                  // 默认头像
     * @param registerDTO
     * @return
     */
    public Result register(RegisterDTO registerDTO) {

        log.info("用户注册请求: email={}, username={}",
                registerDTO.getUserEmail(), registerDTO.getUserName());

        try {

            //校验格式
            Result<User> formatCheckResult=checkRegister(registerDTO);
            if (formatCheckResult!=null){
                log.warn("注册格式校验失败: {}", formatCheckResult.getMessage());
                return formatCheckResult;
            }

            // 1. 检查用户名是否已存在
            LambdaQueryWrapper<User> usernameQuery = new LambdaQueryWrapper<>();
            usernameQuery.eq(User::getUserName, registerDTO.getUserName());

            if (userMapper.exists(usernameQuery)) {
                log.warn("注册失败: 用户名已存在, username={}", registerDTO.getUserName());
                return Result.error(408,"用户名已存在，请换一个");
            }

            // 2. 检查邮箱是否已存在
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getUserEmail, registerDTO.getUserEmail());


            if (userMapper.exists(emailQuery)) {
                log.warn("注册失败: 邮箱已被注册, email={}", registerDTO.getUserEmail());
                return Result.error(409,"该邮箱已被注册");
            }



            // 3. 创建用户对象
            User user = new User();

            // 复制基本信息
            user.setUserName(registerDTO.getUserName());
            user.setUserEmail(registerDTO.getUserEmail());
            user.setUserPhone(registerDTO.getUserPhone());

            // 设置默认值
            user.setUserGender("secret");  // 默认性别：保密
            user.setIsActive(true);        // 默认激活
            user.setUserBio("");           // 空简介
            user.setAvatar("");            // 默认头像

            // 4. 密码加密（MD5）
            String encryptedPassword = DigestUtils.md5DigestAsHex(
                    registerDTO.getUserPassword().getBytes()
            );
            user.setUserPassword(encryptedPassword);

            // 5. 设置创建和更新时间
            LocalDateTime now = LocalDateTime.now();
            user.setCreatedAt(now);
            user.setUpdatedAt(now);

            // 6. 保存到数据库
            int insertResult = userMapper.insert(user);

            if (insertResult > 0) {
                log.info("用户注册成功: ID={}, Email={}, Username={}",
                        user.getUserId(), user.getUserEmail(), user.getUserName());


                // 5. 转换VO并返回
                UserVO userVO = UserVO.convertToVO(user);

                Map<String, Object> data = new HashMap<>();
             //   data.put("token", token);
                data.put("user", userVO);

                return Result.success("注册成功", data);

            } else {
                log.error("注册失败: 数据库插入失败, email={}", registerDTO.getUserEmail());
                return Result.error("注册失败，请稍后重试");
            }

        } catch (Exception e) {
            log.error("注册过程异常: email={}, error={}",
                    registerDTO.getUserEmail(), e.getMessage(), e);
            return Result.error("注册失败，系统异常: " + e.getMessage());
        }
    }

    @Override
    public Result checkEmail(String email) {
        log.info("重置密码邮箱检测: email={}", email);
        try {
            if (!Pattern.matches(EMAIL_REGEX,email)) {
                log.warn("请输入正确的邮箱格式 email={}", email);
                return Result.error("请输入正确的邮箱格式");
            }

            // 2. 检查邮箱是否已存在
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUserEmail, email)
                    .eq(User::getIsActive, 1);  // 只查询状态正常的用户

            User user = userMapper.selectOne(queryWrapper);

            if (user == null) {
                log.warn("邮箱检测失败: 用户不存在或已被禁用, email={}", email);
                return Result.error(404,"用户不存在或账号已被禁用");
            }
            log.warn("邮箱检测成功, email={}", email);
            return Result.success("验证码已发送");


        }catch (Exception e){
            log.error("邮箱检测异常: email={}",email);
            return Result.error("邮箱检测异常: " + e.getMessage());
        }
    }

    private Result<User> checkRegister(RegisterDTO registerDTO) {
        // 1. 用户名校验
        if (!StringUtils.hasText(registerDTO.getUserName())) {
            return Result.error("请输入用户名");
        }
        if (!Pattern.matches(USERNAME_REGEX, registerDTO.getUserName())) {
            return Result.error("用户名长度在 3 到 20 个字符");
        }
        // 2. 邮箱校验
        if (!StringUtils.hasText(registerDTO.getUserEmail())) {
            return Result.error("请输入邮箱");
        }
        if (!Pattern.matches(EMAIL_REGEX, registerDTO.getUserEmail())) {
            return Result.error("请输入正确的邮箱格式");
        }

        // 3. 密码校验
        if (!StringUtils.hasText(registerDTO.getUserPassword())) {
            return Result.error("请输入密码");
        }
        if (!Pattern.matches(PASSWORD_MIN_LENGTH, registerDTO.getUserPassword())) {
            return Result.error("密码至少6个字符");
        }

        // 4. 手机号校验（非必填，但如果填写了就要校验格式）
        if (StringUtils.hasText(registerDTO.getUserPhone())) {
            if (!Pattern.matches(PHONE_REGEX, registerDTO.getUserPhone())) {
                return Result.error("手机号格式不正确");
            }
        }

        // 所有校验通过
        return null;

    }
}