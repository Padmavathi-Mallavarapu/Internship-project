// Online Job Portal - small UI helpers
document.addEventListener('DOMContentLoaded', function () {

    // 1. Success alerts disappear automatically after 5 seconds
    document.querySelectorAll('.alert.auto-dismiss').forEach(function (alertBox) {
        setTimeout(function () {
            if (window.bootstrap && bootstrap.Alert) {
                bootstrap.Alert.getOrCreateInstance(alertBox).close();
            } else {
                alertBox.style.display = 'none';
            }
        }, 5000);
    });

    // 2. Resume upload: check the file size in the browser before submitting
    document.querySelectorAll('input[type="file"][data-max-mb]').forEach(function (input) {
        input.addEventListener('change', function () {
            var maxBytes = parseFloat(input.getAttribute('data-max-mb')) * 1024 * 1024;
            if (input.files.length > 0 && input.files[0].size > maxBytes) {
                alert('The selected file is too large. Maximum allowed size is ' +
                      input.getAttribute('data-max-mb') + ' MB.');
                input.value = '';
            }
        });
    });

    // 3. The "last date to apply" picker should not allow past dates
    var lastDate = document.getElementById('lastDate');
    if (lastDate) {
        var today = new Date();
        var month = String(today.getMonth() + 1).padStart(2, '0');
        var day = String(today.getDate()).padStart(2, '0');
        lastDate.setAttribute('min', today.getFullYear() + '-' + month + '-' + day);
    }
});
