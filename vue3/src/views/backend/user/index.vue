<template>
  <div class="user-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-users"></i>
        用户管理
      </h2>
    </div>

    <a-card class="box-card">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <a-space :size="[16, 16]" wrap>
          <a-input
            v-model:value="searchForm.username"
            placeholder="用户名"
            class="search-input"
            allow-clear
            @pressEnter="handleSearch"
          >
            <template #prefix>
              <i class="fas fa-user"></i>
            </template>
          </a-input>
          
          <a-input
            v-model:value="searchForm.email"
            placeholder="邮箱"
            class="search-input"
            allow-clear
            @pressEnter="handleSearch"
          >
            <template #prefix>
              <i class="fas fa-envelope"></i>
            </template>
          </a-input>
          
          <a-select
            v-model:value="searchForm.userType"
            placeholder="用户类型"
            class="search-select"
            allow-clear
          >
            <a-select-option value="ADMIN">管理员</a-select-option>
            <a-select-option value="USER">普通用户</a-select-option>
          </a-select>
          
          <a-select
            v-model:value="searchForm.status"
            placeholder="状态"
            class="search-select"
            allow-clear
          >
            <a-select-option value="1">正常</a-select-option>
            <a-select-option value="0">被封禁</a-select-option>
    
          </a-select>
          
          <a-button type="primary" @click="handleSearch">
            <template #icon>
              <i class="fas fa-search"></i>
            </template>
            搜索
          </a-button>
          
          <a-button @click="handleReset">
            <template #icon>
              <i class="fas fa-redo"></i>
            </template>
            重置
          </a-button>
        </a-space>
      </div>

      <!-- 操作栏 -->
      <div class="action-bar">
        <a-space>
          <a-button type="primary" @click="handleAdd">
            <template #icon>
              <i class="fas fa-plus"></i>
            </template>
            新增用户
          </a-button>
          
        </a-space>
      </div>

      <!-- 用户表格 -->
      <a-table
        :columns="columns"
        :data-source="userList"
        :loading="loading"
        :pagination="pagination"
        :row-selection="rowSelection"
        :row-key="record => record.id"
        :scroll="{ x: 1200 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <!-- 头像 -->
          <template v-if="column.key === 'avatar'">
            <a-avatar :src="getAvatarUrl(record.avatar)" :size="40">
              {{ record.name?.charAt(0) || record.username?.charAt(0) }}
            </a-avatar>
          </template>

          <!-- 性别 -->
          <template v-else-if="column.key === 'sex'">
            <a-tag :color="record.sex === '男' ? 'blue' : 'pink'">
              {{ record.sex || '未知' }}
            </a-tag>
          </template>

          <!-- 用户类型 -->
          <template v-else-if="column.key === 'userType'">
            <a-tag :color="record.userType === 'ADMIN' ? 'red' : 'green'">
              {{ getUserTypeLabel(record.userType) }}
            </a-tag>
          </template>

          <!-- 状态 -->
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ getStatusLabel(record.status) }}
            </a-tag>
          </template>

          <!-- 创建时间 -->
          <template v-else-if="column.key === 'createdAt'">
            {{ formatDate(record.createdAt) }}
          </template>

          <!-- 操作 -->
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleView(record)">
                <i class="fas fa-eye"></i> 查看
              </a-button>
              <a-button type="link" size="small" @click="handleEdit(record)">
                <i class="fas fa-edit"></i> 编辑
              </a-button>
              <a-dropdown>
                <a-button type="link" size="small">
                  更多 <i class="fas fa-caret-down"></i>
                </a-button>
                <template #overlay>
                  <a-menu>
                    <a-menu-item @click="handleResetPassword(record)">
                      <i class="fas fa-key"></i> 重置密码
                    </a-menu-item>
                    <a-menu-divider />
                    <a-menu-item 
                      :class="{ 'text-danger': record.status === 1 }"
                      @click="handleToggleStatus(record)"
                    >
                      <i :class="record.status === 1 ? 'fas fa-ban' : 'fas fa-check-circle'"></i>
                      {{ record.status === 1 ? '封禁用户' : '解封用户' }}
                    </a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 编辑/新增对话框 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      :width="600"
      @ok="handleSubmit"
      @cancel="handleCancel"
    >
      <a-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 16 }"
      >
        <a-form-item label="用户名" name="username">
          <a-input 
            v-model:value="formData.username" 
            placeholder="请输入用户名"
            :disabled="isEdit"
          />
        </a-form-item>

        <a-form-item label="姓名" name="name">
          <a-input v-model:value="formData.name" placeholder="请输入姓名" />
        </a-form-item>

        <a-form-item label="邮箱" name="email">
          <a-input v-model:value="formData.email" placeholder="请输入邮箱" />
        </a-form-item>

        <a-form-item label="手机号" name="phone">
          <a-input v-model:value="formData.phone" placeholder="请输入手机号" />
        </a-form-item>

        <a-form-item label="性别" name="sex">
          <a-select v-model:value="formData.sex" placeholder="请选择性别">
            <a-select-option value="男">男</a-select-option>
            <a-select-option value="女">女</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item label="用户类型" name="userType">
          <a-select v-model:value="formData.userType" placeholder="请选择用户类型">
            <a-select-option value="ADMIN">管理员</a-select-option>
            <a-select-option value="USER">普通用户</a-select-option>
          </a-select>
        </a-form-item>

        <a-form-item v-if="!isEdit" label="密码" name="password">
          <a-input-password 
            v-model:value="formData.password" 
            placeholder="请输入密码"
          />
        </a-form-item>

        <a-form-item v-if="!isEdit" label="确认密码" name="confirmPassword">
          <a-input-password 
            v-model:value="formData.confirmPassword" 
            placeholder="请再次输入密码"
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 重置密码对话框 -->
    <a-modal
      v-model:open="resetPasswordVisible"
      title="重置密码"
      :width="500"
      @ok="handleResetPasswordSubmit"
      @cancel="resetPasswordVisible = false"
    >
      <a-form :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <a-form-item label="用户名">
          <span>{{ resetPasswordUser?.username }}</span>
        </a-form-item>
        <a-form-item label="姓名">
          <span>{{ resetPasswordUser?.name || '-' }}</span>
        </a-form-item>
        <a-form-item label="新密码">
          <a-input-password 
            v-model:value="newPassword" 
            placeholder="请输入新密码（默认：123456）"
          />
        </a-form-item>
        <a-alert
          message="提示"
          description="重置后用户需要使用新密码登录。建议设置为默认密码（如：123456），并通知用户及时修改。"
          type="info"
          show-icon
          style="margin-top: 16px"
        />
      </a-form>
    </a-modal>

    <!-- 用户详情对话框 -->
    <a-modal
      v-model:open="detailVisible"
      title="用户详情"
      :width="700"
      :footer="null"
      centered
    >
      <div v-if="currentUser" class="user-detail-modal">
        <!-- 用户头像和基本信息 -->
        <div class="user-header">
          <a-avatar :src="getAvatarUrl(currentUser.avatar)" :size="80" class="user-avatar">
            {{ currentUser.name?.charAt(0) || currentUser.username?.charAt(0) }}
          </a-avatar>
          <div class="user-basic-info">
            <h3 class="user-name">{{ currentUser.name || currentUser.username }}</h3>
            <div class="user-tags">
              <a-tag :color="currentUser.userType === 'ADMIN' ? 'red' : 'green'">
                <i class="fas fa-user-shield" v-if="currentUser.userType === 'ADMIN'"></i>
                <i class="fas fa-user" v-else></i>
                {{ getUserTypeLabel(currentUser.userType) }}
              </a-tag>
              <a-tag :color="getStatusColor(currentUser.status)">
                <i class="fas fa-circle"></i>
                {{ getStatusLabel(currentUser.status) }}
              </a-tag>
            </div>
          </div>
        </div>

        <!-- 详细信息 -->
        <a-divider style="margin: 20px 0;" />
        
        <a-descriptions bordered :column="2" size="middle">
          <a-descriptions-item label="用户ID" :span="2">
            <a-typography-text copyable>{{ currentUser.id }}</a-typography-text>
          </a-descriptions-item>
          
          <a-descriptions-item label="用户名">
            <span class="info-text">
              <i class="fas fa-user icon"></i>
              {{ currentUser.username }}
            </span>
          </a-descriptions-item>
          
          <a-descriptions-item label="姓名">
            <span class="info-text">
              <i class="fas fa-signature icon"></i>
              {{ currentUser.name || '-' }}
            </span>
          </a-descriptions-item>
          
          <a-descriptions-item label="邮箱" :span="2">
            <span class="info-text">
              <i class="fas fa-envelope icon"></i>
              {{ currentUser.email }}
            </span>
          </a-descriptions-item>
          
          <a-descriptions-item label="手机号" :span="2">
            <span class="info-text">
              <i class="fas fa-phone icon"></i>
              {{ currentUser.phone || '-' }}
            </span>
          </a-descriptions-item>
          
          <a-descriptions-item label="性别">
            <a-tag :color="currentUser.sex === '男' ? 'blue' : 'pink'">
              <i class="fas fa-venus-mars"></i>
              {{ currentUser.sex || '未知' }}
            </a-tag>
          </a-descriptions-item>
          
          <a-descriptions-item label="用户类型">
            <a-tag :color="currentUser.userType === 'ADMIN' ? 'red' : 'green'">
              {{ getUserTypeLabel(currentUser.userType) }}
            </a-tag>
          </a-descriptions-item>
          
          <a-descriptions-item label="账号状态" :span="2">
            <a-tag :color="getStatusColor(currentUser.status)">
              {{ getStatusLabel(currentUser.status) }}
            </a-tag>
          </a-descriptions-item>
          
          <a-descriptions-item label="创建时间" :span="2">
            <span class="info-text">
              <i class="fas fa-clock icon"></i>
              {{ formatDate(currentUser.createdAt) }}
            </span>
          </a-descriptions-item>
          
          <a-descriptions-item label="最后更新" :span="2">
            <span class="info-text">
              <i class="fas fa-history icon"></i>
              {{ formatDate(currentUser.updatedAt) }}
            </span>
          </a-descriptions-item>
        </a-descriptions>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { useUserStore } from '@/store/user'
