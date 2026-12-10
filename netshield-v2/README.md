# NETSHIELD AI — Offline SIM Diagnostics V3

Android read-only diagnostics focused on a cellular connection that appears connected but has no working internet.

## Checks
- Active default network transport (cellular, Wi-Fi, or Ethernet).
- Android INTERNET and VALIDATED network capabilities.
- Metered status, advertised DNS servers, and route count.
- A single benign DNS lookup for example.com.
- A normal HTTPS request to https://example.com/ only when DNS succeeds.

## Important limits
- The app inspects Android's active default data network; it cannot reliably identify the selected eSIM profile on every Android device.
- It does not inspect carrier hosts, probe carrier infrastructure, alter headers/APN settings, scan ports, bypass billing, or attempt to obtain unpaid service.
- A connected cellular network does not necessarily mean internet service is active.
- Results are diagnostic indicators, not proof of a carrier fault or security vulnerability.

## Build
Open this folder in Android Studio or run `gradle assembleDebug`.
