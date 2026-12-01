# Security Policy

## Scope & Protocol Compatibility
**SecureSignal** is a hardened, privacy-focused fork of [Signal-Android](https://github.com/signalapp/Signal-Android). All end-to-end encryption (`libsignal`, PQXDH, Sealed Sender, RingRTC) remains 100% compatible with official Signal servers and clients.

## Verifying Official APKs
Every official release APK built by **securelife-org** is signed with the same release key. Before installing or upgrading, you can verify the APK signature with `apksigner`:

```bash
apksigner verify --print-certs SecureSignal-*.apk
```

Expected signing certificate fingerprint:
- **Owner:** `CN=SecureSignal, O=SecureSignal, C=US`
- **SHA-256:** `E4:8D:0F:50:A9:B4:42:75:58:96:1D:37:7E:03:60:8D:9B:C7:E0:31:82:B4:BD:BA:48:BE:A8:AF:E2:A9:EB:6B`

## Reporting a Vulnerability
- For vulnerabilities in **SecureSignal-specific modifications** (themes, Duress Wipe, Hidden Chats, Burn-After-Reading, On-Device Translation, or updater), please open a private security advisory via GitHub Security Advisories on this repository.
- For vulnerabilities in **upstream Signal Protocol / Signal-Android**, please report them directly to Signal via `security@signal.org`.
