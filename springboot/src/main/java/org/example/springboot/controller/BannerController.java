package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.example.springboot.common.Result;
import org.example.springboot.entity.Banner;
import org.example.springboot.entity.SysFileInfo;
import org.example.springboot.mapper.SysFileInfoMapper;
import org.example.springboot.service.BannerService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 轮播图管理控制器
 * @author system
 */
@Tag(name = "轮播图管理", description = "轮播图的增删改查操作")
@RequestMapping("/banner")
@RestController
@Slf4j
@Validated
public class BannerController {

    @Resource
    private BannerService bannerService;

    @Resource
    private SysFileInfoMapper sysFileInfoMapper;

    /**
     * 创建轮播图
     */
    @Operation(summary = "创建轮播图", description = "创建新的轮播图")
    @PostMapping("/create")
    public Result<Map<String, Object>> createBanner(@Valid @RequestBody Banner banner) {
        log.info("创建轮播图请求: title={}", banner.getTitle());
        Banner created = bannerService.createBanner(banner);
        return Result.success(convertToResponse(created));
    }

    /**
     * 根据ID获取轮播图详情
     */
    @Operation(summary = "获取轮播图详情", description = "根据轮播图ID获取详细信息")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getBannerById(
            @Parameter(description = "轮播图ID") @PathVariable Long id) {
        log.info("获取轮播图详情请求: id={}", id);
        Banner banner = bannerService.getBannerDetail(id);
        return Result.success(convertToResponse(banner));
    }

    /**
     * 分页查询轮播图列表
     */
    @Operation(summary = "分页查询轮播图列表", description = "根据条件分页查询轮播图列表")
    @GetMapping("/page")
    public Result<Page<Map<String, Object>>> getBannerPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "标题关键词") @RequestParam(required = false) String title,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        
        log.info("分页查询轮播图列表: page={}, size={}, title={}", current, size, title);

        Page<Banner> bannerPage = bannerService.getBannerPage(current, size, title, status);
        
        // 转换为响应格式
        List<Map<String, Object>> records = bannerPage.getRecords().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        Page<Map<String, Object>> responsePage = new Page<>(bannerPage.getCurrent(), bannerPage.getSize(), bannerPage.getTotal());
        responsePage.setRecords(records);
        
        return Result.success(responsePage);
    }

    /**
     * 获取启用的轮播图列表（前台展示用）
     */
    @Operation(summary = "获取启用的轮播图列表", description = "获取所有启用状态的轮播图")
    @GetMapping("/active")
    public Result<List<Map<String, Object>>> getActiveBanners() {
        log.info("获取启用轮播图列表请求");
        List<Banner> banners = bannerService.getActiveBanners();
        List<Map<String, Object>> response = banners.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return Result.success(response);
    }

    /**
     * 更新轮播图
     */
    @Operation(summary = "更新轮播图", description = "更新轮播图信息")
    @PutMapping("/{id}")
    public Result<Map<String, Object>> updateBanner(
            @Parameter(description = "轮播图ID") @PathVariable Long id,
            @Valid @RequestBody Banner updateData) {
        log.info("更新轮播图请求: id={}", id);
        Banner updated = bannerService.updateBanner(id, updateData);
        return Result.success(convertToResponse(updated));
    }

    /**
     * 删除轮播图
     */
    @Operation(summary = "删除轮播图", description = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> deleteBanner(
            @Parameter(description = "轮播图ID") @PathVariable Long id) {
        log.info("删除轮播图请求: id={}", id);
        bannerService.deleteBanner(id);
        return Result.success();
    }

    /**
     * 转换为响应格式（包含图片路径）
     */
    private Map<String, Object> convertToResponse(Banner banner) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", banner.getId());
        response.put("title", banner.getTitle());
        response.put("imageFileId", banner.getImageFileId());
        response.put("linkUrl", banner.getLinkUrl());
        response.put("sortOrder", banner.getSortOrder());
        response.put("status", banner.getStatus());
        response.put("createTime", banner.getCreateTime());
        response.put("updateTime", banner.getUpdateTime());
        
        // 获取图片路径
        if (banner.getImageFileId() != null) {
            SysFileInfo fileInfo = sysFileInfoMapper.selectById(banner.getImageFileId());
            if (fileInfo != null && fileInfo.getStatus() != null && fileInfo.getStatus() == 1) {
                response.put("imagePath", fileInfo.getFilePath());
            }
        }
        
        return response;
    }
}
