package com.phonerepair.mapper;

import com.phonerepair.pojo.ScreenRepairAppointment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScreenRepairMapper {
    @Insert(" INSERT INTO screen_repair_appointments (" +
            " customer_name, phone_number, phone_brand, phone_model, " +
            " screen_type, problem_description, appointment_time, " +
            " service_type, service_address," +
            " remark, created_at, updated_at" +
            ") VALUES (" +
            " #{customerName}, #{phoneNumber}, #{phoneBrand}, #{phoneModel}, " +
            " #{screenType}, #{problemDescription}, #{appointmentTime}, " +
            " #{serviceType}, #{serviceAddress}, " +
            " #{remark}, #{createdAt}, #{updatedAt} " +
            ")")
    Integer addOne(ScreenRepairAppointment screenRepairAppointment);
}
