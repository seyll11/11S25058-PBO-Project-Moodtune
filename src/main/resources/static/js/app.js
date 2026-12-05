(() => {
  const body = document.body;
  const sidebar = document.getElementById("sidebar");
  const toggles = document.querySelectorAll("[data-sidebar-toggle]");
  let backdrop = document.querySelector(".sidebar-backdrop");

  if (!backdrop) {
    backdrop = document.createElement("div");
    backdrop.className = "sidebar-backdrop";
    body.appendChild(backdrop);
  }

  const openSidebar = () => {
    if (!sidebar) return;
    sidebar.classList.add("is-open");
    body.classList.add("sidebar-open");
  };

  const closeSidebar = () => {
    if (!sidebar) return;
    sidebar.classList.remove("is-open");
    body.classList.remove("sidebar-open");
  };

  toggles.forEach((toggle) => {
    toggle.addEventListener("click", () => {
      if (sidebar && sidebar.classList.contains("is-open")) closeSidebar();
      else openSidebar();
    });
  });

  backdrop.addEventListener("click", closeSidebar);
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") closeSidebar();
  });
  window.addEventListener("resize", () => {
    if (window.innerWidth > 1100) closeSidebar();
  });

  // Flash messages: close button + gentle auto-dismiss.
  document.querySelectorAll("[data-flash-close]").forEach((button) => {
    button.addEventListener("click", () => {
      const flash = button.closest(".flash");
      if (!flash) return;
      flash.style.opacity = "0";
      flash.style.transform = "translateY(-4px)";
      window.setTimeout(() => flash.remove(), 180);
    });
  });
  window.setTimeout(() => {
    document.querySelectorAll(".flash--success, .flash--info").forEach((flash) => {
      flash.style.transition = "opacity .4s ease, transform .4s ease";
      flash.style.opacity = "0";
      flash.style.transform = "translateY(-4px)";
      window.setTimeout(() => flash.remove(), 420);
    });
  }, 6500);

  // Reveal-on-scroll for cards and sections.
  const revealItems = document.querySelectorAll(".reveal");
  if ("IntersectionObserver" in window && revealItems.length) {
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        entry.target.classList.add("is-visible");
        observer.unobserve(entry.target);
      });
    }, { threshold: 0.08, rootMargin: "0px 0px -30px 0px" });
    revealItems.forEach((item, index) => {
      item.style.transitionDelay = `${Math.min(index * 28, 240)}ms`;
      observer.observe(item);
    });
  } else {
    revealItems.forEach((item) => item.classList.add("is-visible"));
  }

  // Thin top loading bar for page transitions.
  const progress = document.createElement("div");
  progress.className = "route-progress";
  body.appendChild(progress);
  const startProgress = () => {
    progress.classList.remove("is-done");
    progress.style.width = "18%";
    window.setTimeout(() => { progress.style.width = "72%"; }, 120);
  };
  document.addEventListener("click", (event) => {
    const link = event.target instanceof Element ? event.target.closest("a") : null;
    if (!link) return;
    const href = link.getAttribute("href");
    if (!href || href.startsWith("#") || href.startsWith("mailto:") || href.startsWith("tel:")
        || link.target === "_blank" || link.hasAttribute("download") || event.metaKey || event.ctrlKey
        || event.shiftKey || event.altKey) return;
    if (link.origin !== window.location.origin) return;
    startProgress();
  });
  window.addEventListener("pageshow", () => {
    progress.classList.add("is-done");
    window.setTimeout(() => { progress.style.width = "0"; progress.classList.remove("is-done"); }, 500);
  });

  // ⌘K / Ctrl+K focuses the global search.
  document.addEventListener("keydown", (event) => {
    if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === "k") {
      const input = document.querySelector(".global-search input");
      if (input) {
        event.preventDefault();
        input.focus();
        input.select();
      }
    }
  });

  // Range inputs with data-output keep the linked output in sync.
  document.querySelectorAll('input[type="range"][data-output]').forEach((range) => {
    const target = document.getElementById(range.dataset.output);
    if (!target) return;
    const sync = () => { target.textContent = range.value; };
    range.addEventListener("input", sync);
    sync();
  });

  // Playlist cover picker (when present).
  const coverSelect = document.querySelector("[data-cover-select]");
  if (coverSelect) {
    const preview = document.querySelector("[data-cover-preview]");
    const label = document.querySelector("[data-cover-label]");
    const update = () => {
      if (!preview) return;
      preview.className = `playlist-cover cover-${coverSelect.value}`;
      if (label) label.textContent = coverSelect.options[coverSelect.selectedIndex].textContent;
    };
    coverSelect.addEventListener("change", update);
    update();
  }
})();
