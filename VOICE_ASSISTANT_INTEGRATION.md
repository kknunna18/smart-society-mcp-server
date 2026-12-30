# Smart Society AI — Realtime voice bridge

The browser uses WebRTC for full-duplex speech-to-speech. It requests a short-lived client secret from the authenticated Spring Boot API; the permanent OpenAI API key remains server-side.

## Endpoints

- `POST /api/ai/voice/session` — authenticated; body: `{"societyId": 1}`. The backend checks access to the selected society and creates a 10-minute Realtime client secret.
- `POST /api/ai/voice/tool` — authenticated; body contains `societyId`, `conversationId`, and the spoken `question`. The backend validates society access and routes the request through the existing Spring AI assistant, which in turn uses the configured MCP tools.

## Security and behavior

- Never expose `OPENAI_API_KEY` to Angular.
- The client secret is short-lived and must not be logged or persisted.
- The browser must attach its existing JWT to both backend endpoints.
- The society ID comes from the authenticated UI selection and is revalidated by the backend; model-generated society scope is never trusted.
- Write operations continue through existing assistant tools and confirmation workflows. The Realtime function call itself is only a delegation bridge; it is not a direct database write.
- The Realtime instructions ask the model to detect and respond in the administrator's language. Do not hard-code a single transcription language.

## Browser protocol

Use an `RTCPeerConnection`, add the microphone audio track, create an `oai-events` data channel, exchange SDP with the Realtime endpoint using the ephemeral secret, play the remote audio track, and delegate `response.function_call_arguments.done` events to `/api/ai/voice/tool`. Return the backend result as a `function_call_output` conversation item and request the next response.