import { getUserPage, register, updateUser, adminResetPassword } from '@/api/user'

const userStore = useUserStore()
const baseAPI = import.meta.env.VITE_BASE_API || '/api'

// 当前登录用户ID
const currentUserId = computed(() => userStore.userId)

// 搜索表单
const searchForm = reactive({
  username: '',
  email: '',
  userType: undefined,
  status: undefined
})

// 表格数据
const userList = ref([])
const loading = ref(false)
const selectedRowKeys = ref([])

// 分页配置
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total) => `共 ${total} 条`
})

// 表格列配置
const columns = [
  {
    title: '头像',
    key: 'avatar',
    width: 80,
    align: 'center'
  },
  {
    title: '用户名',
    dataIndex: 'username',
    key: 'username',
    width: 120
  },
  {
    title: '姓名',
    dataIndex: 'name',
    key: 'name',
    width: 100
  },
  {
    title: '邮箱',
    dataIndex: 'email',
    key: 'email',
    width: 180
  },
  {
    title: '手机号',
    dataIndex: 'phone',
    key: 'phone',
    width: 130
  },
  {
    title: '性别',
    key: 'sex',
    width: 80,
    align: 'center'
  },
  {
    title: '用户类型',
    key: 'userType',
    width: 100,
    align: 'center'
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    align: 'center'
  },
  {
    title: '创建时间',
    key: 'createdAt',
    width: 180
  },
  {
    title: '操作',
    key: 'action',
    width: 240,
    fixed: 'right',
    align: 'center'
  }
]

