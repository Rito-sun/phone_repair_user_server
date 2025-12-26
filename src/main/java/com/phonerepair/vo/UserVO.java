package com.phonerepair.vo;

import com.phonerepair.pojo.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Integer userId;
    private String userName;
    private String userEmail;
    private String userPhone;
    private String userGender;
    private String userBio;
    private String avatar;
    private LocalDateTime birthday;
    private LocalDateTime createdAt;

    public static UserVO convertToVO(User user) {
        if (user == null) {
            return null;
        }

        UserVO userVO = new UserVO();
        userVO.setUserId(user.getUserId());
        userVO.setUserName(user.getUserName());
        userVO.setUserEmail(user.getUserEmail());
        userVO.setUserPhone(user.getUserPhone());
        userVO.setUserGender(user.getUserGender());
        userVO.setUserBio(user.getUserBio());
        userVO.setAvatar(user.getAvatar());
        userVO.setBirthday(user.getBirthday());
        userVO.setCreatedAt(user.getCreatedAt());


        return userVO;
    }
}