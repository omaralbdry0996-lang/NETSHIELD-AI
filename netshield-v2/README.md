# NETSHIELD AI V2
Android defensive network diagnostics proof of concept.

## Scope
- Reads Android connectivity capabilities, DNS server list and route count.
- Resolves the fixed benign hostname `example.com`.
- Performs a normal HTTPS GET to `https://example.com/` and records status and elapsed time.
- Displays results locally; does not upload them.

This is a connectivity diagnostic, not a vulnerability scanner and not proof of a carrier billing/accounting flaw. It does not probe carrier infrastructure, modify HTTP headers, bypass billing, scan ports, or test unauthorized targets.

## Build
Open this folder in Android Studio or run `gradle assembleDebug`.
