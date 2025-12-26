package com.phonerepair.vo;

import com.phonerepair.pojo.User;
import lombok.Data;

import java.time.LocalDateTime;

/*
*   返回给前端，除去敏感信息  比如密码
*
*
* */
@Data
public class UserVO {
    private Long id;
    private String email;
    private String username;
    private String phone;
    private String gender;
    private String avatar;
    private LocalDateTime createTime;


    public  static UserVO convertToVO(User user){
        if (user == null) {
            return null;
        }

        UserVO userVO = new UserVO();

        // 手动复制每个字段
        userVO.setId(user.getUserId());
        userVO.setEmail(user.getUserEmail());
        userVO.setUsername(user.getUserName());
        userVO.setPhone(user.getUserPhone());
        userVO.setGender(user.getUserGender());
        userVO.setAvatar(user.getAvatar());
        userVO.setCreateTime(user.getCreatedAt());



        return userVO;
    }
}
