import { getToken } from "@/utils/token";
import { showFailToast } from "vant";

export interface AiMessage {
  id: string;
  type: "user" | "ai";
  content: string;
  timestamp: number;
  isStreaming?: boolean;
}

export interface AiChatParams {
  prompt: string;
  chatId: string;
}

export const aiApi = {
  ragChat: (prompt: string, chatId: string) => {
    return fetchStream("/ai/ragChat", { prompt, chatId });
  },

  toolChat: (prompt: string, chatId: string) => {
    return fetchStream("/ai/toolChat", { prompt, chatId });
  }
};

async function fetchStream(
  url: string,
  params: { prompt: string; chatId: string }
): Promise<string> {
  const token = getToken();
  const queryParams = new URLSearchParams({
    prompt: params.prompt,
    chatId: params.chatId
  });

  const fullUrl = `${import.meta.env.VITE_APP_BASE_URL}${url}?${queryParams}`;

  try {
    const response = await fetch(fullUrl, {
      method: "GET",
      headers: {
        "access-token": token || "",
        Accept: "text/plain;charset=utf-8"
      }
    });

    if (!response.ok) {
      throw new Error(`请求失败: ${response.status}`);
    }

    const reader = response.body?.getReader();
    if (!reader) {
      throw new Error("无法读取响应流");
    }

    const decoder = new TextDecoder();
    let result = "";

    while (true) {
      const { done, value } = await reader.read();
      if (done) break;

      const chunk = decoder.decode(value, { stream: true });
      result += chunk;
    }

    return result;
  } catch (error: any) {
    showFailToast(error.message || "请求失败");
    throw error;
  }
}
