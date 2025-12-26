package com.phonerepair.service.Impl;

import com.phonerepair.mapper.BatteryMapper;
import com.phonerepair.pojo.Bookings;
import com.phonerepair.service.BatteryService;
import com.phonerepair.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class BatteryServiceImpl implements BatteryService {
    @Resource
    private BatteryMapper batteryMapper;

    @Override
    public Result<?> bookings(Bookings bookings){

        if (bookings.getCustomerName() == null || bookings.getCustomerName().isEmpty()) {
            return Result.error("请填写姓名");
        }
        if (bookings.getCustomerPhone() == null || bookings.getCustomerPhone().isEmpty()) {
            return Result.error("请填写手机号");
        }
        if (bookings.getCustomerPhone().length() != 11) {
            return Result.error("手机号长度有误");
        }
//        if (!bookings.getCustomerPhone().matches("^[1][3-9]\\d{8}$")) {
//            return Result.error("手机号格式有误");
//        }
        if (bookings.getDeviceModel() == null || bookings.getDeviceModel().isEmpty()) {
            return Result.error("设备型号不能为空");
        }
        if (bookings.getServiceType() == null || bookings.getServiceType().isEmpty()) {
            return Result.error("服务类型不能为空");
        }
        bookings.setAddress(bookings.getAddress() == null ? "电池坏了" : bookings.getAddress());

        int rows = batteryMapper.bookings(bookings);
        if (rows != 1) {
            return Result.error("预约失败");
        }else {
            return Result.success("预约成功");
        }
    }

}
