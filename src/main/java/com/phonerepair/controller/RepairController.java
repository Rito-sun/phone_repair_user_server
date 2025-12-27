package com.phonerepair.controller;

import com.phonerepair.dto.RepairRequestDTO;
import com.phonerepair.dto.RepairRequestUpdateDTO;
import com.phonerepair.service.RepairService;
import com.phonerepair.util.JwtUtil;
import com.phonerepair.vo.Result;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/repair")
@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
public class RepairController {

    @Autowired
    private RepairService repairService;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 创建维修订单
     */
    @PostMapping("/request")
    public Result createRepairRequest(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody RepairRequestDTO repairRequestDTO) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("创建维修订单: userId={}, data={}", userId, repairRequestDTO);
            return repairService.createRepairRequest(userId, repairRequestDTO);
        } catch (Exception e) {
            log.error("创建维修订单失败: ", e);
            return Result.error("创建维修订单失败: " + e.getMessage());
        }
    }




    /**
     * 获取用户的维修订单列表
     */
    @GetMapping("/user/requests")
    public Result getUserRepairRequests(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("获取用户维修订单: userId={}, status={}, page={}, pageSize={}",
                    userId, status, page, pageSize);
            return repairService.getUserRepairRequests(userId, status, startDate, endDate, page, pageSize);
        } catch (Exception e) {
            log.error("获取用户维修订单失败: ", e);
            return Result.error("获取用户维修订单失败: " + e.getMessage());
        }
    }




    /**
     * 获取订单详情
     */
    @GetMapping("/request/{requestId}")
    public Result getRepairRequestDetail(
            @RequestHeader("Authorization") String token,
            @PathVariable String requestId) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("获取订单详情: userId={}, requestId={}", userId, requestId);
            return repairService.getRepairRequestDetail(userId, requestId);
        } catch (Exception e) {
            log.error("获取订单详情失败: ", e);
            return Result.error("获取订单详情失败: " + e.getMessage());
        }
    }




    /**
     * 修改订单
     */
    @PutMapping("/request/{requestId}")
    public Result updateRepairRequest(
            @RequestHeader("Authorization") String token,
            @PathVariable String requestId,
            @Valid @RequestBody RepairRequestUpdateDTO updateDTO) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("修改订单: userId={}, requestId={}, data={}", userId, requestId, updateDTO);
            return repairService.updateRepairRequest(userId, requestId, updateDTO);
        } catch (Exception e) {
            log.error("修改订单失败: ", e);
            return Result.error("修改订单失败: " + e.getMessage());
        }
    }




    /**
     * 取消订单
     */
    @PutMapping("/request/{requestId}/cancel")
    public Result cancelRepairRequest(
            @RequestHeader("Authorization") String token,
            @PathVariable String requestId) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("取消订单: userId={}, requestId={}", userId, requestId);
            return repairService.cancelRepairRequest(userId, requestId);
        } catch (Exception e) {
            log.error("取消订单失败: ", e);
            return Result.error("取消订单失败: " + e.getMessage());
        }
    }



    /**
     * 删除订单
     */
    @DeleteMapping("/request/{requestId}")
    public Result deleteRepairRequest(
            @RequestHeader("Authorization") String token,
            @PathVariable String requestId) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("删除订单: userId={}, requestId={}", userId, requestId);
            return repairService.deleteRepairRequest(userId, requestId);
        } catch (Exception e) {
            log.error("删除订单失败: ", e);
            return Result.error("删除订单失败: " + e.getMessage());
        }
    }




    /**
     * 获取订单日志
     */
    @GetMapping("/request/{requestId}/logs")
    public Result getRepairRequestLogs(
            @RequestHeader("Authorization") String token,
            @PathVariable String requestId) {
        try {
            String jwtToken = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(jwtToken);

            log.info("获取订单日志: userId={}, requestId={}", userId, requestId);
            return repairService.getRepairRequestLogs(userId, requestId);
        } catch (Exception e) {
            log.error("获取订单日志失败: ", e);
            return Result.error("获取订单日志失败: " + e.getMessage());
        }
    }







    /**
     * 获取手机品牌列表
     */
    @GetMapping("/brands")
    public Result getPhoneBrands() {
        try {
            log.info("获取手机品牌列表");
            return repairService.getPhoneBrands();
        } catch (Exception e) {
            log.error("获取手机品牌列表失败: ", e);
            return Result.error("获取手机品牌列表失败");
        }
    }

    /**
     * 根据品牌获取型号
     */
    @GetMapping("/models/{brandId}")
    public Result getModelsByBrand(@PathVariable Integer brandId) {
        try {
            log.info("获取手机型号: brandId={}", brandId);
            return repairService.getModelsByBrand(brandId);
        } catch (Exception e) {
            log.error("获取手机型号失败: ", e);
            return Result.error("获取手机型号失败");
        }
    }

    /**
     * 获取故障类型列表
     */
    @GetMapping("/fault-types")
    public Result getFaultTypes() {
        try {
            log.info("获取故障类型列表");
            return repairService.getFaultTypes();
        } catch (Exception e) {
            log.error("获取故障类型列表失败: ", e);
            return Result.error("获取故障类型列表失败");
        }
    }
}