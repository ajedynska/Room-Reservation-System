function setupRoomCardListeners() {
    const cards = document.querySelectorAll(".room-card");
    const rooms = [
        {
            id: '101', reservations: [
                { title: 'Reserved', start: '2025-06-18T09:00:00', end: '2025-06-18T11:30:00' }
            ]
        },
        {
            id: '202', reservations: [
                { title: 'Reserved', start: '2025-06-16T13:00:00', end: '2025-06-16T15:00:00' }
            ]
        },
        {
            id: '303', reservations: [
                { title: 'Reserved', start: '2025-06-16T13:00:00', end: '2025-06-16T15:00:00' }
            ]
        }
    ];

    cards.forEach(card => {
        const header = card.querySelector('.card-header');
        if (!header) return;

        header.removeEventListener("click", header._clickHandler);

        const toggleFn = () => {
            const isActive = card.classList.contains("active");
            cards.forEach(c => c.classList.remove("active"));
            if (!isActive) {
                card.classList.add("active");

                setTimeout(() => {
                    const roomId = card.getAttribute('data-room');
                    const calendarEl = card.querySelector('.calendar-container');
                    if (calendarEl) {
                        calendarEl.innerHTML = "";
                        const room = rooms.find(r => r.id === roomId);
                        if (room) {
                            const calendar = new FullCalendar.Calendar(calendarEl, {
                                initialView: 'timeGridWeek',
                                height: 300,
                                events: room.reservations,
                                headerToolbar: {
                                    left: 'title',
                                    center: '',
                                    right: 'prev,next'
                                }
                            });
                            calendar.render();
                        }
                    }
                }, 400); /*ms*/
            }
        };
        header._clickHandler = toggleFn;
        header.addEventListener("click", toggleFn);

        const inputs = card.querySelectorAll("input, button");
        inputs.forEach(input => {
            input.addEventListener("click", e => e.stopPropagation());
        });
    });
}

document.addEventListener("DOMContentLoaded", function () {
    setupRoomCardListeners();
});

function sortRooms() {
    const sortBy = document.getElementById("sort").value;
    const container = document.getElementById("roomGrid");
    const cards = Array.from(container.querySelectorAll(".room-card"));

    cards.sort((a, b) => {
        const aVal = a.dataset[sortBy];
        const bVal = b.dataset[sortBy];
        if (sortBy === "availability" || sortBy === "room") {
            return Number(aVal) - Number(bVal);
        } else {
            return aVal.localeCompare(bVal);
        }
    });

    container.innerHTML = "";
    cards.forEach(card => container.appendChild(card));

    setupRoomCardListeners();
}

async function createReservation(roomId) {
    const date = document.getElementById('dateStart' + roomId)?.value;
    const timeStart = document.getElementById('timeStart' + roomId)?.value;
    const timeEnd = document.getElementById('timeEnd' + roomId)?.value;
    const description = document.getElementById('description' + roomId)?.value;
    const participants = document.getElementById('participants' + roomId)?.value;

    const startDateTime = date && timeStart ? `${date}T${timeStart}` : null;
    const endDateTime = date && timeEnd ? `${date}T${timeEnd}` : null;

    const reservation = {
        roomNumber: roomId,
        reservationRoomTime: {
            reservationDate: date,
            startTime: timeStart,
            endTime: timeEnd
        },
        note: description,
        participantList: participants
    };

    const response = await fetch('/api/reservation/create', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(reservation)
    });

    if (response.ok) {
        alert('Reservation successful!');
    } else {
        alert('Reservation failed');
    }
}