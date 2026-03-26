<template>
  <div class="banner-manage">
    <a-card title="轮播图管理" :bordered="false">
      <!-- 操作栏 -->
      <div class="table-operations">
        <a-space>
          <a-button type="primary" @click="handleAdd">
            <PlusOutlined /> 新增轮播图
          </a-button>
        </a-space>
        <a-space>
          <a-input-search
            v-model:value="searchForm.title"
            placeholder="搜索标题"
            style="width: 200px"
            @search="handleSearch"
          />
          <a-select
            v-model:value="searchForm.status"
            placeholder="状态"
            style="width: 120px"
            allowClear
            @change="handleSearch"
          >
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-space>
      </div>

      <!-- 数据表格 -->
      <a-table
        :columns="columns"
        :data-source="tableData"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'image'">
            <a-image
              v-if="record.imagePath"
              :src="record.imagePath"
              :width="120"
              :height="60"
              style="object-fit: cover; border-radius: 4px;"
            />
            <span v-else class="no-image">暂无图片</span>
          </template>
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">
              {{ record.status === 1 ? '启用' : '禁用' }}
            </a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-popconfirm
                title="确定要删除这个轮播图吗？"
                @confirm="handleDelete(record)"
              >
                <a-button type="link" danger size="small">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      :confirm-loading="modalLoading"
      @ok="handleModalOk"
      @cancel="handleModalCancel"
      width="600px"
    >
      <a-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        :label-col="{ span: 5 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="标题" name="title">
          <a-input v-model:value="formData.title" placeholder="请输入轮播图标题" />
        </a-form-item>
        <a-form-item label="图片" name="imageFileId">
          <a-upload
            v-model:file-list="fileList"
            name="file"
            list-type="picture-card"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-upload-list="{ showPreviewIcon: true, showRemoveIcon: true }"
            @change="handleUploadChange"
            :before-upload="beforeUpload"
          >
            <div v-if="fileList.length < 1">
              <PlusOutlined />
              <div style="margin-top: 8px">上传图片</div>
            </div>
          </a-upload>
          <div class="upload-tip">建议尺寸：1920x500px，支持JPG、PNG格式</div>
        </a-form-item>
        <a-form-item label="跳转链接" name="linkUrl">
          <a-input v-model:value="formData.linkUrl" placeholder="请输入跳转链接（可选）" />
        </a-form-item>
        <a-form-item label="排序" name="sortOrder">
          <a-input-number v-model:value="formData.sortOrder" :min="0" :max="999" style="width: 100%" />
          <div class="form-tip">数字越小越靠前</div>
        </a-form-item>
        <a-form-item label="状态" name="status">
          <a-switch v-model:checked="formData.statusChecked" checked-children="启用" un-checked-children="禁用" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import { getBannerPage, createBanner, updateBanner, deleteBanner } from '@/api/BannerApi'
import { API_BASE_URL } from '@/config/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 上传配置
const uploadUrl = `${API_BASE_URL}/file/upload?businessType=banner&businessId=0&businessField=image`
const uploadHeaders = computed(() => ({
  'Authorization': `Bearer ${userStore.token}`
}))

// 搜索表单
const searchForm = reactive({
  title: '',
  status: undefined
})

// 表格数据
const tableData = ref([])
const loading = ref(false)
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
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '图片', key: 'image', width: 140 },
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '跳转链接', dataIndex: 'linkUrl', key: 'linkUrl', ellipsis: true },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 150, fixed: 'right' }
]

// 弹窗相关
const modalVisible = ref(false)
const modalLoading = ref(false)
const modalTitle = ref('新增轮播图')
const formRef = ref(null)
const editingId = ref(null)
const fileList = ref([])

const formData = reactive({
  title: '',
  imageFileId: null,
  linkUrl: '',
  sortOrder: 0,
  statusChecked: true
})

const formRules = {
  title: [{ required: true, message: '请输入轮播图标题', trigger: 'blur' }]
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getBannerPage({
      current: pagination.current,
      size: pagination.pageSize,
      title: searchForm.title || undefined,
      status: searchForm.status
    }, { showDefaultMsg: false })
    
    tableData.value = res?.records || []
    pagination.total = res?.total || 0
  } catch (error) {
    console.error('加载轮播图列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 表格变化
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadData()
}

// 新增
const handleAdd = () => {
  editingId.value = null
  modalTitle.value = '新增轮播图'
  resetForm()
  modalVisible.value = true
}

// 编辑
const handleEdit = (record) => {
  editingId.value = record.id
  modalTitle.value = '编辑轮播图'
  formData.title = record.title
  formData.imageFileId = record.imageFileId
  formData.linkUrl = record.linkUrl || ''
  formData.sortOrder = record.sortOrder || 0
  formData.statusChecked = record.status === 1
  
  // 设置已有图片
  if (record.imagePath) {
    fileList.value = [{
      uid: '-1',
      name: 'image.png',
      status: 'done',
      url: record.imagePath
    }]
  } else {
    fileList.value = []
  }
  
  modalVisible.value = true
}

// 删除
const handleDelete = async (record) => {
  try {
    await deleteBanner({ id: record.id }, { 
      successMsg: '删除成功',
      showDefaultMsg: false 
    })
    message.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 上传前校验
const beforeUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  if (!isImage) {
    message.error('只能上传JPG/PNG格式图片')
    return false
  }
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) {
    message.error('图片大小不能超过5MB')
    return false
  }
  return true
}

// 上传变化
const handleUploadChange = (info) => {
  if (info.file.status === 'done') {
    const response = info.file.response
    console.log('上传响应:', response)
    if (response && (response.code === "200" || response.code === 200)) {
      formData.imageFileId = response.data.id
      message.success('上传成功')
    } else {
      message.error('上传失败: ' + (response?.msg || '未知错误'))
    }
  } else if (info.file.status === 'error') {
    message.error('上传失败')
  }
}

// 弹窗确认
const handleModalOk = async () => {
  try {
    await formRef.value.validate()
    modalLoading.value = true
    
    const params = {
      title: formData.title,
      imageFileId: formData.imageFileId,
      linkUrl: formData.linkUrl,
      sortOrder: formData.sortOrder,
      status: formData.statusChecked ? 1 : 0
    }
    
    if (editingId.value) {
      await updateBanner({ id: editingId.value, ...params }, { showDefaultMsg: false })
      message.success('更新成功')
    } else {
      await createBanner(params, { showDefaultMsg: false })
      message.success('创建成功')
    }
    
    modalVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    modalLoading.value = false
  }
}

// 弹窗取消
const handleModalCancel = () => {
  modalVisible.value = false
  resetForm()
}

// 重置表单
const resetForm = () => {
  formData.title = ''
  formData.imageFileId = null
  formData.linkUrl = ''
  formData.sortOrder = 0
  formData.statusChecked = true
  fileList.value = []
  formRef.value?.resetFields()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.banner-manage {
  padding: 0;
}

.table-operations {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.no-image {
  color: #999;
  font-size: 12px;
}

.upload-tip,
.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
