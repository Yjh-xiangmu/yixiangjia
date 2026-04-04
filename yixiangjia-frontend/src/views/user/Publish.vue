<template>
  <div class="publish-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>发布闲置或公益捐赠</span>
        </div>
      </template>

      <el-form :model="form" label-width="100px" style="max-width: 600px">
        <el-form-item label="发布类型">
          <el-radio-group v-model="form.publishType">
            <el-radio :label="0">二手售卖</el-radio>
            <el-radio :label="1">公益捐赠</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="物品图片">
          <el-upload
              class="upload-demo"
              action="/api/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="uploaded-img" />
            <el-icon v-else class="uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="物品品类">
          <el-select v-model="form.category" placeholder="请选择品类">
            <el-option label="上衣" value="上衣" />
            <el-option label="裤装" value="裤装" />
            <el-option label="鞋靴" value="鞋靴" />
            <el-option label="配饰" value="配饰" />
          </el-select>
        </el-form-item>

        <el-form-item label="品牌名称">
          <el-input v-model="form.brand" placeholder="选填，如无品牌可填'无'" />
        </el-form-item>

        <el-form-item label="新旧程度">
          <el-select v-model="form.conditionLevel" placeholder="请选择新旧程度">
            <el-option label="全新带吊牌" value="全新带吊牌" />
            <el-option label="99新" value="99新" />
            <el-option label="9成新" value="9成新" />
            <el-option label="有轻微使用痕迹" value="有轻微使用痕迹" />
          </el-select>
        </el-form-item>

        <el-form-item v-if="form.publishType === 0" label="预期价格">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" />
        </el-form-item>

        <el-form-item v-if="form.publishType === 1" label="期望去向">
          <el-input v-model="form.destination" placeholder="选填，如：贫困山区儿童、流浪动物救助站等" />
        </el-form-item>

        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请描述物品的具体情况、尺码等信息" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="onSubmit" :loading="loading">确认发布</el-button>
          <el-button @click="resetForm">清空内容</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue' // 加上 onMounted
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const loading = ref(false)

// 动态获取当前登录用户的信息
const getUserInfo = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    return JSON.parse(userStr)
  }
  return { id: '' } // 防止报错
}

const currentUser = getUserInfo()

const form = reactive({
  publishType: 0,
  imageUrl: '',
  category: '',
  brand: '',
  conditionLevel: '',
  price: 0,
  destination: '',
  description: '',
  userId: currentUser.id // 这里换成真实的当前登录用户ID
})

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.imageUrl = res.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

const onSubmit = async () => {
  if (!form.imageUrl || !form.category || !form.conditionLevel) {
    ElMessage.warning('请将图片、品类和新旧程度填写完整')
    return
  }

  if (form.publishType === 1) {
    form.price = 0 // 若为捐赠，将价格重置为0
  }

  loading.value = true
  try {
    const res = await axios.post('/api/product/publish', form)
    if (res.data.code === 200) {
      ElMessage.success('发布成功')
      resetForm()
    } else {
      ElMessage.error(res.data.msg || '发布失败')
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.publishType = 0
  form.imageUrl = ''
  form.category = ''
  form.brand = ''
  form.conditionLevel = ''
  form.price = 0
  form.destination = ''
  form.description = ''
}
</script>

<style scoped>
.publish-container {
  padding: 20px;
}
.card-header {
  font-weight: bold;
  font-size: 16px;
}
.upload-demo :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}
.upload-demo :deep(.el-upload:hover) {
  border-color: #409EFF;
}
.uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.uploaded-img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  display: block;
}
</style>