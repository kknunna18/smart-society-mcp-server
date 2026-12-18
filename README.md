# Smart Society MCP Server

Initial MCP server skeleton for the Smart Society AI Assistant.

## Stack
- Java 21
- Spring Boot 3.5.16
- Spring AI 1.1.8
- Gradle
- Spring AI MCP Server WebMVC starter
- Streamable HTTP transport
- Port 8081

## Import into IntelliJ IDEA
1. Extract this ZIP.
2. In IntelliJ IDEA, select **File -> Open**.
3. Select the extracted `smart-society-mcp-server` folder containing `settings.gradle`.
4. Import/sync it as a Gradle project.
5. Set the Project SDK to Java 21.

## Build and run
Run from the project directory:

```bash
gradle clean build
gradle bootRun
```

## Verify
Open `http://localhost:8081/actuator/health`.
Expected response: `{"status":"UP"}`.

The sample MCP tool is `get_server_status`, registered using Spring AI's `@McpTool`.

## Scope and security
This is only the initial server skeleton. It does not yet connect to the Smart Society database or expose resident/payment operations. Those will be added next.

Keep the server local during initial development. Before exposing it to a network or connecting real society data, implement MCP authentication, authorization, and trusted user/society identity propagation.
