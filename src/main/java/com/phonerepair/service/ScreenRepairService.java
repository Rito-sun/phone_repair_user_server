package com.phonerepair.service;

import com.phonerepair.pojo.ScreenRepairAppointment;
import com.phonerepair.util.Result;
import org.springframework.stereotype.Service;


public interface ScreenRepairService {
    Result<String> addScreen(ScreenRepairAppointment screenRepairAppointment);
}
