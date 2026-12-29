# MCP server container deployment

## Build

```bash
docker build -t smart-society-mcp-server:local .
```

## Run

```bash
docker run -d --name smart-society-mcp-server \
  -p 8081:8081 \
  -e MCP_SERVER_PORT=8081 \
  -e JWT_SECRET="$JWT_SECRET" \
  -e SMART_SOCIETY_BACKEND_URL="http://<backend-service-host>:8080" \
  smart-society-mcp-server:local
```

Use the same Base64-encoded JWT secret as the backend. Keep the MCP service reachable only from the backend/private network unless a separately secured public endpoint is explicitly required.

The image runs as an unprivileged user and listens on port 8081. Spring Boot Actuator health is exposed at `/actuator/health`.
