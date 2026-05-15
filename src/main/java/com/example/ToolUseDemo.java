package com.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;           // 改动 16：Tool.InputSchema → FunctionParameters
import com.openai.models.chat.completions.*;

public class ToolUseDemo {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void run() throws Exception {
        OpenAIClient client = OpenAIOkHttpClient.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(System.getenv("DEEPSEEK_API_KEY"))
                .build();

        // 改动 17：工具定义用 FunctionDefinition + FunctionParameters（OpenAI 标准格式）
        ObjectNode expressionProp = MAPPER.createObjectNode();
        expressionProp.put("type", "string");
        expressionProp.put("description", "要计算的数学表达式，例如 '3 * (4 + 5)'");

        ObjectNode schemaProps = MAPPER.createObjectNode();
        schemaProps.set("expression", expressionProp);

        FunctionParameters parameters = FunctionParameters.builder()
                .putAdditionalProperty("type", JsonValue.from("object"))
                .putAdditionalProperty("properties", JsonValue.fromJsonNode(schemaProps))
                .putAdditionalProperty("required", JsonValue.from(java.util.List.of("expression")))
                .build();

        FunctionDefinition functionDef = FunctionDefinition.builder()
                .name("calculator")
                .description("计算一个数学表达式，支持 + - * / () ** (幂运算)")
                .parameters(parameters)
                .build();

        String userQuestion = "帮我算一下 (12 + 8) * 3 - 5 ** 2 等于多少？";
        System.out.println("用户: " + userQuestion);

        ChatCompletionCreateParams firstParams = ChatCompletionCreateParams.builder()
                .model("deepseek-chat")
                .maxTokens(512L)
                .addFunctionTool(functionDef)       // 改动 18：addTool(Tool) → addFunctionTool(FunctionDefinition)
                .addUserMessage(userQuestion)
                .build();

        ChatCompletion firstResponse = client.chat().completions().create(firstParams);

        // 改动 19：从 choices[0].message().toolCalls() 取工具调用，替代 content blocks 中的 ToolUseBlock
        ChatCompletionMessage assistantMsg = firstResponse.choices().get(0).message();
        ChatCompletionMessageToolCall toolCall = assistantMsg.toolCalls()
                .orElseThrow(() -> new RuntimeException("DeepSeek 没有调用工具"))
                .get(0);

        // 改动 20：工具参数是 JSON 字符串 function().arguments()，替代 JsonValue._input()
        ChatCompletionMessageFunctionToolCall funcCall = toolCall.asFunction();
        System.out.printf("DeepSeek 调用工具: %s，参数: %s%n",
                funcCall.function().name(), funcCall.function().arguments());

        JsonNode inputNode = MAPPER.readTree(funcCall.function().arguments());
        String expression = inputNode.get("expression").asText();
        double result = evalExpression(expression);
        System.out.printf("本地计算结果: %s = %.2f%n", expression, result);

        // 改动 21：第二次请求追加 assistant 消息（含 toolCalls）+ tool_result 消息
        ChatCompletionCreateParams secondParams = ChatCompletionCreateParams.builder()
                .model("deepseek-chat")
                .maxTokens(512L)
                .addFunctionTool(functionDef)
                .addUserMessage(userQuestion)
                .addMessage(assistantMsg)   // assistant 消息（含 tool_calls 字段）
                // 改动 22：ToolResultBlockParam → ChatCompletionToolMessageParam
                .addMessage(ChatCompletionToolMessageParam.builder()
                        .toolCallId(funcCall.id())
                        .content(String.valueOf(result))
                        .build())
                .build();

        ChatCompletion finalResponse = client.chat().completions().create(secondParams);
        finalResponse.choices().get(0).message().content()
                .ifPresent(c -> System.out.println("DeepSeek: " + c));
    }

    private static double evalExpression(String expr) {
        try {
            javax.script.ScriptEngine engine =
                    new javax.script.ScriptEngineManager().getEngineByName("JavaScript");
            Object res = engine.eval(expr);
            return Double.parseDouble(res.toString());
        } catch (Exception e) {
            return Double.NaN;
        }
    }
}
