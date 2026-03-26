<template>
  <div class="user-refunds-page">
    <!-- 页面头部 - 背景图样式 -->
    <div class="page-header refunds-header">
      <div class="page-header-content">
        <h1 class="page-header-title">我的退款</h1>
        <p class="page-header-subtitle">查看退款申请 · 管理退款状态</p>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="user-refunds-container">
      <!-- 退款状态筛选 -->
      <div class="refund-tabs">
        <a-radio-group v-model="currentStatus" button-style="solid" @change="handleStatusChange">
          <a-radio-button :value="null">全部申请</a-radio-button>
          <a-radio-button :value="0">待审核</a-radio-button>
          <a-radio-button :value="1">已批准</a-radio-button>
          <a-radio-button :value="2">已拒绝</a-radio-button>
          <a-radio-button :value="3">已退款</a-radio-button>
          <a-radio-button :value="4">已取消</a-radio-button>
        </a-radio-group>
      </div>

      <!-- 退款列表 -->
      <div class="refund-list">
        <a-card v-for="refund in refundList" :key="refund.id" class="refund-card">
          <div class="refund-header">
            <span class="refund-no">订单号: {{ refund.orderNo }}</span>
            <a-tag :color="getStatusColor(refund.status)">{{ refund.statusName }}</a-tag>
          </div>
          
          <div class="refund-content">
            <div class="refund-reason">
              <span class="reason-label">退款原因:</span>
              <span class="reason-value">{{ refund.refundReason }}</span>
            </div>
            
            <div class="refund-amount">
              <span class="amount-label">退款金额:</span>
              <span class="amount-value">¥{{ refund.refundAmount }}</span>
            </div>
            
            <div class="refund-actions">
              <a-button type="link" @click="viewRefundDetail(refund.id)">查看详情</a-button>
              <a-button
                v-if="refund.status === 0 || refund.status === 1"
                type="link"
                danger
                @click="handleCancelRefund(refund.id)"
              >
                取消申请
              </a-button>
            </div>
          </div>
          
          <div class="refund-footer">
            <span class="refund-time">申请时间: {{ formatDate(refund.createTime) }}</span>
            <span v-if="refund.auditTime" class="refund-audit-time">审核时间: {{ formatDate(refund.auditTime) }}</span>
          </div>
        </a-card>
        
        <a-empty v-if="refundList.length === 0" description="暂无退款申请" />
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <a-pagination
          v-model="currentPage"
          :page-size="pageSize"
          :total="total"
          show-size-changer
          @change="loadRefundList"
        />
      </div>
    </div>

    <!-- 退款详情对话框 -->
    <a-modal
      v-model="detailModalVisible"
      title="退款详情"
      width="700px"
      :footer="null"
    >
      <div v-if="refundDetail" class="refund-detail-content">
        <a-descriptions title="基本信息" :column="2" bordered>
          <a-descriptions-item label="订单号">{{ refundDetail.orderNo }}</a-descriptions-item>
          <a-descriptions-item label="退款状态">
            <a-tag :color="getStatusColor(refundDetail.status)">{{ refundDetail.statusName }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="申请时间">{{ formatDate(refundDetail.createTime) }}</a-descriptions-item>
          <a-descriptions-item label="审核时间">{{ refundDetail.auditTime ? formatDate(refundDetail.auditTime) : '-' }}</a-descriptions-item>
        </a-descriptions>

        <a-descriptions title="退款信息" :column="1" bordered style="margin-top: 20px;">
          <a-descriptions-item label="退款金额">
            <span style="color: #ff4d4f; font-weight: bold;">¥{{ refundDetail.refundAmount }}</span>
          </a-descriptions-item>
          <a-descriptions-item label="退款原因">{{ refundDetail.refundReason }}</a-descriptions-item>
          <a-descriptions-item v-if="refundDetail.auditRemark" label="审核备注">{{ refundDetail.auditRemark }}</a-descriptions-item>
        </a-descriptions>

        <div v-if="refundDetail.refundTime" style="margin-top: 20px;">
          <span style="font-weight: 600; color: #1890ff;">退款时间: {{ formatDate(refundDetail.refundTime) }}</span>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { Modal, message } from 'ant-design-vue';
import { getUserRefundPage, getRefundDetail, cancelRefund } from '@/api/RefundApi';
import '@/styles/page-header.css';

// 数据
const refundList = ref([]);
const currentStatus = ref(null);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 详情相关
const detailModalVisible = ref(false);
const refundDetail = ref(null);

// 加载退款列表
const loadRefundList = () => {
  const params = {
    current: currentPage.value,
    size: pageSize.value
  };
  
  if (currentStatus.value !== null) {
    params.status = currentStatus.value;
  }
  
  getUserRefundPage(params, {
    onSuccess: (res) => {
      refundList.value = res.records || [];
      total.value = res.total || 0;
    }
  });
};

// 状态改变
const handleStatusChange = () => {
  currentPage.value = 1;
  loadRefundList();
};

// 查看详情
const viewRefundDetail = (refundId) => {
  getRefundDetail(refundId, {
    onSuccess: (data) => {
      refundDetail.value = data;
      detailModalVisible.value = true;
    },
    onError: (error) => {
      message.error('获取退款详情失败：' + error.message);
    }
  });
};

// 取消退款申请
const handleCancelRefund = (refundId) => {
  Modal.confirm({
    title: '确认取消',
    content: '确定要取消该退款申请吗？',
    onOk: () => {
      cancelRefund(refundId, {
        successMsg: '退款申请已取消',
        onSuccess: () => {
          loadRefundList();
        }
      });
    }
  });
};

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    0: 'orange',
    1: 'blue',
    2: 'red',
    3: 'green',
    4: 'default'
  };
  return colorMap[status] || 'default';
};

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleString('zh-CN');
};

