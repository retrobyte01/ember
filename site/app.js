(function () {
  const CURRENCIES = {
    INR: { symbol: "₹", indian: true, scale: 1 },
    USD: { symbol: "$", indian: false, scale: 0.012 },
    EUR: { symbol: "€", indian: false, scale: 0.011 },
    GBP: { symbol: "£", indian: false, scale: 0.0095 }
  };

  let state = {
    theme: "terminal",
    currency: "INR",
    tab: "home",
    hidden: false
  };

  const phoneFrame = document.getElementById("phone-frame");
  const phoneBody = document.getElementById("phone-body");
  const phoneBrandText = document.getElementById("phone-brand-text");
  const phoneLogoSlot = document.getElementById("phone-logo-slot");
  const hideBtn = document.getElementById("phone-hide-btn");

  function fmt(paise, opts) {
    const o = opts || {};
    const cfg = CURRENCIES[state.currency];
    if (state.hidden) {
      return cfg.symbol + " ••••";
    }
    const scaled = Math.round((paise * cfg.scale) / 100);
    const absMajor = Math.abs(scaled);
    const str = String(absMajor);
    let grouped = str;
    if (cfg.indian) {
      if (str.length > 3) {
        const last = str.slice(-3);
        const rest = str.slice(0, -3).replace(/\B(?=(\d{2})+(?!\d))/g, ",");
        grouped = rest + "," + last;
      }
    } else {
      grouped = str.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
    }
    const prefix = paise < 0 ? "− " : o.plus && paise > 0 ? "+ " : "";
    return prefix + cfg.symbol + grouped;
  }

  function mascotSvg(body, eyes) {
    return (
      '<svg width="22" height="22" viewBox="0 0 256 256" fill="none">' +
      '<rect x="112" y="34" width="32" height="16" fill="' + body + '"/>' +
      '<rect x="64" y="50" width="128" height="20" fill="' + body + '"/>' +
      '<rect x="44" y="70" width="28" height="80" fill="' + body + '"/>' +
      '<rect x="184" y="70" width="28" height="80" fill="' + body + '"/>' +
      '<rect x="64" y="150" width="128" height="20" fill="' + body + '"/>' +
      '<rect x="116" y="170" width="24" height="22" fill="' + body + '"/>' +
      '<rect x="84" y="192" width="88" height="18" fill="' + body + '"/>' +
      '<rect x="92" y="96" width="24" height="28" fill="' + eyes + '"/>' +
      '<rect x="140" y="96" width="24" height="28" fill="' + eyes + '"/>' +
      "</svg>"
    );
  }

  function renderHeader() {
    phoneFrame.setAttribute("data-theme", state.theme);
    if (state.theme === "cli") {
      phoneBrandText.textContent = "> ember";
      phoneBrandText.style.fontFamily = "var(--mono)";
      phoneLogoSlot.innerHTML = mascotSvg("#D97757", "#F4F1EA");
    } else if (state.theme === "m3") {
      phoneBrandText.textContent = "Ember";
      phoneBrandText.style.fontFamily = "var(--sans)";
      phoneLogoSlot.innerHTML = mascotSvg("#5B3FD0", "#22005D");
    } else {
      phoneBrandText.textContent = "EMBER";
      phoneBrandText.style.fontFamily = "var(--mono)";
      phoneLogoSlot.innerHTML = mascotSvg("#C8FF00", "#24D4FF");
    }
    hideBtn.textContent = state.hidden ? "SHOW" : "HIDE";
  }

  function renderHome() {
    const heroBlock =
      state.theme === "m3"
        ? '<div class="hero-card-m3">' +
          '<div style="font-size:12px;opacity:.78;font-weight:600">Good evening</div>' +
          '<div class="phone-amount-xl">' + fmt(2435000) + "</div>" +
          '<div style="font-size:12px;opacity:.78">Available balance</div>' +
          '<div style="margin-top:10px;display:inline-block;padding:5px 11px;border-radius:999px;background:rgba(34,0,93,.1);font-size:11px;font-weight:600">Potential ' + fmt(2565000) + "</div>" +
          "</div>"
        : '<div class="phone-balance-center">' +
          '<div class="phone-mono-lbl">' + (state.theme === "cli" ? "> good evening" : "GOOD EVENING") + "</div>" +
          '<div class="phone-amount-xl">' + fmt(2435000) + "</div>" +
          '<div class="phone-mono-lbl" style="color:var(--p-primary)">' + (state.theme === "cli" ? "available_balance" : "AVAILABLE BALANCE") + "</div>" +
          '<div style="margin-top:10px"><span class="badge-mini" style="background:var(--p-surface);border:1px solid var(--p-border);color:var(--p-secondary)">POTENTIAL ' + fmt(2565000) + "</span></div>" +
          "</div>";

    return (
      heroBlock +
      '<div class="phone-card">' +
      '<div class="phone-row"><span style="font-size:12px;color:var(--p-muted);font-weight:600">Monthly budget</span><span class="phone-mono-lbl" style="color:var(--p-primary)">62%</span></div>' +
      '<div class="progress-track"><div class="progress-fill" style="width:62%"></div></div>' +
      '<div class="phone-row" style="margin-top:7px;font-size:11px;color:var(--p-muted)"><span>' + fmt(930000) + " of " + fmt(1500000) + "</span><span>" + fmt(71200) + "/day left</span></div>" +
      "</div>" +
      '<div class="phone-two-col">' +
      '<div class="phone-card"><div class="phone-mono-lbl">INCOME</div><div style="font-size:16px;font-weight:700;color:var(--p-income);margin-top:4px">' + fmt(1850000, { plus: true }) + "</div></div>" +
      '<div class="phone-card"><div class="phone-mono-lbl">SPENT</div><div style="font-size:16px;font-weight:700;color:var(--p-expense);margin-top:4px">' + fmt(-930000) + "</div></div>" +
      "</div>" +
      '<div class="phone-card">' +
      '<div class="phone-row"><span style="font-weight:600;font-size:13px">Food</span><span style="font-weight:700;color:var(--p-expense);font-size:13px">' + fmt(-35000) + "</span></div>" +
      '<div style="font-size:11px;color:var(--p-muted);margin-top:2px">Dinner split · 7:42 PM</div>' +
      "</div>"
    );
  }

  function renderHistory() {
    const rows = [
      { cat: "Food", meta: "Lunch & coffee · 2:15 PM", amt: -42000 },
      { cat: "Freelance", meta: "UI review milestone · 11:10 AM", amt: 850000 },
      { cat: "Transport", meta: "Metro card top-up · Yesterday", amt: -25000 },
      { cat: "Subscriptions", meta: "Cloud storage · Auto-posted", amt: -19900 }
    ];
    return (
      '<div class="phone-mono-lbl">TODAY &amp; RECENT</div>' +
      rows
        .map(function (r) {
          const isInc = r.amt > 0;
          return (
            '<div class="phone-card"><div class="phone-row"><div><div style="font-weight:600;font-size:13px">' +
            r.cat +
            '</div><div style="font-size:11px;color:var(--p-muted)">' +
            r.meta +
            '</div></div><div style="font-weight:700;font-size:13.5px;color:' +
            (isInc ? "var(--p-income)" : "var(--p-expense)") +
            '">' +
            fmt(r.amt, { plus: isInc }) +
            "</div></div></div>"
          );
        })
        .join("")
    );
  }

  function renderPeople() {
    return (
      '<div class="phone-two-col">' +
      '<div class="phone-card"><div class="phone-mono-lbl">THEY OWE YOU</div><div style="font-size:16px;font-weight:700;color:var(--p-secondary);margin-top:4px">' + fmt(210000) + "</div></div>" +
      '<div class="phone-card"><div class="phone-mono-lbl">YOU OWE</div><div style="font-size:16px;font-weight:700;color:var(--p-primary);margin-top:4px">' + fmt(80000) + "</div></div>" +
      "</div>" +
      '<div class="phone-card">' +
      '<div class="phone-row"><span style="font-weight:700;font-size:14px">Rahul</span><span class="badge-mini" style="background:rgba(36,212,255,.15);color:var(--p-secondary)">PARTIAL</span></div>' +
      '<div class="phone-row" style="margin-top:4px;font-size:12px;color:var(--p-muted)"><span>Concert tickets · Due 28 Dec</span><strong style="color:var(--p-text)">' + fmt(150000) + "</strong></div>" +
      '<div class="progress-track"><div class="progress-fill" style="width:60%;background:var(--p-secondary)"></div></div>' +
      "</div>" +
      '<div class="phone-card">' +
      '<div class="phone-row"><span style="font-weight:700;font-size:14px">Aarav</span><span class="badge-mini" style="background:rgba(255,92,108,.15);color:var(--p-expense)">OVERDUE</span></div>' +
      '<div class="phone-row" style="margin-top:4px;font-size:12px;color:var(--p-muted)"><span>Dinner split</span><strong style="color:var(--p-expense)">' + fmt(80000) + "</strong></div>" +
      "</div>"
    );
  }

  function renderStats() {
    const bars = [
      { m: "JUL", i: 60, e: 40 },
      { m: "AUG", i: 70, e: 55 },
      { m: "SEP", i: 64, e: 42 },
      { m: "OCT", i: 82, e: 60 },
      { m: "NOV", i: 75, e: 48 },
      { m: "DEC", i: 94, e: 47 }
    ];
    return (
      '<div class="phone-card">' +
      '<div class="phone-row"><span class="phone-mono-lbl">6-MONTH CASHFLOW</span><span class="badge-mini" style="background:var(--p-elev);color:var(--p-income)">↓ 12% SPEND</span></div>' +
      '<div style="display:flex;align-items:flex-end;justify-content:space-between;height:86px;margin-top:14px;gap:6px">' +
      bars
        .map(function (b) {
          return (
            '<div style="flex:1;display:flex;flex-direction:column;align-items:center;gap:4px">' +
            '<div style="display:flex;align-items:flex-end;gap:3px;height:66px">' +
            '<div style="width:6px;height:' + b.i + '%;border-radius:3px;background:var(--p-income)"></div>' +
            '<div style="width:6px;height:' + b.e + '%;border-radius:3px;background:var(--p-expense)"></div>' +
            '</div><span class="phone-mono-lbl">' + b.m + "</span></div>"
          );
        })
        .join("") +
      "</div></div>" +
      '<div class="phone-card"><div class="phone-row"><span style="font-size:13px;font-weight:600">Food</span><span style="font-weight:700;font-size:13px">' + fmt(410000) + '</span></div><div class="progress-track"><div class="progress-fill" style="width:68%"></div></div></div>' +
      '<div class="phone-card"><div class="phone-row"><span style="font-size:13px;font-weight:600">Subscriptions</span><span style="font-weight:700;font-size:13px">' + fmt(295000) + '</span></div><div class="progress-track"><div class="progress-fill" style="width:45%;background:var(--p-secondary)"></div></div></div>'
    );
  }

  function render() {
    renderHeader();
    if (state.tab === "history") phoneBody.innerHTML = renderHistory();
    else if (state.tab === "people") phoneBody.innerHTML = renderPeople();
    else if (state.tab === "stats") phoneBody.innerHTML = renderStats();
    else phoneBody.innerHTML = renderHome();
  }

  document.querySelectorAll("[data-theme-choice]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      state.theme = btn.getAttribute("data-theme-choice");
      document.querySelectorAll("[data-theme-choice]").forEach(function (b) { b.classList.remove("active"); });
      btn.classList.add("active");
      render();
    });
  });

  document.querySelectorAll("[data-currency-choice]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      state.currency = btn.getAttribute("data-currency-choice");
      document.querySelectorAll("[data-currency-choice]").forEach(function (b) { b.classList.remove("active"); });
      btn.classList.add("active");
      render();
    });
  });

  document.querySelectorAll("[data-phone-tab]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      state.tab = btn.getAttribute("data-phone-tab");
      document.querySelectorAll("[data-phone-tab]").forEach(function (b) { b.classList.remove("active"); });
      btn.classList.add("active");
      render();
    });
  });

  hideBtn.addEventListener("click", function () {
    state.hidden = !state.hidden;
    render();
  });

  // Screenshot Lightbox
  const lightbox = document.getElementById("shot-lightbox");
  const lightboxImg = document.getElementById("lightbox-img");
  const lightboxTitle = document.getElementById("lightbox-title");
  const lightboxDesc = document.getElementById("lightbox-desc");
  const lightboxClose = document.getElementById("lightbox-close");

  document.querySelectorAll("[data-shot-src]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      lightboxImg.src = btn.getAttribute("data-shot-src");
      lightboxImg.alt = btn.getAttribute("data-shot-title") || "";
      lightboxTitle.textContent = btn.getAttribute("data-shot-title") || "Screenshot";
      lightboxDesc.textContent = btn.getAttribute("data-shot-desc") || "";
      lightbox.classList.add("open");
    });
  });

  function closeLightbox() {
    lightbox.classList.remove("open");
  }
  lightboxClose.addEventListener("click", closeLightbox);
  lightbox.addEventListener("click", function (e) {
    if (e.target === lightbox) closeLightbox();
  });
  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape") closeLightbox();
  });

  render();

  fetch("https://api.github.com/repos/retrobyte01/ember/releases/latest")
    .then(function (r) { return r.ok ? r.json() : null; })
    .then(function (rel) {
      if (!rel || !rel.tag_name) return;
      const asset = (rel.assets || []).find(function (a) { return a.name && a.name.endsWith(".apk"); });
      document.getElementById("rel-version").textContent = rel.tag_name;
      if (asset) {
        const mb = (asset.size / (1024 * 1024)).toFixed(1) + " MiB";
        document.getElementById("rel-name").textContent = asset.name;
        document.getElementById("rel-size").textContent = mb;
        const digest = (asset.digest || "").replace("sha256:", "");
        if (digest.length >= 16) {
          document.getElementById("rel-sha").textContent = digest.slice(0, 10) + "..." + digest.slice(-8);
        }
        if (asset.browser_download_url && asset.browser_download_url.startsWith("https://github.com/retrobyte01/ember/")) {
          document.getElementById("hero-download-btn").href = asset.browser_download_url;
          document.getElementById("nav-download-btn").href = asset.browser_download_url;
          document.getElementById("footer-download-btn").href = asset.browser_download_url;
        }
        document.getElementById("hero-download-label").textContent = "Download Ember " + rel.tag_name + " APK";
      }
    })
    .catch(function () {});
})();
