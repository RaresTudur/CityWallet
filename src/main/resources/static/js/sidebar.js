/* sidebar.js — keyboard accessibility for the icon-only sidebar.
   Hover labels are pure CSS; this adds focus reveal + arrow-key roving. */
(function () {
  const nav = document.querySelector(".nav");
  if (!nav) return;

  const items = Array.from(nav.querySelectorAll(".nav__item"));

  // Reveal the label on keyboard focus, mirroring the CSS hover behaviour.
  items.forEach((item) => {
    const label = item.querySelector(".nav__label");
    if (!label) return;
    item.addEventListener("focus", () => {
      label.style.opacity = "1";
      label.style.transform = "translateX(0)";
    });
    item.addEventListener("blur", () => {
      label.style.opacity = "";
      label.style.transform = "";
    });
  });

  // Up/Down arrows move between nav items.
  nav.addEventListener("keydown", (e) => {
    if (e.key !== "ArrowDown" && e.key !== "ArrowUp") return;
    const i = items.indexOf(document.activeElement);
    if (i === -1) return;
    e.preventDefault();
    const next = e.key === "ArrowDown" ? i + 1 : i - 1;
    const target = items[(next + items.length) % items.length];
    target.focus();
  });
})();
