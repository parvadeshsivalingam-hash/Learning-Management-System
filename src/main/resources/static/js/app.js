// Small progressive enhancements for CampusLearn.
document.addEventListener('DOMContentLoaded', function () {
    // Auto-dismiss success alerts after a short delay.
    document.querySelectorAll('.alert-auto-dismiss').forEach(function (alert) {
        window.setTimeout(function () {
            if (window.bootstrap && bootstrap.Alert) {
                bootstrap.Alert.getOrCreateInstance(alert).close();
            }
        }, 6000);
    });

    // Confirm irreversible actions.
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // Quiz countdown timer.
    var timer = document.getElementById('quiz-timer');
    if (timer) {
        var remaining = parseInt(timer.dataset.remaining || '0', 10);
        var tick = function () {
            if (remaining <= 0) {
                timer.textContent = 'Time is up';
                timer.classList.remove('bg-navy');
                timer.classList.add('bg-danger');
                return;
            }
            var minutes = Math.floor(remaining / 60);
            var seconds = remaining % 60;
            timer.textContent = minutes + ':' + (seconds < 10 ? '0' : '') + seconds;
            remaining -= 1;
            window.setTimeout(tick, 1000);
        };
        tick();
    }
});
