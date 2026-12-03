FROM selenium/node-chrome:4.54.0-20261124

USER root
ARG BROWSER

# Les paquets proviennent des dépôts officiels des navigateurs.
RUN set -eux; \
    if [ "$BROWSER" = brave ]; then \
      curl -fsSLo /usr/share/keyrings/brave-browser-archive-keyring.gpg https://brave-browser-apt-release.s3.brave.com/brave-browser-archive-keyring.gpg; \
      curl -fsSLo /etc/apt/sources.list.d/brave-browser-release.sources https://brave-browser-apt-release.s3.brave.com/brave-browser.sources; \
      apt-get update; DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends brave-browser; \
    elif [ "$BROWSER" = opera ]; then \
      opera_repo=https://deb.opera.com/opera/pool/non-free/o/opera-stable; \
      opera_package=$(curl -fsSL "$opera_repo/" | grep -o 'opera-stable_[0-9.]*_amd64.deb' | sort -Vu | tail -n 1); \
      test -n "$opera_package"; curl -fsSL -o /tmp/opera.deb "$opera_repo/$opera_package"; \
      apt-get update; DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends /tmp/opera.deb; \
    else echo "Navigateur non pris en charge: $BROWSER"; exit 1; fi; \
    rm -rf /var/lib/apt/lists/* /tmp/opera.deb

# Retrouver la version Chromium réelle (différente du numéro Opera/Brave),
# puis installer un ChromeDriver correspondant, selon l'API Chrome for Testing.
RUN set -eux; \
    if [ "$BROWSER" = brave ]; then browser=/usr/bin/brave-browser; else browser=/usr/bin/opera; fi; \
    "$browser" --headless --no-sandbox --disable-gpu --disable-dev-shm-usage \
      --dump-dom 'data:text/html,<script>document.write(navigator.userAgent)</script>' > /tmp/browser-ua 2>/dev/null; \
    chromium_version=$(sed -n 's/.*Chrome\/\([0-9][0-9.]*\).*/\1/p' /tmp/browser-ua | head -n 1); \
    test -n "$chromium_version"; \
    chromium_build=$(echo "$chromium_version" | cut -d. -f1-3); \
    chromium_major=$(echo "$chromium_version" | cut -d. -f1); \
    driver_version=$(curl -fsSL "https://googlechromelabs.github.io/chrome-for-testing/LATEST_RELEASE_$chromium_build" || curl -fsSL "https://googlechromelabs.github.io/chrome-for-testing/LATEST_RELEASE_$chromium_major"); \
    curl -fsSL -o /tmp/driver.zip "https://storage.googleapis.com/chrome-for-testing-public/$driver_version/linux64/chromedriver-linux64.zip"; \
    unzip -q /tmp/driver.zip -d /tmp/driver; \
    install -m 755 /tmp/driver/chromedriver-linux64/chromedriver /opt/selenium/custom-chromedriver; \
    ln -sf /opt/selenium/custom-chromedriver /usr/bin/chromedriver; \
    rm -rf /tmp/driver /tmp/driver.zip /tmp/browser-ua

USER seluser
