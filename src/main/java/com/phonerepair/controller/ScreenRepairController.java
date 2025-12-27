package com.phonerepair.controller;

import com.phonerepair.pojo.ScreenRepairAppointment;
import com.phonerepair.service.ScreenRepairService;
import com.phonerepair.util.JwtUtil;
import com.phonerepair.util.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/screen")
public class ScreenRepairController {

    @Resource
    private ScreenRepairService screenRepairService;


    @PostMapping("/addScreen")
    public Result<String> addScreen(@RequestBody ScreenRepairAppointment screenRepairAppointment){
        return screenRepairService.addScreen(screenRepairAppointment);
    }
}
