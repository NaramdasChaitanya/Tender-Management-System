// TenderNova shell behaviour: mobile navigation toggle.
(function () {
  var sidebar = document.querySelector('.sidebar');
  var toggle = sidebar && sidebar.querySelector('.nav-toggle');
  if (!toggle) return;

  function setOpen(open) {
    sidebar.classList.toggle('open', open);
    toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
  }

  toggle.addEventListener('click', function () {
    setOpen(!sidebar.classList.contains('open'));
  });
  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape' && sidebar.classList.contains('open')) { setOpen(false); toggle.focus(); }
  });
  // Close the menu when the viewport grows back to desktop width.
  window.matchMedia('(min-width: 901px)').addEventListener('change', function (m) { if (m.matches) setOpen(false); });
})();
