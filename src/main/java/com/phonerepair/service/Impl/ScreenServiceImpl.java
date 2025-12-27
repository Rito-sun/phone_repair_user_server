package com.phonerepair.service.Impl;

import com.phonerepair.mapper.ScreenRepairMapper;
import com.phonerepair.pojo.ScreenRepairAppointment;
import com.phonerepair.service.ScreenRepairService;
import com.phonerepair.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class ScreenServiceImpl implements ScreenRepairService {

    @Resource
    private ScreenRepairMapper screenRepairMapper;

    @Override
    public Result<String> addScreen(ScreenRepairAppointment screenRepairAppointment) {
        //设置默认值
        screenRepairAppointment.setCreatedAt(LocalDateTime.now());
        screenRepairAppointment.setUpdatedAt(LocalDateTime.now());
        Integer count = screenRepairMapper.addOne(screenRepairAppointment);

        if(count > 0){
           return Result.success("数据添加成功！");
        }else {
           return  Result.fail("数据添加失败！",500);
        }

    }
}