// 页面加载
onMounted(() => {
  loadRefundList();
});
</script>

<style scoped>
/* 新中式配色 */
.user-refunds-page {
  min-height: 100vh;
  background: #faf8f3; /* 宣纸白 */
}

.user-refunds-container {
  padding: 32px 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.refund-tabs {
  margin-bottom: 24px;
}

.refund-tabs :deep(.ant-radio-button-wrapper) {
  border-color: #e8e8e8;
  color: #666;
  font-weight: 500;
}

.refund-tabs :deep(.ant-radio-button-wrapper):hover {
  color: #8b4513;
}

.refund-tabs :deep(.ant-radio-button-wrapper-checked) {
  background: linear-gradient(135deg, #8b4513 0%, #a0522d 100%);
  border-color: #8b4513;
  color: #fff;
}

.refund-tabs :deep(.ant-radio-button-wrapper-checked):hover {
  color: #fff;
}

.refund-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.refund-card {
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.08);
  border: 1px solid #e8e8e8;
}

.refund-card:hover {
  box-shadow: 0 8px 20px rgba(139, 69, 19, 0.15);
  transform: translateY(-2px);
}

.refund-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 14px;
  border-bottom: 2px solid #e8e8e8;
  margin-bottom: 14px;
}

.refund-no {
  font-size: 15px;
  color: #666;
  font-weight: 500;
}

.refund-content {
  display: grid;
  grid-template-columns: 1fr auto auto;
  gap: 20px;
  align-items: center;
  padding: 14px 0;
}

.refund-reason {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.reason-label {
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

.reason-value {
  font-size: 15px;
  color: #2c2c2c;
}

.refund-amount {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.amount-label {
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

.amount-value {
  font-size: 20px;
  font-weight: 700;
  color: #ff4d4f;
}

.refund-actions {
  display: flex;
  gap: 10px;
}

.refund-actions :deep(.ant-btn-link) {
  color: #8b4513;
}

.refund-actions :deep(.ant-btn-link):hover {
  color: #a0522d;
}

.refund-actions :deep(.ant-btn-link.ant-btn-dangerous) {
  color: #c5322d;
}

.refund-footer {
  padding-top: 14px;
  border-top: 2px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #999;
}

.pagination {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

.pagination :deep(.ant-pagination-item-active) {
  border-color: #8b4513;
  background: #8b4513;
}

.pagination :deep(.ant-pagination-item-active a) {
  color: #fff;
}

.refund-detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.refund-detail-content :deep(.ant-descriptions-title) {
  font-size: 16px;
  font-weight: 600;
  color: #1890ff;
}

.refund-detail-content :deep(.ant-descriptions-item-label) {
  font-weight: 500;
  background-color: #fafafa;
}
</style>
