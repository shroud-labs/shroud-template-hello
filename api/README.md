# API specs

OpenAPI 3 specs (`*.yaml`) for every backend this app calls live here, one file per API.
Write or update the spec first, then the Ktor client and repository that use it.
Shroud's preview uses fakes generated from these specs, so it works without a server.

Never put API keys, tokens or real user data in a spec.
