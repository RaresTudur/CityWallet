/* card-tilt.js — 3D tilt + glare on the wallet transit card.
   Respects prefers-reduced-motion and pointer capability. */
(function () {
  const reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const finePointer = window.matchMedia("(pointer: fine)").matches;
  if (reduce || !finePointer) return;

  const MAX = 6; // degrees — the brief's 6° tilt

  document.querySelectorAll("[data-tilt]").forEach((card) => {
    const glare = card.querySelector(".tc__glare");

    function onMove(e) {
      const r = card.getBoundingClientRect();
      const px = (e.clientX - r.left) / r.width;  // 0..1
      const py = (e.clientY - r.top) / r.height;  // 0..1

      const rotateY = (px - 0.5) * 2 * MAX;
      const rotateX = (0.5 - py) * 2 * MAX;

      card.style.transform =
        `rotateX(${rotateX.toFixed(2)}deg) rotateY(${rotateY.toFixed(2)}deg) translateZ(0)`;

      if (glare) {
        glare.style.setProperty("--mx", (px * 100).toFixed(1) + "%");
        glare.style.setProperty("--my", (py * 100).toFixed(1) + "%");
      }
    }

    function reset() {
      card.style.transform = "";
    }

    card.addEventListener("mousemove", onMove);
    card.addEventListener("mouseleave", reset);
  });
})();
