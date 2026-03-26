import request from "@/utils/request";

/**
 * @description 申请退款
 * @param {object} params - 退款申请参数
 * @param {number} params.orderId - 订单ID
 * @param {number} params.refundAmount - 退款金额
 * @param {string} params.refundReason - 退款原因
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function createRefund(params, callbacks = {}) {
  return request.post('/shop/refund', params, callbacks);
}

/**
 * @description 获取退款详情
 * @param {number} refundId - 退款ID
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getRefundDetail(refundId, callbacks = {}) {
  return request.get(`/shop/refund/${refundId}`, null, callbacks);
}

/**
 * @description 分页查询用户退款列表
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 退款状态
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getUserRefundPage(params, callbacks = {}) {
  return request.get('/shop/refund/page', params, callbacks);
}

/**
 * @description 分页查询管理员退款列表
 * @param {object} params - 查询参数
 * @param {number} [params.current=1] - 当前页码
 * @param {number} [params.size=10] - 每页大小
 * @param {number} [params.status] - 退款状态
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function getAdminRefundPage(params, callbacks = {}) {
  return request.get('/shop/refund/admin/page', params, callbacks);
}

/**
 * @description 审核退款（管理员）
 * @param {object} params - 审核参数
 * @param {number} params.refundId - 退款ID
 * @param {number} params.status - 审核状态 (1已批准 2已拒绝)
 * @param {string} [params.auditRemark] - 审核备注
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function auditRefund(params, callbacks = {}) {
  return request.put('/shop/refund/audit', params, callbacks);
}

/**
 * @description 取消退款
 * @param {number} refundId - 退款ID
 * @param {object} [callbacks={}] - 回调函数
 * @returns {Promise}
 */
export function cancelRefund(refundId, callbacks = {}) {
  return request.put(`/shop/refund/${refundId}/cancel`, null, callbacks);
}
