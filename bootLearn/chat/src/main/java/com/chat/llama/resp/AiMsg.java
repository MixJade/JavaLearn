package com.chat.llama.resp;

public record AiMsg(String role, String content, String reasoning_content) {
    public static AiMsg sysMsg(String content) {
        return new AiMsg("system", content, null);
    }
}