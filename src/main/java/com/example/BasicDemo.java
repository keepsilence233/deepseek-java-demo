package com.example;

// 改动 2：全部换成 openai-java 的包
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

public class BasicDemo {

    public static void run() {
        // 改动 3：baseUrl 指向 DeepSeek，apiKey 读 DEEPSEEK_API_KEY
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(System.getenv("DEEPSEEK_API_KEY"))
                .build();

        // 改动 4：MessageCreateParams → ChatCompletionCreateParams
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model("deepseek-chat")          // 改动 5：模型名换成 deepseek-chat
                .maxTokens(512L)
                .addUserMessage("用一句话介绍你自己，用中文回答。")
                .build();

        // 改动 6：client.messages().create() → client.chat().completions().create()
        ChatCompletion completion = client.chat().completions().create(params);

        // 改动 7：响应结构 choices[0].message().content() 替代 content blocks
        completion.choices().get(0).message().content()
                .ifPresent(System.out::println);

        // 改动 8：usage 字段名 inputTokens/outputTokens → promptTokens/completionTokens
        completion.usage().ifPresent(u ->
                System.out.printf("[使用 tokens: 输入=%d, 输出=%d]%n",
                        u.promptTokens(), u.completionTokens()));
    }
}
