package com.phonerepair.service.Impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.phonerepair.dto.ForgetPasswordDTO;
import com.phonerepair.dto.LoginDTO;
import com.phonerepair.dto.RegisterDTO;
import com.phonerepair.mapper.UserMapper;
import com.phonerepair.pojo.User;
import com.phonerepair.service.AuthService;
import com.phonerepair.util.JwtUtil;
import com.phonerepair.vo.Result;
import com.phonerepair.vo.UserVO;
import jakarta.annotation.Resource;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeUtility;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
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

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;  // 配置的发件邮箱


    /**
     * 用户登录
     * @param loginDTO 登录参数
     * @return
     */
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

    /**
     * 检验邮箱发送验证码
     * @param email
     * @return
     */
    @Override
    public Result sendCaptCha(String email) {
        log.info("邮箱检测: email={}", email);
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

            }catch (Exception e){
                 log.error("邮箱检测异常: email={}",email);
                 return Result.error("邮箱检测异常: " + e.getMessage());
        }

            //开始制造验证码逻辑
            // 定义Redis的key
            //String myEmail ="2184746303@qq.com";
            String key = "msg_"+email;

            // 随机生成一个6位数字型的字符串
            String code = RandomUtil.randomNumbers(6);


        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);  // 使用配置的发件邮箱
            message.setTo(email);      // 收件人
            message.setSubject("手机维修邮箱验证码");
            message.setText("您的验证码是：" + code + "，有效期5分钟");

            // 将生成的验证码存入Redis数据库中，并设置过期时间
            ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
            valueOperations.set(key, code, 5L, TimeUnit.MINUTES);

            javaMailSender.send(message);
            log.info("邮件发送成功: {} -> {}", fromEmail, email);

            return Result.success("邮件发送成功");

        } catch (Exception e) {
            log.error("邮件发送出现异常");
            log.error("异常信息为" + e.getMessage());
            return  Result.error("邮件发送出现异常: ");
        }


    }

    /**
     * 验证验证码
     * @param email
     * @return
     */
    @Override
    public Result verifyCaptcha(String email) {
        String key = "msg_"+email;
        //从redis拿值
        ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
        String captCha = valueOperations.get(key);

        //判断验证码是否失效
        if (StrUtil.isBlank(captCha)){
            log.info("验证码已失效");
            Result.error("验证码已失效");
        }

        return Result.success("验证码正确");

    }

    @Override
    public Result resetPassword(ForgetPasswordDTO forgetPasswordDTO) {
        log.info("service收到忘记密码请求: email={},newPassword={},confirmPassword={}", forgetPasswordDTO.getEmail(),forgetPasswordDTO.getNewPassword(),
                forgetPasswordDTO.getConfirmPassword());


        String email =forgetPasswordDTO.getEmail();
        String newPassword=forgetPasswordDTO.getNewPassword();
        String confirmPassword=forgetPasswordDTO.getConfirmPassword();

        try {

        //校验参数
        Result formatCheckResult = checkResetPassword(forgetPasswordDTO);
        if (formatCheckResult!=null){
            log.warn("密码格式校验失败: {}", formatCheckResult.getMessage());
            return formatCheckResult;
        }
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUserEmail, email)
                .eq(User::getIsActive, 1);

        User user = userMapper.selectOne(queryWrapper);

        if (user==null){
            log.info("用户不存在");
            return Result.error("用户不存在");
        }

            String finalPassword = DigestUtils.md5DigestAsHex(
                    confirmPassword.getBytes()
            );

            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getUserEmail,email)  // 条件：根据用户邮箱
                    .set(User::getUserPassword, finalPassword)  // 设置新密码
                    .set(User::getUpdatedAt, new Date());  // 更新时间
            Integer res = userMapper.update( user,updateWrapper);
            log.info("重置密码成功，修改行数："+res);
            return Result.success("重置密码成功");

        }catch (Exception e){
            log.info("重置密码出现异常"+e.getMessage());
            return Result.error("重置密码出现异常");
        }

    }

    /**
     * 格式校验
     * @param forgetPasswordDTO
     * @return
     */
    private Result checkResetPassword(ForgetPasswordDTO forgetPasswordDTO) {
        if (!StringUtils.hasText(forgetPasswordDTO.getNewPassword())) {
            return Result.error("请输入新密码");
        }
        if (!Pattern.matches(PASSWORD_MIN_LENGTH, forgetPasswordDTO.getNewPassword())) {
            return Result.error("密码至少6个字符");
        }

        if (!StringUtils.hasText(forgetPasswordDTO.getConfirmPassword())) {
            return Result.error("请输入确认密码");
        }
        if (!forgetPasswordDTO.getNewPassword().equals(forgetPasswordDTO.getConfirmPassword())){
            return Result.error("两次密码输入不一致");
        }


        //所有校验通过
        return null;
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