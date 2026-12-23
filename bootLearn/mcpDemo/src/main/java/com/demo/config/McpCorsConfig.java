package com.demo.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * MCP 端点的 CORS 配置
 *
 * <p>开启后浏览器（如 llama.cpp Web UI）可以直连 {@code http://localhost:23048/mcp}，
 * 无需再经过 llama-server 代理，也就不必放开其 SSRF 防护（--ui-mcp-proxy-allow-private-urls）。
 */
@Configuration
public class McpCorsConfig {

    @Bean
    public FilterRegistrationBean<CorsFilter> mcpCorsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许任意来源（allowedOriginPatterns + allowCredentials 会回显具体 Origin，兼容带凭据的请求）
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowCredentials(true);
        // Streamable HTTP 用到的方法：POST 调用、GET 建立 SSE 流、DELETE 结束会话，OPTIONS 为预检
        config.setAllowedMethods(List.of("GET", "POST", "DELETE", "OPTIONS"));
        // 预检放行的请求头：MCP 客户端会带 Mcp-Session-Id / Mcp-Protocol-Version 等自定义头
        config.setAllowedHeaders(List.of(
                "Content-Type",
                "Accept",
                "Authorization",
                "Mcp-Session-Id",
                "Mcp-Protocol-Version",
                "Last-Event-ID",
                "Cache-Control",
                "X-Requested-With"
        ));
        // 浏览器 JS 需要读取的响应头（会话 ID、协议版本协商）
        config.setExposedHeaders(List.of("Mcp-Session-Id", "Mcp-Protocol-Version"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        bean.addUrlPatterns("/*");
        // 必须最高优先级：预检请求要在进入 MCP Servlet 之前就被拦截并直接返回
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return bean;
    }
}
