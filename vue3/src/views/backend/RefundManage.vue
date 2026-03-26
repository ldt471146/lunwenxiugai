<template>
  <div class="refund-manage-container">
    <h2>退款管理</h2>

    <!-- 查询条件 -->
    <a-card class="search-card">
      <a-form layout="inline">
        <a-form-item label="退款状态">
          <a-select v-model:value="searchParams.status" style="width: 150px;" placeholder="全部状态">
            <a-select-option :value="null">全部状态</a-select-option>
            <a-select-option :value="0">待审核</a-select-option>
            <a-select-option :value="1">已批准</a-select-option>
            <a-select-option :value="2">已拒绝</a-select-option>
            <a-select-option :value="3">已退款</a-select-option>
            <a-select-option :value="4">已取消</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item>
          <a-button type="primary" @click="handleSearch">查询</a-button>
          <a-button style="margin-left: 8px;" @click="handleReset">重置</a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 退款列表 -->
    <a-card class="table-card">
      <a-table
        :dataSource="refundList"
        :columns="columns"
        :loading="loading"
        :pagination="{
          current: currentPage,
          pageSize: pageSize,
          total: total,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total) => `共 ${total} 条`
        }"
        @change="handleTableChange"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">{{ record.statusName }}</a-tag>
          </template>
          <template v-else-if="column.key === 'refundAmount'">
            <span style="color: #ff4d4f; font-weight: bold;">¥{{ record.refundAmount }}</span>
          </template>
          <template v-else-if="column.key === 'createTime'">
            {{ formatDate(record.createTime) }}
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="viewRefundDetail(record.id)">查看</a-button>
              <a-button
                v-if="record.status === 0"
                type="link"
                size="small"
                @click="handleAudit(record)"
              >
                审核
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 审核对话框 -->
    <a-modal
      v-model:open="auditModalVisible"
      title="退款审核"
      @ok="handleAuditSubmit"
      @cancel="auditModalVisible = false"
    >
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="订单号">
          <span>{{ currentRefund?.orderNo }}</span>
        </a-form-item>
        <a-form-item label="退款金额">
          <span style="color: #ff4d4f; font-weight: bold;">¥{{ currentRefund?.refundAmount }}</span>
        </a-form-item>
        <a-form-item label="退款原因">
          <span>{{ currentRefund?.refundReason }}</span>
        </a-form-item>
        <a-form-item label="审核状态" required>
          <a-select v-model:value="auditStatus" placeholder="请选择审核状态">
            <a-select-option :value="1">已批准</a-select-option>
            <a-select-option :value="2">已拒绝</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="审核备注">
          <a-textarea v-model:value="auditRemark" placeholder="请输入审核备注" :rows="4" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 退款详情对话框 -->
    <a-modal
      v-model:open="detailModalVisible"
      title="退款详情"
      width="800px"
      :footer="null"
    >
      <div v-if="refundDetail" class="refund-detail-content">
        <!-- 基本信息 -->
        <a-descriptions title="基本信息" :column="2" bordered>
          <a-descriptions-item label="订单号">{{ refundDetail.orderNo }}</a-descriptions-item>
          <a-descriptions-item label="退款状态">
            <a-tag :color="getStatusColor(refundDetail.status)">{{ refundDetail.statusName }}</a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="申请时间">{{ formatDate(refundDetail.createTime) }}</a-descriptions-item>
          <a-descriptions-item label="审核时间">{{ refundDetail.auditTime ? formatDate(refundDetail.auditTime) : '-' }}</a-descriptions-item>
        </a-descriptions>

        <!-- 退款信息 -->
        <a-descriptions title="退款信息" :column="1" bordered style="margin-top: 20px;">
          <a-descriptions-item label="退款金额">
            <span style="color: #ff4d4f; font-weight: bold;">¥{{ refundDetail.refundAmount }}</span>
          </a-descriptions-item>
          <a-descriptions-item label="退款原因">{{ refundDetail.refundReason }}</a-descriptions-item>
          <a-descriptions-item v-if="refundDetail.auditRemark" label="审核备注">{{ refundDetail.auditRemark }}</a-descriptions-item>
        </a-descriptions>

        <!-- 退款时间 -->
        <div v-if="refundDetail.refundTime" style="margin-top: 20px;">
          <span style="font-weight: 600; color: #1890ff;">退款时间: {{ formatDate(refundDetail.refundTime) }}</span>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import { getAdminRefundPage, getRefundDetail, auditRefund } from '@/api/RefundApi';

// 数据
const refundList = ref([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const searchParams = reactive({
  status: null
});

const auditModalVisible = ref(false);
const currentRefund = ref(null);
const auditStatus = ref(null);
const auditRemark = ref('');

// 退款详情相关
const detailModalVisible = ref(false);
const refundDetail = ref(null);

// 表格列定义
const columns = [
  {
    title: '订单号',
    key: 'orderNo',
    dataIndex: 'orderNo',
    width: 200
  },
  {
    title: '用户ID',
    key: 'userId',
    dataIndex: 'userId',
    width: 100
  },
  {
    title: '退款金额',
    key: 'refundAmount',
    dataIndex: 'refundAmount',
    width: 120
  },
  {
    title: '退款原因',
    key: 'refundReason',
    dataIndex: 'refundReason',
    width: 200
  },
  {
    title: '退款状态',
    key: 'status',
    dataIndex: 'status',
    width: 100
  },
  {
    title: '申请时间',
    key: 'createTime',
    dataIndex: 'createTime',
    width: 180
  },
  {
    title: '操作',
    key: 'action',
    width: 150,
    fixed: 'right'
  }
];

// 加载退款列表
const loadRefundList = () => {
  loading.value = true;
  
  const params = {
    current: currentPage.value,
    size: pageSize.value
  };
  
  if (searchParams.status !== null) {
    params.status = searchParams.status;
  }
  
  getAdminRefundPage(params, {
    onSuccess: (res) => {
      refundList.value = res.records || [];
      total.value = res.total || 0;
      loading.value = false;
    },
    onError: () => {
      loading.value = false;
    }
  });
};

// 查询
const handleSearch = () => {
  currentPage.value = 1;
  loadRefundList();
};

// 重置
const handleReset = () => {
  searchParams.status = null;
  currentPage.value = 1;
  loadRefundList();
};

// 表格变化
const handleTableChange = (pagination) => {
  currentPage.value = pagination.current;
  pageSize.value = pagination.pageSize;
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

// 审核
const handleAudit = (refund) => {
  currentRefund.value = refund;
  auditStatus.value = null;
  auditRemark.value = '';
  auditModalVisible.value = true;
};

// 审核提交
const handleAuditSubmit = () => {
  if (!auditStatus.value) {
    message.error('请选择审核状态');
    return;
  }
  
  auditRefund({
    refundId: currentRefund.value.id,
    status: auditStatus.value,
    auditRemark: auditRemark.value
  }, {
    successMsg: '审核成功',
    onSuccess: () => {
      auditModalVisible.value = false;
      loadRefundList();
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
.refund-manage-container {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: 500;
}

.search-card {
  margin-bottom: 16px;
}

.table-card {
  background-color: #fff;
}

/* 退款详情对话框样式 */
.refund-detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.refund-detail-content h4 {
  margin-bottom: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #1890ff;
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
