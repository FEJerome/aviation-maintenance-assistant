# Documentation Index

**Current contractual docs** — describe the system as it works today; where any document below disagrees with a historical snapshot, these win:

- [API reference](API.md) / [API 参考](API.zh-CN.md) — request/response examples and the error catalog
- [Configuration](CONFIGURATION.md) / [配置](CONFIGURATION.zh-CN.md) — OpenAI-compatible BYOK, ChromaDB, local-only mode, rate limiting
- [Architecture](ARCHITECTURE.md) — module responsibilities and data flow
- [MCP](MCP.md) — read-only `ask_maintenance_question` over streamable HTTP
- Root [README](../README.md) / [README.zh-CN](../README.zh-CN.md) and [DEPLOY](../DEPLOY.md) / [DEPLOY.zh-CN](../DEPLOY.zh-CN.md) — overview and deployment guides

**Historical design snapshots** — frozen at implementation time; they may reference retired paths, removed classes, or superseded configuration keys, and are kept for historical context only, not as a description of current behavior:

- [ADR/](ADR/) — Architecture Decision Records
- [design/](design/) — feature design documents
- [test-reports/](test-reports/) — point-in-time review and test reports
