package com.example;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.http.StreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;   // 改动 9：RawMessageStreamEvent → ChatCompletionChunk
import com.openai.models.chat.completions.ChatCompletionCreateParams;

public class StreamingDemo {

    public static void run() {
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(System.getenv("DEEPSEEK_API_KEY"))
                .build();

        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model("deepseek-chat")
                .maxTokens(1024L)
                .addUserMessage("请写一首关于 Java 编程的俳句（三行，中文）。")
                .build();

        // 改动 10：createStreaming 返回类型从 RawMessageStreamEvent 换成 ChatCompletionChunk
        try (StreamResponse<ChatCompletionChunk> stream =
                client.chat().completions().createStreaming(params)) {
            stream.stream()
                    // 改动 11：delta 路径 choices[0].delta().content() 替代 contentBlockDelta...text...text
                    .forEach(chunk -> chunk.choices().stream()
                            .flatMap(c -> c.delta().content().stream())
                            .forEach(System.out::print));
        }
        System.out.println();
    }
}
