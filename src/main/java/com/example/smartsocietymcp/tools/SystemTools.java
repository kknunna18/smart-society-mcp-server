package com.example.smartsocietymcp.tools;

import com.example.smartsocietymcp.security.McpAuthentication;
import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SystemTools {

    @McpTool(
            name = "get_server_status",
            description = "Returns the health status of Smart Society MCP Server to an authenticated caller."
    )
    public String getServerStatus() {
        // The MCP HTTP filter requires a valid user JWT for tools/call requests.
        McpAuthentication.requireBearerToken();
        log.info("Authenticated MCP server-status tool invoked");
        return "Smart Society MCP Server is running successfully.";
    }
}
