package com.phonerepair.mapper;

import com.phonerepair.pojo.Bookings;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BatteryMapper {
    @Insert("insert into " +
            "bookings" +
            "   (customer_name, customer_phone, customer_email, customer_address, device_model, device_problem, service_type, service_urgency, preferred_time, estimated_cost, status, confirmation_number, created_at, updated_at) " +
            "values" +
            "   (#{customerName}, #{customerPhone}, #{customerEmail}, #{address}, #{deviceModel}, #{deviceProblem}, #{serviceType}, #{serviceUrgency}, #{preferredTime}, #{estimatedCost}, #{status}, #{confirmationNumber}, now(), now())"
    )
    public int bookings(Bookings bookings) ;
}
