# Changelog

## 0.1.0

First release.

- `OboTravelClient` with a builder: one method for each of the 14 public search tools of the MCP server, plus `callTool`, `listTools`, `initialize`, `notify` and `ping`. Java 17, `java.net.http`, one runtime dependency (`jackson-databind`).
- Args records with builders for every tool: unset values are left out of the request, an explicit `false` or `0` is sent. Typed result records that tolerate unknown, missing and mistyped fields and keep the structured answer in `raw()`.
- Unchecked `ToolException` and `TransportException` under `OboTravelException`, with codes in `ErrorCodes`, `isRetryable()` and `retryAfter()`. Nothing retries or waits.
- Optional personal key sent in `X-OBO-Key`: refused over plain http to a remote host, never shown by `toString()` or in exception messages.
- Redirects are never followed and answers are capped at 8 MB.
- A Quickstart and a live search example, and a test suite that runs against an in-repo mock server.
