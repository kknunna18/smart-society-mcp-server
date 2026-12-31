# Voice tool contracts

The MCP server remains a business-capability adapter. It does not accept browser audio and must not hold the OpenAI API key.

## Input validation

Resident-registration preparation validates positive society identifiers, required names and apartment identifiers, bounded input lengths, email shape and optional phone length before forwarding the request to Spring Boot. Spring Boot remains authoritative for JWT authentication, society membership, duplicate detection, apartment lookup and business rules.

## Confirmation boundary

The MCP confirmation tool forwards only the persisted registration identifier. It does not accept a model-supplied society identifier or resident payload during confirmation. The backend must verify the authenticated user, society scope, draft status and expiry before creating the resident.

## Error handling

Validation failures should be surfaced as actionable tool errors. Do not silently replace missing or invalid user input with guessed values. Do not claim that a write completed until the backend confirmation endpoint returns success.

## Next workflow contracts

Use typed, bounded request/response DTOs for resident search, payment preview and apartment operations as those workflows are migrated. Keep business rules in Spring Boot domain services rather than duplicating them in MCP.