// 行选择配置
const rowSelection = computed(() => ({
  selectedRowKeys: selectedRowKeys.value,
  onChange: (keys) => {
    selectedRowKeys.value = keys
  },
  getCheckboxProps: (record) => ({
    disabled: record.id === currentUserId.value
  })
}))

// 对话框相关
const modalVisible = ref(false)
const modalTitle = ref('新增用户')
const isEdit = ref(false)
const formRef = ref()
const formData = reactive({
  username: '',
  name: '',
  email: '',
  phone: '',
  sex: undefined,
  userType: undefined,
  password: '',
  confirmPassword: ''
})

// 表单验证规则
const formRules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  userType: [
    { required: true, message: '请选择用户类型', trigger: 'change' }
  ],
  password: isEdit.value ? [] : [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: isEdit.value ? [] : [
    { required: true, message: '请再次输入密码', trigger: 'blur' }
  ]
}))

// 获取用户列表
const fetchUserList = async () => {
  loading.value = true
  try {
    const params = {
      currentPage: pagination.current,
      size: pagination.pageSize,
      username: searchForm.username || undefined,
      email: searchForm.email || undefined,
      userType: searchForm.userType || undefined,
      status: searchForm.status || undefined
    }
    
    const res = await getUserPage(params)
    userList.value = res.records || []
    pagination.total = res.total || 0
  } catch (error) {
    message.error(error.message || '获取用户列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchUserList()
}

// 重置
const handleReset = () => {
  searchForm.username = ''
  searchForm.email = ''
  searchForm.userType = undefined
  searchForm.status = undefined
  pagination.current = 1
  fetchUserList()
}

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  fetchUserList()
}

// 新增
const handleAdd = () => {
  modalTitle.value = '新增用户'
  isEdit.value = false
  currentEditId.value = null
  resetForm()
  modalVisible.value = true
}

// 编辑用户
const currentEditId = ref(null)

const handleEdit = (record) => {
  modalTitle.value = '编辑用户'
  isEdit.value = true
  currentEditId.value = record.id
  
  // 填充表单数据
  formData.username = record.username
  formData.name = record.name
  formData.email = record.email
  formData.phone = record.phone
  formData.sex = record.sex
  formData.userType = record.userType
  formData.password = ''
  formData.confirmPassword = ''
  
  modalVisible.value = true
}

// 切换用户状态（封禁/解封）
const handleToggleStatus = (record) => {
  const newStatus = record.status === 1 ? 0 : 1
  const actionText = newStatus === 0 ? '封禁' : '解封'
  
  Modal.confirm({
    title: `确定要${actionText}该用户吗？`,
    content: `用户：${record.name || record.username}`,
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      try {
        await updateUser(record.id, { status: newStatus })
        message.success(`${actionText}成功`)
        fetchUserList()
      } catch (error) {
        message.error(`${actionText}失败：` + error.message)
      }
    }
  })
}

