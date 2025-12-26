package com.phonerepair.controller;

import com.phonerepair.pojo.Bookings;
import com.phonerepair.service.BatteryService;
import com.phonerepair.vo.Result;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/battery")
public class BatteryController {
    @Autowired
    private BatteryService batteryService;

    @PostMapping("/booking")
    @ResponseBody
    public Result<?> booking(@RequestBody Bookings bookings) {
        return batteryService.bookings(bookings);
    }

}
