document.addEventListener('DOMContentLoaded', function () {
	let maxDate = new Date();
	maxDate.setMonth(maxDate.getMonth() + 1);

	flatpickr('#reservationDateTime', {
		locale: 'ja',
		enableTime: true,
		dateFormat: "Y-m-d H:i",
		minDate: 'today',
		maxDate: maxDate,
		time_24hr: true
	});
});