// 重置密码
const resetPasswordVisible = ref(false)
const resetPasswordUser = ref(null)
const newPassword = ref('123456')

const handleResetPassword = (record) => {
  resetPasswordUser.value = record
  newPassword.value = '123456'
  resetPasswordVisible.value = true
}

const handleResetPasswordSubmit = async () => {
  if (!newPassword.value) {
    message.error('请输入新密码')
    return
  }
  
  if (newPassword.value.length < 6) {
    message.error('密码长度不能少于6位')
    return
  }
  
  try {
    await adminResetPassword(resetPasswordUser.value.id, newPassword.value)
    message.success('密码重置成功')
    resetPasswordVisible.value = false
  } catch (error) {
    message.error('密码重置失败：' + error.message)
  }
}

// 查看用户详情
const detailVisible = ref(false)
const currentUser = ref(null)

const handleView = (record) => {
  currentUser.value = record
  detailVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    if (isEdit.value) {
      // 编辑用户（不包含密码）
      const updateData = {
        name: formData.name,
        email: formData.email,
        phone: formData.phone,
        sex: formData.sex,
        userType: formData.userType
      }
      
      await updateUser(currentEditId.value, updateData)
      message.success('更新成功')
    } else {
      // 新增用户
      // 验证两次密码是否一致
      if (formData.password !== formData.confirmPassword) {
        message.error('两次输入的密码不一致')
        return
      }
      
      await register(formData)
      message.success('新增成功')
    }
    
    modalVisible.value = false
    fetchUserList()
  } catch (error) {
    if (error.errorFields) {
      // 表单验证错误
      return
    }
    message.error(error.message || (isEdit.value ? '更新失败' : '新增失败'))
    console.error(error)
  }
}

// 取消
const handleCancel = () => {
  modalVisible.value = false
  resetForm()
}

// 重置表单
const resetForm = () => {
  formData.username = ''
  formData.name = ''
  formData.email = ''
  formData.phone = ''
  formData.sex = undefined
  formData.userType = undefined
  formData.password = ''
  formData.confirmPassword = ''
  formRef.value?.clearValidate()
}

// 获取头像URL
const getAvatarUrl = (avatar) => {
  return avatar;
}

// 获取用户类型标签
const getUserTypeLabel = (userType) => {
  const typeMap = {
    'ADMIN': '管理员',
    'USER': '普通用户'
  }
  return typeMap[userType] || '未知'
}

// 获取状态标签
const getStatusLabel = (status) => {
  const statusMap = {
    '1': '正常',
    '0': '禁用'
  }
  return statusMap[status] || '未知'
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    '1': 'green',
    '0': 'red'
  }
  return colorMap[status] || 'default'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 初始化
