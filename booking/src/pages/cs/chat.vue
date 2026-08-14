<template>
  <!-- 客服聊天：HTTP 轮询拉消息 -->
  <view class="bk-page chat">
    <bk-navbar title="在线客服" />

    <view v-if="initError" class="chat__empty">
      <bk-empty :text="initError" />
    </view>

    <view v-else class="chat__body">
      <scroll-view
        class="chat__scroll"
        scroll-y
        :scroll-into-view="scrollInto"
        :style="{ height: scrollHeight }"
      >
        <view v-if="!messages.length && !loading" class="chat__hint">
          <text>有问题尽管问，客服会尽快回复</text>
        </view>
        <view
          v-for="msg in messages"
          :id="`m-${msg.id}`"
          :key="msg.id"
          class="chat__row"
          :class="isMine(msg) ? 'chat__row--mine' : 'chat__row--other'"
        >
          <view class="chat__bubble">
            <text class="chat__content">{{ msg.content }}</text>
            <text class="chat__time">{{ formatDateTime(msg.createTime) }}</text>
          </view>
        </view>
      </scroll-view>

      <view class="chat__composer">
        <input
          class="chat__input"
          :value="draft"
          placeholder="输入消息"
          confirm-type="send"
          @input="onDraft"
          @confirm="onSend"
        />
        <bk-button
          class="chat__send"
          text="发送"
          size="small"
          :loading="sending"
          :disabled="sending || !draft.trim()"
          @click="onSend"
        />
      </view>
    </view>

    <bk-loading v-if="loading && !sessionId" text="连接中" />
  </view>
</template>

<script>
/**
 * 客服会话：创建会话后 HTTP 轮询拉消息，可发文本
 */
import { createCsMessage, createCsSession, getCsMessagePage } from '@/api/cs'
import { useTenantStore } from '@/store/tenant'
import { ensureLogin } from '@/utils/auth'
import { errorMessage, formatDateTime } from '@/utils/format'

const POLL_MS = 3000
const PAGE_SIZE = 50

export default {
  data() {
    return {
      loading: false,
      sending: false,
      sessionId: null,
      messages: [],
      draft: '',
      initError: '',
      scrollHeight: '70vh',
      scrollInto: '',
      pollTimer: null,
    }
  },
  async onLoad() {
    try {
      const info = uni.getSystemInfoSync()
      const h = (info.windowHeight || 600) - 120
      this.scrollHeight = `${h}px`
    } catch (e) {
      // keep default
    }
    const ok = await ensureLogin()
    if (!ok) return
    if (!useTenantStore().tenantCode) {
      this.initError = '请先进入企业主页'
      return
    }
    await this.initSession()
  },
  onShow() {
    if (this.sessionId) this.startPoll()
  },
  onHide() {
    this.stopPoll()
  },
  onUnload() {
    this.stopPoll()
  },
  methods: {
    formatDateTime,
    isMine(msg) {
      return msg?.senderType === 'USER'
    },
    onDraft(e) {
      this.draft = e.detail?.value || ''
    },
    /**
     * 创建或复用进行中会话，并拉首屏消息
     */
    async initSession() {
      this.loading = true
      this.initError = ''
      try {
        // 1. 创建/获取会话
        const session = await createCsSession({
          tenantCode: useTenantStore().tenantCode,
        })
        this.sessionId = session?.id
        if (!this.sessionId) {
          this.initError = '无法创建客服会话'
          return
        }
        // 2. 拉消息并开始轮询
        await this.pullMessages()
        this.startPoll()
      } catch (err) {
        this.initError = errorMessage(err, '连接客服失败')
      } finally {
        this.loading = false
      }
    },
    /**
     * 拉取消息（按 id 升序展示）
     */
    async pullMessages() {
      if (!this.sessionId) return
      const data = await getCsMessagePage({
        sessionId: this.sessionId,
        tenantCode: useTenantStore().tenantCode,
        pageNo: 1,
        pageSize: PAGE_SIZE,
      })
      // 后端按 id 倒序，聊天区改为时间正序
      const list = (data?.list || []).slice().reverse()
      const prevLen = this.messages.length
      this.messages = list
      if (list.length && list.length !== prevLen) {
        this.$nextTick(() => {
          const last = list[list.length - 1]
          if (last?.id != null) this.scrollInto = `m-${last.id}`
        })
      }
    },
    startPoll() {
      this.stopPoll()
      this.pollTimer = setInterval(() => {
        this.pullMessages().catch(() => {
          // 轮询失败静默
        })
      }, POLL_MS)
    },
    stopPoll() {
      if (this.pollTimer) {
        clearInterval(this.pollTimer)
        this.pollTimer = null
      }
    },
    /**
     * 发送文本消息
     */
    async onSend() {
      const content = (this.draft || '').trim()
      if (!content || this.sending || !this.sessionId) return
      // 1. 发消息
      this.sending = true
      try {
        await createCsMessage({
          sessionId: this.sessionId,
          content,
          msgType: 'TEXT',
          tenantCode: useTenantStore().tenantCode,
        })
        this.draft = ''
        // 2. 立刻拉一轮
        await this.pullMessages()
      } catch (err) {
        uni.showToast({ title: errorMessage(err, '发送失败'), icon: 'none' })
      } finally {
        this.sending = false
      }
    },
  },
}
</script>

<style lang="scss" scoped>
.chat {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f5f5;

  &__body {
    display: flex;
    flex: 1;
    flex-direction: column;
    min-height: 0;
  }

  &__scroll {
    flex: 1;
    box-sizing: border-box;
    padding: 24rpx 24rpx 12rpx;
  }

  &__hint {
    padding: 48rpx 24rpx;
    text-align: center;
    font-size: 26rpx;
    color: #999;
  }

  &__row {
    display: flex;
    margin-bottom: 20rpx;

    &--mine {
      justify-content: flex-end;

      .chat__bubble {
        background: $uni-color-primary;
        color: #fff;
      }

      .chat__time {
        color: rgba(255, 255, 255, 0.75);
      }
    }

    &--other {
      justify-content: flex-start;

      .chat__bubble {
        background: #fff;
        color: #333;
      }
    }
  }

  &__bubble {
    max-width: 75%;
    padding: 18rpx 22rpx;
    border-radius: 16rpx;
  }

  &__content {
    display: block;
    font-size: 28rpx;
    line-height: 1.5;
    word-break: break-word;
  }

  &__time {
    display: block;
    margin-top: 8rpx;
    font-size: 20rpx;
    color: #999;
  }

  &__composer {
    display: flex;
    align-items: center;
    gap: 16rpx;
    padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
    background: #fff;
    border-top: 1px solid #eee;
  }

  &__input {
    flex: 1;
    height: 72rpx;
    padding: 0 20rpx;
    background: #f5f5f5;
    border-radius: 12rpx;
    font-size: 28rpx;
  }

  &__send {
    flex-shrink: 0;
  }

  &__empty {
    padding-top: 160rpx;
  }
}
</style>
