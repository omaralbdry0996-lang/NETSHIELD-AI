# NETSHIELD AI V2 build status

The Android debug APK is built by the GitHub Actions workflow at `.github/workflows/netshield-v2.yml`.

Current scope:
- Read Android network transport, metered status, DNS resolver addresses, and route metadata.
- Resolve a benign public test hostname and verify ordinary HTTPS/TLS connectivity.
- Keep results local to the device.

This diagnostic build does not probe carrier billing controls, generate bypass hosts, or create unmetered-data tunnel configurations.
