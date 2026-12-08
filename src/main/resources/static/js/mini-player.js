(() => {
  const player = document.getElementById("mini-player");
  const title = document.getElementById("mini-player-title");
  const artist = document.getElementById("mini-player-artist");
  const status = document.getElementById("mini-player-status");
  const closeButton = document.getElementById("mini-player-close");
  const audioWrap = document.getElementById("mini-player-audio-wrap");
  const audio = document.getElementById("mini-player-audio");
  const videoWrap = document.getElementById("mini-player-video-wrap");
  const video = document.getElementById("mini-player-video");
  const toggle = document.getElementById("mini-player-toggle");
  const playIcon = player ? player.querySelector(".mini-player-play-icon") : null;
  const pauseIcon = player ? player.querySelector(".mini-player-pause-icon") : null;
  const seek = document.getElementById("mini-player-seek");
  const current = document.getElementById("mini-player-current");
  const duration = document.getElementById("mini-player-duration");
  const volume = document.getElementById("mini-player-volume");
  const mute = document.getElementById("mini-player-mute");
  const back = document.getElementById("mini-player-back");
  const forward = document.getElementById("mini-player-forward");
  const repeatButton = document.getElementById("mini-player-repeat");

  if (!player || !title || !artist || !status || !closeButton || !audioWrap || !audio
      || !videoWrap || !video || !toggle || !seek || !current || !duration || !volume) {
    return;
  }

  const storageKey = "nadarasa.mini-player";
  const volumeKey = "nadarasa.mini-player.volume";
  const repeatKey = "nadarasa.mini-player.repeat";
  const validVideoId = (id) => /^[A-Za-z0-9_-]{11}$/.test(id || "");
  let repeat = false;
  try {
    repeat = sessionStorage.getItem(repeatKey) === "1";
  } catch (error) {
    /* Storage can be unavailable in private mode. */
  }
  const videoUrl = (id, autoplay) =>
    `https://www.youtube-nocookie.com/embed/${id}?autoplay=${autoplay}&rel=0${repeat ? `&loop=1&playlist=${id}` : ""}`;
  const formatTime = (seconds) => {
    if (!Number.isFinite(seconds) || seconds < 0) return "0:00";
    const minutes = Math.floor(seconds / 60);
    const rest = Math.floor(seconds % 60);
    return `${minutes}:${String(rest).padStart(2, "0")}`;
  };

  let mode = "audio";
  let lastVolume = Number(sessionStorage.getItem(volumeKey) || volume.value || 0.8);
  let state = { kind: "audio", url: "", id: "", title: "", artist: "", time: 0 };

  audio.volume = Math.min(1, Math.max(0, lastVolume));
  volume.value = String(audio.volume);

  const showPlayer = () => {
    player.hidden = false;
    document.documentElement.classList.add("has-mini-player");
  };

  const save = (patch = {}) => {
    state = { ...state, ...patch, volume: audio.volume };
    try {
      sessionStorage.setItem(storageKey, JSON.stringify(state));
      sessionStorage.setItem(volumeKey, String(audio.volume));
    } catch (error) {
      /* Storage can be unavailable in private mode. */
    }
  };

  const updatePlayIcons = () => {
    const playing = mode === "audio" && !audio.paused && !!audio.src;
    if (playIcon) playIcon.hidden = playing;
    if (pauseIcon) pauseIcon.hidden = !playing;
    toggle.setAttribute("aria-label", playing ? "Jeda lagu" : "Putar lagu");
  };

  const updateRepeat = () => {
    audio.loop = repeat && mode === "audio";
    if (!repeatButton) return;
    repeatButton.classList.toggle("is-active", repeat);
    repeatButton.setAttribute("aria-pressed", String(repeat));
    repeatButton.setAttribute("aria-label", repeat ? "Matikan ulangi lagu" : "Ulangi lagu");
  };

  const setTrack = (trackTitle, trackArtist) => {
    title.textContent = trackTitle || "Nadarasa";
    artist.textContent = trackArtist || "";
    status.textContent = "";
    showPlayer();
  };

  const recordPlay = (trackTitle, trackArtist, kind) => {
    const tokenMeta = document.querySelector('meta[name="_csrf"]');
    const headerMeta = document.querySelector('meta[name="_csrf_header"]');
    const token = tokenMeta ? tokenMeta.getAttribute("content") : "";
    if (!token) return;
    const data = new URLSearchParams();
    data.set("title", trackTitle || "Nadarasa");
    if (trackArtist) data.set("artist", trackArtist);
    data.set("kind", kind || "audio");
    fetch("/api/plays", {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
        [headerMeta ? headerMeta.getAttribute("content") : "X-CSRF-TOKEN"]: token
      },
      body: data.toString()
    }).catch(() => {
      /* Playback should never be interrupted by analytics. */
    });
  };

  const resetMedia = () => {
    audio.pause();
    audio.removeAttribute("src");
    audio.load();
    video.removeAttribute("src");
    audioWrap.hidden = true;
    videoWrap.hidden = true;
    player.classList.remove("is-video");
    document.documentElement.classList.remove("has-mini-video");
    current.textContent = "0:00";
    duration.textContent = "0:00";
    seek.value = "0";
    updatePlayIcons();
  };

  const playAudio = (url, trackTitle, trackArtist) => {
    if (!url || !/^https:\/\//i.test(url)) return;
    mode = "audio";
    resetMedia();
    audioWrap.hidden = false;
    videoWrap.hidden = true;
    player.classList.remove("is-video");
    document.documentElement.classList.remove("has-mini-video");
    setTrack(trackTitle, trackArtist);
    updateRepeat();
    if (audio.src !== url) {
      audio.src = url;
      audio.load();
    }
    save({ kind: "audio", url, id: "", title: trackTitle || "", artist: trackArtist || "", time: 0 });
    recordPlay(trackTitle, trackArtist, "audio");
    audio.play().catch(() => {
      status.textContent = "Tekan tombol putar untuk memulai audio.";
    });
    updatePlayIcons();
  };

  const playVideo = (id, trackTitle) => {
    if (!validVideoId(id)) return;
    mode = "video";
    resetMedia();
    audioWrap.hidden = true;
    videoWrap.hidden = false;
    player.classList.add("is-video");
    document.documentElement.classList.add("has-mini-player", "has-mini-video");
    setTrack(trackTitle || "Video YouTube", "YouTube");
    updateRepeat();
    video.src = videoUrl(id, 1);
    save({ kind: "video", url: "", id, title: trackTitle || "Video YouTube", artist: "YouTube", time: 0 });
    recordPlay(trackTitle || "Video YouTube", "YouTube", "video");
  };

  document.addEventListener("click", (event) => {
    if (!(event.target instanceof Element)) return;
    const audioButton = event.target.closest(".mini-audio-play");
    if (audioButton) {
      playAudio(audioButton.dataset.audioUrl, audioButton.dataset.trackTitle, audioButton.dataset.trackArtist);
      return;
    }
    const videoButton = event.target.closest(".youtube-play-button");
    if (videoButton) {
      playVideo(videoButton.dataset.videoId, videoButton.dataset.videoTitle);
    }
  });

  toggle.addEventListener("click", () => {
    if (mode !== "audio" || !audio.src) return;
    if (audio.paused) {
      audio.play().catch(() => {
        status.textContent = "Audio tidak dapat diputar. Coba versi YouTube.";
      });
    } else {
      audio.pause();
    }
  });

  back.addEventListener("click", () => {
    if (mode === "audio" && audio.src) audio.currentTime = Math.max(0, audio.currentTime - 10);
  });

  forward.addEventListener("click", () => {
    if (mode === "audio" && audio.src && Number.isFinite(audio.duration)) {
      audio.currentTime = Math.min(audio.duration, audio.currentTime + 10);
    }
  });

  if (repeatButton) {
    repeatButton.addEventListener("click", () => {
      repeat = !repeat;
      try {
        sessionStorage.setItem(repeatKey, repeat ? "1" : "0");
      } catch (error) {
        /* Storage can be unavailable in private mode. */
      }
      updateRepeat();
      if (mode === "video" && validVideoId(state.id)) {
        video.src = videoUrl(state.id, 1);
      }
    });
  }

  seek.addEventListener("input", () => {
    if (mode === "audio" && audio.src && Number.isFinite(audio.duration)) {
      audio.currentTime = (Number(seek.value) / 100) * audio.duration;
    }
  });

  volume.addEventListener("input", () => {
    audio.volume = Math.min(1, Math.max(0, Number(volume.value)));
    if (audio.volume > 0) lastVolume = audio.volume;
    save();
    updateMuteIcon();
  });

  const updateMuteIcon = () => {
    if (!mute) return;
    mute.classList.toggle("is-muted", audio.muted || audio.volume === 0);
    mute.setAttribute("aria-label", audio.muted || audio.volume === 0 ? "Nyalakan suara" : "Bisukan suara");
  };

  if (mute) {
    mute.addEventListener("click", () => {
      audio.muted = !audio.muted;
      if (!audio.muted && audio.volume === 0) {
        audio.volume = lastVolume || 0.8;
        volume.value = String(audio.volume);
      }
      updateMuteIcon();
    });
  }

  audio.addEventListener("loadedmetadata", () => {
    duration.textContent = formatTime(audio.duration);
    if (Number.isFinite(state.time) && state.time > 0 && Math.abs(audio.currentTime - state.time) > 1) {
      audio.currentTime = Math.min(state.time, Math.max(0, audio.duration - 0.5));
    }
  });

  audio.addEventListener("timeupdate", () => {
    current.textContent = formatTime(audio.currentTime);
    if (Number.isFinite(audio.duration) && audio.duration > 0) {
      seek.value = String((audio.currentTime / audio.duration) * 100);
    }
    if (mode === "audio") save({ time: audio.currentTime });
  });

  audio.addEventListener("play", () => {
    status.textContent = "";
    updatePlayIcons();
  });

  audio.addEventListener("pause", updatePlayIcons);

  audio.addEventListener("ended", () => {
    status.textContent = "Pemutaran selesai.";
    updatePlayIcons();
  });

  audio.addEventListener("error", () => {
    status.textContent = "Pratinjau audio tidak dapat diputar. Coba pilih versi YouTube.";
    updatePlayIcons();
  });

  closeButton.addEventListener("click", () => {
    resetMedia();
    player.hidden = true;
    document.documentElement.classList.remove("has-mini-player", "has-mini-video");
    try {
      sessionStorage.removeItem(storageKey);
    } catch (error) {
      /* ignore */
    }
  });

  try {
    const saved = JSON.parse(sessionStorage.getItem(storageKey) || "null");
    if (saved && saved.kind === "audio" && /^https:\/\//i.test(saved.url || "")) {
      mode = "audio";
      state = saved;
      audio.src = saved.url;
      audioWrap.hidden = false;
      videoWrap.hidden = true;
      audio.volume = Math.min(1, Math.max(0, Number(saved.volume ?? lastVolume)));
      volume.value = String(audio.volume);
      setTrack(saved.title, saved.artist);
      status.textContent = "Posisi terakhir disimpan; tekan putar untuk melanjutkan.";
      updateRepeat();
      updateMuteIcon();
    } else if (saved && saved.kind === "video" && validVideoId(saved.id)) {
      mode = "video";
      state = saved;
      video.src = videoUrl(saved.id, 0);
      audioWrap.hidden = true;
      videoWrap.hidden = false;
      player.classList.add("is-video");
      document.documentElement.classList.add("has-mini-player", "has-mini-video");
      setTrack(saved.title, "YouTube · pilih putar untuk melanjutkan");
    }
  } catch (error) {
    try { sessionStorage.removeItem(storageKey); } catch (ignored) { /* ignore */ }
  }

  updatePlayIcons();
  updateMuteIcon();
  updateRepeat();
})();
