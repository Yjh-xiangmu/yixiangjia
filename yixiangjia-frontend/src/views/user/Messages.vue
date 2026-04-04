<template>
  <div class="messages-container">
    <el-row :gutter="16" style="height:calc(100vh - 120px);">
      <!-- 左侧会话列表 -->
      <el-col :span="7" style="height:100%;">
        <el-card class="session-card" body-style="padding:0;height:100%;display:flex;flex-direction:column;">
          <div style="padding:16px;border-bottom:1px solid #f1f5f9;font-weight:bold;color:#334155;">消息列表</div>
          <div style="flex:1;overflow-y:auto;">
            <div
              v-for="session in sessions"
              :key="session.contactId"
              class="session-item"
              :class="{ active: currentContactId === session.contactId }"
              @click="openChat(session)"
            >
              <el-avatar size="36" style="flex-shrink:0;">{{ session.contactName[0] }}</el-avatar>
              <div class="session-info">
                <div class="session-name">{{ session.contactName }}</div>
                <div class="session-last">
                  {{ session.lastMessage.msgType === 1 ? '[图片]' : session.lastMessage.content }}
                </div>
              </div>
              <el-badge v-if="session.unreadCount > 0" :value="session.unreadCount" class="session-badge" />
            </div>
            <el-empty v-if="sessions.length === 0" description="暂无消息" :image-size="60" style="margin-top:40px;" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧聊天区 -->
      <el-col :span="17" style="height:100%;">
        <el-card v-if="currentContactId" class="chat-card" body-style="padding:0;height:100%;display:flex;flex-direction:column;">
          <!-- 聊天头部 -->
          <div class="chat-header">
            <el-avatar size="32">{{ currentContactName[0] }}</el-avatar>
            <span style="font-weight:bold;margin-left:8px;">{{ currentContactName }}</span>
          </div>

          <!-- 消息列表 -->
          <div class="message-list" ref="messageListRef">
            <div
              v-for="msg in messages"
              :key="msg.id"
              class="message-row"
              :class="msg.senderId === currentUser.id ? 'right' : 'left'"
            >
              <el-avatar size="28" class="msg-avatar">
                {{ msg.senderId === currentUser.id ? currentUser.username[0] : currentContactName[0] }}
              </el-avatar>
              <div class="bubble" :class="msg.senderId === currentUser.id ? 'bubble-right' : 'bubble-left'">
                <el-image
                  v-if="msg.msgType === 1"
                  :src="msg.content"
                  style="max-width:180px;max-height:180px;border-radius:8px;"
                  fit="contain"
                  :preview-src-list="[msg.content]"
                />
                <span v-else>{{ msg.content }}</span>
              </div>
            </div>
          </div>

          <!-- 输入区 -->
          <div class="input-area">
            <el-upload
              :action="uploadUrl"
              :show-file-list="false"
              accept="image/*"
              :on-success="sendImage"
              :on-error="() => ElMessage.error('图片上传失败')"
              style="margin-right:8px;"
            >
              <el-button :icon="Picture" circle title="发送图片" />
            </el-upload>
            <el-input
              v-model="inputText"
              placeholder="输入消息..."
              @keyup.enter="sendText"
              style="flex:1;"
              clearable
            />
            <el-button type="primary" @click="sendText" style="margin-left:8px;">发送</el-button>
          </div>
        </el-card>
        <el-card v-else style="height:100%;display:flex;align-items:center;justify-content:center;">
          <el-empty description="选择一个会话开始聊天" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import axios from 'axios'

const route = useRoute()
const currentUser = JSON.parse(localStorage.getItem('user') || '{}')
const sessions = ref([])
const messages = ref([])
const currentContactId = ref(null)
const currentContactName = ref('')
const inputText = ref('')
const messageListRef = ref(null)
const uploadUrl = '/api/upload'

const fetchSessions = async () => {
  if (!currentUser.id) return
  const res = await axios.get(`/api/message/sessions?userId=${currentUser.id}`)
  if (res.data.code === 200) sessions.value = res.data.data
}

const openChat = async (session) => {
  currentContactId.value = session.contactId
  currentContactName.value = session.contactName
  await fetchMessages()
  session.unreadCount = 0
}

// 支持URL参数自动打开指定会话（如联系客服）
const openChatById = async (contactId, contactName) => {
  currentContactId.value = contactId
  currentContactName.value = contactName
  await fetchMessages()
}

const fetchMessages = async () => {
  if (!currentContactId.value) return
  const res = await axios.get('/api/message/history', {
    params: { userId: currentUser.id, targetId: currentContactId.value }
  })
  if (res.data.code === 200) {
    messages.value = res.data.data
    await nextTick()
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const sendText = async () => {
  const text = inputText.value.trim()
  if (!text || !currentContactId.value) return
  inputText.value = ''
  await axios.post('/api/message/send', {
    senderId: currentUser.id,
    receiverId: currentContactId.value,
    content: text,
    msgType: 0
  })
  fetchMessages()
}

const sendImage = async (response) => {
  if (response.code !== 200) return ElMessage.error('图片发送失败')
  await axios.post('/api/message/send', {
    senderId: currentUser.id,
    receiverId: currentContactId.value,
    content: response.data.url,
    msgType: 1
  })
  fetchMessages()
}

onMounted(async () => {
  await fetchSessions()
  // 若URL带 contactId 参数（如从"联系客服"跳转），自动打开对应会话
  const contactId = route.query.contactId
  const contactName = route.query.contactName || '客服'
  if (contactId) {
    await openChatById(parseInt(contactId), contactName)
  }
})
</script>

<style scoped>
.messages-container { width: 100%; height: calc(100vh - 120px); }
.session-card { height: 100%; overflow: hidden; }
.chat-card { height: 100%; overflow: hidden; }
.session-item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px; cursor: pointer; border-bottom: 1px solid #f8fafc;
  transition: background 0.2s; position: relative;
}
.session-item:hover, .session-item.active { background: #f0f9ff; }
.session-info { flex: 1; overflow: hidden; }
.session-name { font-weight: 600; font-size: 14px; color: #1e293b; }
.session-last { font-size: 12px; color: #94a3b8; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.session-badge { position: absolute; right: 12px; top: 12px; }
.chat-header {
  display: flex; align-items: center; padding: 12px 16px;
  border-bottom: 1px solid #f1f5f9; background: #fff;
}
.message-list {
  flex: 1; overflow-y: auto; padding: 16px;
  display: flex; flex-direction: column; gap: 12px;
  background: #f8fafc;
}
.message-row { display: flex; align-items: flex-end; gap: 8px; }
.message-row.right { flex-direction: row-reverse; }
.bubble {
  max-width: 60%; padding: 10px 14px;
  border-radius: 12px; font-size: 14px; line-height: 1.5;
  word-break: break-word;
}
.bubble-left { background: #fff; color: #334155; border-radius: 2px 12px 12px 12px; }
.bubble-right { background: #3b82f6; color: #fff; border-radius: 12px 2px 12px 12px; }
.input-area {
  display: flex; align-items: center; padding: 12px 16px;
  border-top: 1px solid #f1f5f9; background: #fff;
}
</style>
