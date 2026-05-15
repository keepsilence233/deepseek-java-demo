package com.example;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.chat.completions.ChatCompletionMessage;       // 改动 12：MessageParam → ChatCompletionMessage
import com.openai.models.chat.completions.ChatCompletionMessageParam;
import java.util.ArrayList;
import java.util.List;

public class ConversationDemo {

    public static void run() {
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(System.getenv("DEEPSEEK_API_KEY"))
                .build();

        // 改动 13：历史记录类型从 MessageParam 换成 ChatCompletionMessageParam
        List<ChatCompletionMessageParam> history = new ArrayList<>();

        String q1 = "Java 和 Go 哪个更适合写微服务？请给出简短理由。";
        System.out.println("用户: " + q1);
        String a1 = chat(client, history, q1);
        System.out.println("DeepSeek: " + a1);

        String q2 = "好，那如果团队主要是 Java 背景，你有什么建议？";
        System.out.println("\n用户: " + q2);
        String a2 = chat(client, history, q2);
        System.out.println("DeepSeek: " + a2);
    }

    private static String chat(OpenAIClient client,
                                List<ChatCompletionMessageParam> history,
                                String userText) {
        // 改动 14：addUserMessage(String) 直接构造，不再手动构建 MessageParam
        ChatCompletionCreateParams.Builder builder = ChatCompletionCreateParams.builder()
                .model("deepseek-chat")
                .maxTokens(512L)
                .messages(history)
                .addUserMessage(userText);

        ChatCompletion completion = client.chat().completions().create(builder.build());
        ChatCompletionMessage assistantMsg = completion.choices().get(0).message();

        String reply = assistantMsg.content().orElse("");

        // 改动 15：把 user/assistant 消息追加到历史，用 ofUser/ofAssistant 包装
        history.add(ChatCompletionMessageParam.ofUser(
                com.openai.models.chat.completions.ChatCompletionUserMessageParam.builder()
                        .content(userText)
                        .build()));
        // addMessage(ChatCompletionMessage) 会自动转换为 assistant 类型
        history.add(ChatCompletionMessageParam.ofAssistant(assistantMsg.toParam()));

        return reply;
    }
}
