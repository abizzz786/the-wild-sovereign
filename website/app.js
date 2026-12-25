(() => {
  // Subtle jungle firefly ambiance (respects reduced motion)
  const canvas = document.getElementById("fireflies");
  const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  if (canvas && !prefersReduced) {
    const ctx = canvas.getContext("2d");
    let width = 0;
    let height = 0;
    const count = 34;
    const flies = [];

    const resize = () => {
      width = canvas.width = window.innerWidth;
      height = canvas.height = window.innerHeight;
    };
    resize();
    window.addEventListener("resize", resize);

    for (let i = 0; i < count; i++) {
      flies.push({
        x: Math.random() * width,
        y: Math.random() * height,
        r: Math.random() * 1.9 + 0.7,
        vx: (Math.random() - 0.5) * 0.25,
        vy: (Math.random() - 0.5) * 0.22 - 0.05,
        phase: Math.random() * Math.PI * 2,
        speed: Math.random() * 0.02 + 0.008,
      });
    }

    const tick = () => {
      ctx.clearRect(0, 0, width, height);
      for (const f of flies) {
        f.x += f.vx;
        f.y += f.vy;
        f.phase += f.speed;
        if (f.x < -10) f.x = width + 10;
        if (f.x > width + 10) f.x = -10;
        if (f.y < -10) f.y = height + 10;
        if (f.y > height + 10) f.y = -10;

        const alpha = (Math.sin(f.phase) + 1) * 0.36 + 0.08;
        const grad = ctx.createRadialGradient(f.x, f.y, 0, f.x, f.y, f.r * 5);
        grad.addColorStop(0, `rgba(231, 201, 133, ${alpha})`);
        grad.addColorStop(1, "rgba(231, 201, 133, 0)");
        ctx.fillStyle = grad;
        ctx.beginPath();
        ctx.arc(f.x, f.y, f.r * 5, 0, Math.PI * 2);
        ctx.fill();
      }
      requestAnimationFrame(tick);
    };
    requestAnimationFrame(tick);
  }

  // Copy SHA-256 button
  const copyBtn = document.getElementById("copy-hash");
  const hashEl = document.getElementById("apk-hash");
  if (copyBtn && hashEl) {
    copyBtn.addEventListener("click", async () => {
      try {
        await navigator.clipboard.writeText(hashEl.textContent.trim());
        const prev = copyBtn.textContent;
        copyBtn.textContent = "Copied!";
        setTimeout(() => {
          copyBtn.textContent = prev;
        }, 1600);
      } catch {
        copyBtn.textContent = "Select & Copy";
      }
    });
  }
})();
