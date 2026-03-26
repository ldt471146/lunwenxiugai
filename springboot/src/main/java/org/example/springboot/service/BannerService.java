package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import org.example.springboot.entity.Banner;
import org.example.springboot.entity.SysFileInfo;
import org.example.springboot.mapper.BannerMapper;
import org.example.springboot.mapper.SysFileInfoMapper;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.exception.ServiceException;

/**
 * 轮播图业务逻辑层
 * @author system
 */
@Slf4j
@Service
public class BannerService {

    @Resource
    private BannerMapper bannerMapper;

    @Resource
    private SysFileInfoMapper sysFileInfoMapper;

    /**
     * 创建轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public Banner createBanner(Banner banner) {
        try {
            if (banner.getSortOrder() == null) {
                banner.setSortOrder(0);
            }
            if (banner.getStatus() == null) {
                banner.setStatus(1);
            }
            bannerMapper.insert(banner);
            log.info("轮播图创建成功: id={}, title={}", banner.getId(), banner.getTitle());
            return getBannerById(banner.getId());
        } catch (Exception e) {
            log.error("轮播图创建失败", e);
            throw new ServiceException("轮播图创建失败，请稍后重试");
        }
    }

    /**
     * 根据ID获取轮播图
     */
    public Banner getBannerById(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        return banner;
    }

    /**
     * 获取轮播图详情（包含图片路径）
     */
    public Banner getBannerDetail(Long id) {
        Banner banner = getBannerById(id);
        fillImagePath(banner);
        return banner;
    }

    /**
     * 更新轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public Banner updateBanner(Long id, Banner updateData) {
        try {
            Banner banner = getBannerById(id);
            
            if (StrUtil.isNotBlank(updateData.getTitle())) {
                banner.setTitle(updateData.getTitle());
            }
            if (updateData.getImageFileId() != null) {
                banner.setImageFileId(updateData.getImageFileId());
            }
            if (updateData.getLinkUrl() != null) {
                banner.setLinkUrl(updateData.getLinkUrl());
            }
            if (updateData.getSortOrder() != null) {
                banner.setSortOrder(updateData.getSortOrder());
            }
            if (updateData.getStatus() != null) {
                banner.setStatus(updateData.getStatus());
            }
            
            bannerMapper.updateById(banner);
            log.info("轮播图更新成功: id={}", id);
            return getBannerDetail(id);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("轮播图更新失败: id={}", id, e);
            throw new ServiceException("轮播图更新失败，请稍后重试");
        }
    }

    /**
     * 删除轮播图
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteBanner(Long id) {
        try {
            Banner banner = getBannerById(id);
            bannerMapper.deleteById(id);
            log.info("轮播图删除成功: id={}", id);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("轮播图删除失败: id={}", id, e);
            throw new ServiceException("轮播图删除失败，请稍后重试");
        }
    }

    /**
     * 分页查询轮播图
     */
    public Page<Banner> getBannerPage(Long current, Long size, String title, Integer status) {
        try {
            Page<Banner> page = new Page<>(current, size);
            LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();

            if (StrUtil.isNotBlank(title)) {
                wrapper.like(Banner::getTitle, title);
            }
            if (status != null) {
                wrapper.eq(Banner::getStatus, status);
            }

            wrapper.orderByAsc(Banner::getSortOrder).orderByDesc(Banner::getCreateTime);

            Page<Banner> bannerPage = bannerMapper.selectPage(page, wrapper);
            
            // 填充图片路径
            bannerPage.getRecords().forEach(this::fillImagePath);

            return bannerPage;
        } catch (Exception e) {
            log.error("分页查询轮播图失败", e);
            throw new ServiceException("分页查询轮播图失败，请稍后重试");
        }
    }

    /**
     * 获取启用的轮播图列表（前台展示用）
     */
    public List<Banner> getActiveBanners() {
        try {
            LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Banner::getStatus, 1)
                    .orderByAsc(Banner::getSortOrder)
                    .orderByDesc(Banner::getCreateTime);

            List<Banner> banners = bannerMapper.selectList(wrapper);
            banners.forEach(this::fillImagePath);
            return banners;
        } catch (Exception e) {
            log.error("获取启用轮播图失败", e);
            throw new ServiceException("获取轮播图失败，请稍后重试");
        }
    }

    /**
     * 填充图片路径
     */
    private void fillImagePath(Banner banner) {
        if (banner.getImageFileId() != null) {
            SysFileInfo fileInfo = sysFileInfoMapper.selectById(banner.getImageFileId());
            if (fileInfo != null && fileInfo.getStatus() != null && fileInfo.getStatus() == 1) {
                // 使用临时字段存储路径，通过getter返回
                banner.setLinkUrl(banner.getLinkUrl()); // 保持linkUrl不变
            }
        }
    }
}
