(function () {
	'use strict';

	var toggles = document.querySelectorAll('[data-ae-dropdown-toggle]');

	function closeMenu(menu, toggle) {
		menu.classList.remove('show');
		if (toggle) {
			toggle.setAttribute('aria-expanded', 'false');
		}
	}

	function closeAll(exceptMenu, exceptToggle) {
		toggles.forEach(function (otherToggle) {
			var otherMenu = document.getElementById(otherToggle.getAttribute('aria-controls'));
			if (otherMenu && otherMenu !== exceptMenu) {
				closeMenu(otherMenu, otherToggle);
			}
		});
		if (exceptMenu) {
			exceptMenu.classList.remove('show');
		}
		if (exceptToggle) {
			exceptToggle.setAttribute('aria-expanded', 'false');
		}
	}

	toggles.forEach(function (toggle) {
		var menu = document.getElementById(toggle.getAttribute('aria-controls'));
		if (!menu) {
			return;
		}
		toggle.addEventListener('click', function (event) {
			event.preventDefault();
			var willOpen = !menu.classList.contains('show');
			closeAll(menu, toggle);
			if (willOpen) {
				menu.classList.add('show');
				toggle.setAttribute('aria-expanded', 'true');
			}
		});
	});

	document.addEventListener('click', function (event) {
		if (!event.target.closest('.ae-user-menu')) {
			closeAll();
		}
	});

	document.addEventListener('keydown', function (event) {
		if (event.key === 'Escape') {
			closeAll();
		}
	});
})();
