// Progressive enhancement for Seal & Nova components. Plain script, no dependencies.
// - [data-nv-nav-toggle]  toggles the sidebar navigation on small screens (Escape closes it)
// - [data-nv-dismiss]     removes the enclosing .nv-alert
(function () {
  function init(root) {
    root.querySelectorAll('[data-nv-nav-toggle]').forEach(function (btn) {
      var sidebar = btn.closest('.nv-sidebar');
      if (!sidebar || btn.dataset.nvBound) return;
      btn.dataset.nvBound = '1';
      function setOpen(open) {
        sidebar.classList.toggle('is-open', open);
        btn.setAttribute('aria-expanded', open ? 'true' : 'false');
      }
      btn.addEventListener('click', function () { setOpen(!sidebar.classList.contains('is-open')); });
      document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && sidebar.classList.contains('is-open')) { setOpen(false); btn.focus(); }
      });
    });
    root.addEventListener('click', function (e) {
      var close = e.target.closest && e.target.closest('[data-nv-dismiss]');
      if (!close) return;
      var alert = close.closest('.nv-alert');
      if (alert) alert.remove();
    });
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', function () { init(document); });
  else init(document);
  window.NovaUI = { init: init };
})();
