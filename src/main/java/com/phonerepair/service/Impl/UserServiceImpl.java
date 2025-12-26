package com.phonerepair.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.phonerepair.dto.UpdatePasswordDTO;
import com.phonerepair.dto.UpdateProfileDTO;
import com.phonerepair.mapper.UserMapper;
import com.phonerepair.pojo.User;
import com.phonerepair.service.UserService;
import com.phonerepair.vo.Result;
import com.phonerepair.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public Result getUserProfile(Long userId) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            UserVO userVO = UserVO.convertToVO(user);
            return Result.success(userVO);
        } catch (Exception e) {
            log.error("获取用户信息失败: userId={}", userId, e);
            return Result.error("获取用户信息失败");
        }
    }

    @Override
    public Result updateUserProfile(Long userId, UpdateProfileDTO updateProfileDTO) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 检查手机号是否被其他用户使用
            if (updateProfileDTO.getUserPhone() != null &&
                    !updateProfileDTO.getUserPhone().isEmpty() &&
                    !updateProfileDTO.getUserPhone().equals(user.getUserPhone())) {

                LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(User::getUserPhone, updateProfileDTO.getUserPhone())
                        .ne(User::getUserId, userId);
                User existingUser = userMapper.selectOne(queryWrapper);

                if (existingUser != null) {
                    return Result.error("该手机号已被其他用户使用");
                }
            }

            // 更新用户信息
            user.setUserName(updateProfileDTO.getUserName());
            user.setUserGender(updateProfileDTO.getUserGender());
            user.setUserPhone(updateProfileDTO.getUserPhone());
            user.setUserBio(updateProfileDTO.getUserBio());

            // 处理生日
            if (updateProfileDTO.getBirthday() != null && !updateProfileDTO.getBirthday().isEmpty()) {
                try {
                    LocalDate birthday = LocalDate.parse(updateProfileDTO.getBirthday());
                    user.setBirthday(birthday.atStartOfDay());
                } catch (DateTimeParseException e) {
                    log.warn("生日格式错误: {}", updateProfileDTO.getBirthday());
                    // 生日格式错误，不更新
                }
            }

            user.setUpdatedAt(LocalDateTime.now());

            int result = userMapper.updateById(user);
            if (result > 0) {
                UserVO userVO = UserVO.convertToVO(user);
                return Result.success("更新成功", userVO);
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新用户信息失败: userId={}", userId, e);
            return Result.error("更新用户信息失败");
        }
    }

    @Override
    public Result updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 验证原密码
            String oldPasswordEncrypted = DigestUtils.md5DigestAsHex(
                    updatePasswordDTO.getOldPassword().getBytes()
            );

            if (!oldPasswordEncrypted.equals(user.getUserPassword())) {
                return Result.error("原密码错误");
            }

            // 新密码不能与原密码相同
            String newPasswordEncrypted = DigestUtils.md5DigestAsHex(
                    updatePasswordDTO.getNewPassword().getBytes()
            );

            if (newPasswordEncrypted.equals(user.getUserPassword())) {
                return Result.error("新密码不能与原密码相同");
            }

            // 更新密码
            user.setUserPassword(newPasswordEncrypted);
            user.setUpdatedAt(LocalDateTime.now());

            int result = userMapper.updateById(user);
            if (result > 0) {
                return Result.success("密码修改成功");
            } else {
                return Result.error("密码修改失败");
            }
        } catch (Exception e) {
            log.error("修改密码失败: userId={}", userId, e);
            return Result.error("修改密码失败");
        }
    }

    @Override
    public Result updateAvatar(Long userId, String avatarUrl) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            user.setAvatar(avatarUrl);
            user.setUpdatedAt(LocalDateTime.now());

            int result = userMapper.updateById(user);
            if (result > 0) {
                return Result.success("头像更新成功", avatarUrl);
            } else {
                return Result.error("头像更新失败");
            }
        } catch (Exception e) {
            log.error("更新头像失败: userId={}", userId, e);
            return Result.error("更新头像失败");
        }
    }
}