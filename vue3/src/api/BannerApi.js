/**
 * 轮播图相关API接口
 * @author system
 */

import request from '@/utils/request'

/**
 * 创建轮播图
 */
export function createBanner(params, callbacks) {
  return request.post('/banner/create', params, callbacks)
}

/**
 * 获取轮播图详情
 */
export function getBannerDetail(params, callbacks) {
  return request.get(`/banner/${params.id}`, null, callbacks)
}

/**
 * 分页查询轮播图列表
 */
export function getBannerPage(params, callbacks) {
  return request.get('/banner/page', params, callbacks)
}

/**
 * 获取启用的轮播图列表（前台展示用）
 */
export function getActiveBanners(callbacks) {
  return request.get('/banner/active', null, callbacks)
}

/**
 * 更新轮播图
 */
export function updateBanner(params, callbacks) {
  const { id, ...updateData } = params
  return request.put(`/banner/${id}`, updateData, callbacks)
}

/**
 * 删除轮播图
 */
export function deleteBanner(params, callbacks) {
  return request.delete(`/banner/${params.id}`, callbacks)
}
