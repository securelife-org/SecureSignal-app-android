(function () {
  const REPO = "securelife-org/SecureSignal-app-android";
  const API_URL = `https://api.github.com/repos/${REPO}/releases/latest`;

  // Copy-to-clipboard buttons
  document.querySelectorAll(".copy-btn").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const value = btn.getAttribute("data-copy");
      if (!value) return;
      try {
        await navigator.clipboard.writeText(value);
        const orig = btn.textContent;
        btn.textContent = "Copied!";
        setTimeout(() => {
          btn.textContent = orig;
        }, 1600);
      } catch (_) {
        // Fallback: no-op if clipboard blocked
      }
    });
  });

  // Hydrate latest release info dynamically from GitHub Releases API
  async function loadLatestRelease() {
    try {
      const res = await fetch(API_URL, {
        headers: { Accept: "application/vnd.github+json" },
      });
      if (!res.ok) return;
      const release = await res.json();
      const assets = Array.isArray(release.assets) ? release.assets : [];
      const apk = assets.find((a) => a.name && a.name.endsWith(".apk"));
      if (!apk) return;

      // Update download links
      document.querySelectorAll(".js-download-link").forEach((el) => {
        el.href = apk.browser_download_url;
      });
      document.querySelectorAll(".js-release-link").forEach((el) => {
        el.href = release.html_url;
      });

      // Parse tag like v8.36.1-178018
      const tag = (release.tag_name || "").replace(/^v/, "");
      const [ver, build] = tag.split("-");
      const label = ver ? `Download APK (v${ver})` : "Download Latest APK";
      document.querySelectorAll(".js-download-label").forEach((el) => {
        el.textContent = label;
      });
      document.querySelectorAll(".js-version-badge").forEach((el) => {
        el.textContent = build ? `v${ver} · Build ${build}` : `v${tag}`;
      });
      if (typeof apk.size === "number") {
        const mb = (apk.size / (1024 * 1024)).toFixed(1);
        document.querySelectorAll(".js-size-badge").forEach((el) => {
          el.textContent = `${mb} MB`;
        });
      }
      document.querySelectorAll(".js-apk-name").forEach((el) => {
        el.textContent = `(${apk.name})`;
      });
    } catch (_) {
      // Keep static fallback values if offline or rate-limited
    }
  }

  loadLatestRelease();
})();
