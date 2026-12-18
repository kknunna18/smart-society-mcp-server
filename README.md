# Smart Society MCP Server

MCP adapter for the Smart Society application backend.

## Stack
- Java 21
- Spring Boot 3.5.16
- Spring AI 1.1.8
- Gradle
- Spring AI MCP Server WebMVC starter
- Streamable HTTP transport
- Port 8081

## Run locally

Configure the required environment variables:

- `MCP_SERVER_PORT`
- `JWT_SECRET` — same Base64-encoded signing secret as the Smart Society backend
- `SMART_SOCIETY_BACKEND_URL` — base URL of the Smart Society backend

Then run:

```bash
./gradlew clean test
./gradlew bootRun
```

Health check: `GET http://localhost:8081/actuator/health`.

## Available tools

| Tool | Purpose |
|---|---|
| `get_server_status` | Verify the authenticated MCP server is available |
| `get_my_societies` | List societies accessible to the authenticated user |
| `get_society_details` | Retrieve society details |
| `get_resident_count` | Count active residents in a society |
| `get_apartments` | List apartments in a society |
| `get_residents_by_apartment` | List residents registered in an apartment |
| `get_resident_details` | Retrieve a resident record |
| `get_payment_history` | Search society payment history with optional filters and pagination |
| `get_payment_collection_report` | Retrieve collection totals and date-range report |

Payment history accepts optional status, apartment ID, date range, search text, page and page size. Page size is capped at 100 by the MCP adapter.

## Authentication and authorization

Tool calls require a valid Smart Society user JWT. The MCP server validates the token and forwards the original Bearer token to the backend API. The backend remains the source of truth for user, society and role authorization; the MCP server does not access the database directly.

MCP initialization and tool discovery POST methods are allowed without a user token so the client can establish the Streamable HTTP session. The Streamable HTTP GET/SSE channel and all tool execution require authentication. Unsupported HTTP methods and nested MCP paths are rejected. Requests are size-limited. Keep the MCP endpoint on a trusted network and use HTTPS when deployed outside local development.

## Payment writes

This MCP server intentionally exposes read/query tools only. Do not create or mark payments paid directly through an LLM tool. Use the AI backend's pending-payment confirmation workflow and require the user to confirm the displayed details in the application.
