package com.phonerepair.service;

import com.phonerepair.pojo.Bookings;
import com.phonerepair.vo.Result;

public interface BatteryService {

    Result<?> bookings(Bookings bookings);
}
