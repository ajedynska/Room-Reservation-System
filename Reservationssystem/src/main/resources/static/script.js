function setupRoomCardListeners() {
    const cards = document.querySelectorAll(".room-card");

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

                        const editBtn = document.getElementById('edit' + roomId);
                        const deleteBtn = document.getElementById('delete' + roomId);
                        loadReservationsForRoom(roomId).then(events => {
                            const calendar = new FullCalendar.Calendar(calendarEl, {
                                initialView: 'timeGridWeek',
                                height: 300,
                                events: events,
                                headerToolbar: {
                                    left: 'title',
                                    center: '',
                                    right: 'prev,next'
                                },
                                eventClick: async function(info) {
                                    const privateKey = document.getElementById('keyBox').value.trim();
                                    if (!privateKey) {
                                        alert('Please enter your private key!');
                                        return;
                                    }
                                    const eventId = info.event.id;
                                    console.log(eventId);
                                    if (!eventId) {
                                        alert('No reservation ID found for this event.');
                                        return;
                                    }

                                    const pubKeyResp = await fetch('/api/key/calculate', {
                                        method: 'POST',
                                        headers: { 'Content-Type': 'application/json' },
                                        body: privateKey
                                    });
                                    if (!pubKeyResp.ok) {
                                        alert('Invalid private key.');
                                        return;
                                    }
                                    const publicKey = await pubKeyResp.text();

                                    // Reservierung holen
                                    const resResp = await fetch(`/api/reservation/get/${eventId}`, {
                                        method: 'POST',
                                        headers: { 'Content-Type': 'application/json' },
                                        body: publicKey
                                    });
                                    if (!resResp.ok) {
                                        alert('No rights or no reservation found.');
                                        return;
                                    }
                                    const data = await resResp.json();

                                    // Felder befüllen
                                    document.getElementById('dateStart' + roomId).value = data.reservationRoomTime.reservationDate;
                                    document.getElementById('timeStart' + roomId).value = data.reservationRoomTime.startTime.slice(0, 5);
                                    document.getElementById('timeEnd' + roomId).value = data.reservationRoomTime.endTime.slice(0, 5);
                                    document.getElementById('description' + roomId).value = data.note;
                                    document.getElementById('participants' + roomId).value = data.participantList;

                                    if (editBtn) editBtn.disabled = false;
                                    if (deleteBtn) deleteBtn.disabled = false;
                                    window.currentReservationId = eventId;
                                }
                            });
                            calendar.render();
                        });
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
    const timeStart = padTime(document.getElementById('timeStart' + roomId)?.value);
    const timeEnd = padTime(document.getElementById('timeEnd' + roomId)?.value);
    const description = document.getElementById('description' + roomId)?.value;
    const participants = document.getElementById('participants' + roomId)?.value;

    if (!date || !timeStart || !timeEnd || !description || !participants) {
        alert('Please fill in all the fields!');
        return;
    }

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
        const data = await response.json();
        const keyText =
            "Private Key:\n" + data.privateKey + "\n\n" +
            "Public Key:\n" + data.publicKey + "\n";
        const blob = new Blob([keyText], { type: "text/plain" });
        const url = URL.createObjectURL(blob);

        const a = document.createElement("a");
        a.href = url;
        a.download = `reservation-keys-${reservation.roomNumber}.txt`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
        alert('Reservation successful!\n' + 'Private key and public have been downloaded.');
        await loadReservationsForRoom(roomId);
        setupRoomCardListeners();
    } else {
        const errorMsg = await response.text();
        alert('Reservation failed\n' + errorMsg);
    }
}

async function loadReservationsForRoom(roomId) {
    const response = await fetch(`/api/room/${roomId}`);
    if (!response.ok) return [];
    const reservations = await response.json();

    const privateKey = document.getElementById('keyBox').value.trim();
    let allRes = [];
    if (privateKey) {
        const pubKeyResp = await fetch('/api/key/calculate', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: privateKey
        });
        if (pubKeyResp.ok) {
            const publicKey = await pubKeyResp.text();
            const allResResp = await fetch('/api/reservation/get/all', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: publicKey
            });
            if (allResResp.ok) {
                allRes = await allResResp.json();
            }
        }

        return reservations.map(r => {
            const start = padTime(r.startTime);
            const end = padTime(r.endTime);
            const date = r.reservationDate;

            const match = allRes.find(ar => {
                    const arDate = ar.reservation.reservationRoomTime.reservationDate;
                    const arStart = padTime(ar.reservation.reservationRoomTime.startTime);
                    const arEnd = padTime(ar.reservation.reservationRoomTime.endTime);
                    return (
                        String(ar.reservation.roomNumber) === String(roomId) &&
                        arDate === date &&
                        arStart === start &&
                        arEnd === end
                    );
            });

            return {
                id: match && match.id !=null ? match.id : undefined,
                title: 'Reserved',
                start: `${r.reservationDate}T${r.startTime}`,
                end: `${r.reservationDate}T${r.endTime}`
            };
        });
    }
    return reservations.map(r => ({
        id: r.id,
        title: 'Reserved',
        start: `${r.reservationDate}T${r.startTime}`,
        end: `${r.reservationDate}T${r.endTime}`
    }));
}


async function editReservation(roomId) {
    const id = window.currentReservationId;
    const privateKey = document.getElementById('keyBox').value.trim();
    const reservation = {
        roomNumber: roomId,
        reservationRoomTime: {
            reservationDate: document.getElementById('dateStart' + roomId).value,
            startTime: padTime(document.getElementById('timeStart' + roomId).value),
            endTime: padTime(document.getElementById('timeEnd' + roomId).value)
        },
        note: document.getElementById('description' + roomId).value,
        participantList: document.getElementById('participants' + roomId).value
    };
    await fetch(`/api/reservation/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ reservationPlain: reservation, key: privateKey })
    });
    await loadReservationsForRoom(roomId);
}

async function deleteReservation(roomId) {
    const id = window.currentReservationId;
    const privateKey = document.getElementById('keyBox').value.trim();
    await fetch(`/api/reservation/${id}`, {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' },
        body: privateKey
    });
    await loadReservationsForRoom(roomId);
}

function padTime(t) {
    if (!t) return "";
    if (t.length === 5) return t + ":00";
    if (t.length === 8) return t;
    const parts = t.split(":");
    if (parts.length === 2) return t + ":00";
    return t;
    }




