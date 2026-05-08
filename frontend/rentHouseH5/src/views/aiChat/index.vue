<template>
  <div class="ai-chat-container flex flex-col h-screen">
    <van-nav-bar
      title="智能客服"
      left-arrow
      @click-left="router.back()"
      class="sticky top-0 z-50"
    />

    <van-tabs
      v-model:active="activeTab"
      shrink
      class="flex-shrink-0"
      @change="onTabChange"
    >
      <van-tab title="知识库问答" name="rag"></van-tab>
      <van-tab title="智能问答" name="tool"></van-tab>
    </van-tabs>

    <div class="message-list flex-1 overflow-y-auto p-4" ref="messageListRef">
      <div v-if="messages.length === 0" class="flex flex-col items-center justify-center h-full text-gray-400">
        <van-icon name="chat-o" size="60" />
        <p class="mt-2">暂无消息，开始聊天吧~</p>
      </div>

      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message-item', msg.type === 'user' ? 'user' : 'ai']"
      >
        <div class="avatar">
          <van-image
            round
            width="40px"
            height="40px"
            :src="msg.type === 'user' ? userAvatar : aiAvatar"
          >
            <template v-slot:error>🤖</template>
          </van-image>
        </div>
        <div class="message-content">
          <div :class="['bubble', msg.type === 'user' ? 'user-bubble' : 'ai-bubble']">
            <div v-if="msg.isStreaming" class="typing-indicator">
              <span></span><span></span><span></span>
            </div>
            <div v-else v-html="formatContent(msg.content)"></div>
          </div>
        </div>
      </div>
    </div>

    <div class="input-area flex-shrink-0">
      <van-field
        v-model="inputText"
        placeholder="请输入您的问题..."
        @keyup.enter="sendMessage"
        :disabled="isLoading"
      >
        <template #button>
          <van-button
            size="small"
            type="primary"
            :loading="isLoading"
            @click="sendMessage"
            :disabled="!inputText.trim()"
          >
            发送
          </van-button>
        </template>
      </van-field>
    </div>
  </div>
</template>

<script setup lang="ts" name="AiChat">
import { ref, nextTick, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { showToast } from "vant";
import { aiApi, type AiMessage } from "@/api/ai";

const router = useRouter();

const activeTab = ref<"rag" | "tool">("rag");
const inputText = ref("");
const isLoading = ref(false);
const messages = ref<AiMessage[]>([]);
const messageListRef = ref<HTMLElement | null>(null);
const chatId = ref(generateChatId());
const isInitialized = ref(false);

const userAvatar = "/favicon.ico";
const aiAvatar = "https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg";

function getStorageKey(tab: "rag" | "tool"): string {
  return `ai_chat_messages_${tab}`;
}

function getChatIdKey(tab: "rag" | "tool"): string {
  return `ai_chat_id_${tab}`;
}

function generateChatId(): string {
  return "chat_" + Date.now() + "_" + Math.random().toString(36).substr(2, 9);
}

function formatContent(content: string): string {
  if (!content) return "";
  return content
    .replace(/\n/g, "<br>")
    .replace(/\*\*(.*?)\*\*/g, "<strong>$1</strong>")
    .replace(/`(.*?)`/g, "<code>$1</code>");
}

function scrollToBottom() {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight;
    }
  });
}

function saveMessages() {
  try {
    const data = {
      chatId: chatId.value,
      messages: messages.value,
      activeTab: activeTab.value
    };
    localStorage.setItem(getStorageKey(activeTab.value), JSON.stringify(data));
    localStorage.setItem(getChatIdKey(activeTab.value), chatId.value);
    console.log("聊天记录已保存:", data);
  } catch (e) {
    console.warn("保存聊天记录失败:", e);
  }
}

function loadMessages(tab: "rag" | "tool") {
  try {
    const stored = localStorage.getItem(getStorageKey(tab));
    if (stored) {
      const data = JSON.parse(stored);
      chatId.value = data.chatId || generateChatId();
      messages.value = data.messages || [];
      console.log(`已加载${tab === 'rag' ? '知识库' : '智能'}问答聊天记录:`);
    } else {
      chatId.value = generateChatId();
      messages.value = [];
      console.log(`${tab === 'rag' ? '知识库' : '智能'}问答本地没有聊天记录`);
    }
  } catch (e) {
    console.warn("加载聊天记录失败:", e);
    chatId.value = generateChatId();
    messages.value = [];
  }
}

function onTabChange() {
  console.log(`切换到${activeTab.value === 'rag' ? '知识库' : '智能'}问答模式`);
  loadMessages(activeTab.value);
  scrollToBottom();
}

async function sendMessage() {
  const text = inputText.value.trim();
  if (!text || isLoading.value) return;

  messages.value.push({
    id: generateChatId(),
    type: "user",
    content: text,
    timestamp: Date.now(),
    isStreaming: false
  });

  inputText.value = "";
  saveMessages();
  scrollToBottom();

  const userMessage = text;
  isLoading.value = true;

  messages.value.push({
    id: generateChatId(),
    type: "ai",
    content: "",
    timestamp: Date.now(),
    isStreaming: true
  });

  try {
    const api = activeTab.value === "rag" ? aiApi.ragChat : aiApi.toolChat;
    const response = await api(userMessage, chatId.value);

    const aiIndex = messages.value.length - 1;
    messages.value[aiIndex].content = response || "抱歉，暂时无法回答您的问题。";
    messages.value[aiIndex].isStreaming = false;
  } catch (error: any) {
    const aiIndex = messages.value.length - 1;
    messages.value[aiIndex].content = error.message || "抱歉，服务出现问题，请稍后再试。";
    messages.value[aiIndex].isStreaming = false;
  } finally {
    isLoading.value = false;
    saveMessages();
    scrollToBottom();
  }
}

watch(messages, () => {
  if (isInitialized.value) {
    saveMessages();
  }
}, { deep: true });

onMounted(() => {
  loadMessages(activeTab.value);
  isInitialized.value = true;
  scrollToBottom();
});
</script>

<style scoped lang="less">
.ai-chat-container {
  background-color: var(--van-gray-1);
}

.message-list {
  background-color: var(--van-gray-1);
  padding-bottom: 70px;
}

.message-item {
  display: flex;
  margin-bottom: 16px;

  &.user {
    flex-direction: row-reverse;

    .bubble {
      background-color: var(--van-primary-color);
      color: white;
      border-radius: 16px 16px 4px 16px;
    }
  }

  &.ai {
    .bubble {
      background-color: white;
      border-radius: 16px 16px 16px 4px;
    }
  }
}

.avatar {
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
  margin: 0 10px;
}

.bubble {
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 4px 0;

  span {
    width: 8px;
    height: 8px;
    background-color: var(--van-gray-5);
    border-radius: 50%;
    animation: typing 1.4s infinite;

    &:nth-child(2) {
      animation-delay: 0.2s;
    }

    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-8px);
    opacity: 1;
  }
}

.input-area {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: white;
  padding: 8px 16px;
  padding-bottom: calc(8px + constant(safe-area-inset-bottom));
  padding-bottom: calc(8px + env(safe-area-inset-bottom));
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}
</style>
