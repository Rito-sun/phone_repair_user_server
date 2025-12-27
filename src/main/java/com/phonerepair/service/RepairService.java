package com.phonerepair.service;

import com.phonerepair.dto.RepairRequestDTO;
import com.phonerepair.dto.RepairRequestUpdateDTO;
import com.phonerepair.vo.Result;

public interface RepairService {
    Result createRepairRequest(Long userId, RepairRequestDTO repairRequestDTO);
    Result getUserRepairRequests(Long userId, String status, String startDate, String endDate, Integer page, Integer pageSize);
    Result getRepairRequestDetail(Long userId, String requestId);
    Result cancelRepairRequest(Long userId, String requestId);
    Result getRepairRequestLogs(Long userId, String requestId);
    Result getPhoneBrands();
    Result getModelsByBrand(Integer brandId);
    Result getFaultTypes();
    Result updateRepairRequest(Long userId, String requestId, RepairRequestUpdateDTO updateDTO);
    Result deleteRepairRequest(Long userId, String requestId);
}