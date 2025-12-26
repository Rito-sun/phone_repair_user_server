package com.phonerepair.service;

import com.phonerepair.dto.UpdatePasswordDTO;
import com.phonerepair.dto.UpdateProfileDTO;
import com.phonerepair.vo.Result;

public interface UserService {
    Result getUserProfile(Long userId);
    Result updateUserProfile(Long userId, UpdateProfileDTO updateProfileDTO);
    Result updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO);
    Result updateAvatar(Long userId, String avatarUrl);
}