onMounted(() => {
  fetchUserList()
})
</script>

<style lang="scss" scoped>
.user-management {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;
    
    .page-title {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
      color: #1a1a1a;
      display: flex;
      align-items: center;
      gap: 12px;
      
      i {
        color: #1890ff;
        font-size: 26px;
      }
    }
  }

  .box-card {
    overflow: hidden;
    
    .search-bar {
      margin-bottom: 20px;
      padding-bottom: 20px;
      border-bottom: 1px solid #f0f0f0;
      
      .search-input {
        width: 200px;
        min-width: 150px;
      }
      
      .search-select {
        width: 150px;
        min-width: 120px;
      }
    }

    .action-bar {
      margin-bottom: 20px;
    }

    :deep(.ant-table) {
      .ant-table-cell {
        padding: 12px 8px;
      }
      
      // 表格容器响应式处理
      .ant-table-container {
        overflow-x: auto;
      }
      
      // 固定列阴影优化
      .ant-table-cell-fix-right {
        background: #fff;
      }
    }
  }
}

// 响应式适配
@media (max-width: 1200px) {
  .user-management {
    .box-card {
      .search-bar {
        .search-input,
        .search-select {
          width: 180px;
          min-width: 140px;
        }
      }
    }
  }
}

@media (max-width: 992px) {
  .user-management {
    .box-card {
      .search-bar {
        .search-input,
        .search-select {
          width: 160px;
          min-width: 140px;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .user-management {
    padding: 10px;
    
    .page-header {
      .page-title {
        font-size: 20px;
        
        i {
          font-size: 22px;
        }
      }
    }
    
    .box-card {
      .search-bar {
        .search-input,
        .search-select,
        .ant-btn {
          width: 100%;
        }
      }
    }
  }
}

@media (max-width: 576px) {
  .user-management {
    padding: 8px;
    
    .box-card {
      :deep(.ant-card-body) {
        padding: 12px;
      }
      
      .search-bar {
        padding-bottom: 12px;
        margin-bottom: 12px;
      }
      
      .action-bar {
        margin-bottom: 12px;
        
        .ant-btn {
          width: 100%;
        }
      }
    }
  }
}

// 用户详情对话框样式
.user-detail-modal {
  .user-header {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 24px;
    background: #fafafa;
    border: 1px solid #e8e8e8;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .user-avatar {
      flex-shrink: 0;
      border: 3px solid #1890ff;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      background: #fff;
      color: #1890ff;
      font-size: 32px;
      font-weight: 600;
    }
    
    .user-basic-info {
      flex: 1;
      
      .user-name {
        margin: 0 0 12px 0;
        font-size: 22px;
        font-weight: 600;
        color: #262626;
      }
      
      .user-tags {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
        
        :deep(.ant-tag) {
          margin: 0;
          padding: 4px 12px;
          font-size: 13px;
          
          i {
            margin-right: 4px;
          }
        }
      }
    }
  }
  
  :deep(.ant-descriptions) {
    .ant-descriptions-item-label {
      font-weight: 600;
      color: #262626;
      background: #fafafa;
      width: 120px;
    }
    
    .ant-descriptions-item-content {
      color: #595959;
      
      .info-text {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        
        .icon {
          color: #8c8c8c;
          font-size: 14px;
        }
      }
      
      .ant-tag {
        margin: 0;
        
        i {
          margin-right: 4px;
        }
      }
    }
  }
}

// 响应式适配 - 用户详情对话框
@media (max-width: 768px) {
  .user-detail-modal {
    .user-header {
      flex-direction: column;
      text-align: center;
      padding: 16px;
      
      .user-basic-info {
        .user-name {
          font-size: 20px;
        }
        
        .user-tags {
          justify-content: center;
        }
      }
    }
    
    :deep(.ant-descriptions) {
      .ant-descriptions-item-label {
        width: 100px;
      }
    }
  }
}

// 下拉菜单样式
:deep(.ant-dropdown-menu) {
  .ant-dropdown-menu-item {
    i {
      margin-right: 8px;
      width: 14px;
      text-align: center;
    }
  }
  
  .text-danger {
    color: #ff4d4f;
    
    &:hover {
      color: #ff4d4f;
      background: #fff1f0;
    }
  }
}
</style> 