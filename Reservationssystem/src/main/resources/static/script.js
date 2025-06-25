function setInputsDisabled(roomId, disabled) {
    document.getElementById('dateStart' + roomId).disabled = disabled;
    document.getElementById('timeStart' + roomId).disabled = disabled;
    document.getElementById('timeEnd' + roomId).disabled = disabled;
    document.getElementById('description' + roomId).disabled = disabled;
    document.getElementById('participants' + roomId).disabled = disabled;
}

function isPublicKey(key) {
    return key.startsWith("MIIB");
}

function updateReserveButtons() {
    const keyInput = document.getElementById('keyBox').value.trim();
    document.querySelectorAll('.button-row button:last-child').forEach(btn => {
        btn.disabled = !!keyInput;
    });
    document.querySelectorAll('.room-card').forEach(card => {
        const roomId = card.getAttribute('data-room');
        if (!keyInput) {
            setInputsDisabled(roomId, false);
        } else if (isPublicKey(keyInput)) {
            setInputsDisabled(roomId, true);
        } else {
            setInputsDisabled(roomId, true);
        }
    });
}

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

                        if (editBtn) {
                            if (typeof editBtn._editMode === "undefined") editBtn._editMode = false;
                            editBtn.onclick = async function (e) {
                                e.stopPropagation();
                                const keyInput = document.getElementById('keyBox').value.trim();
                                if (!keyInput || isPublicKey(keyInput)) return;

                                if (!editBtn._editMode) {
                                    setInputsDisabled(roomId, false);
                                    editBtn.textContent = "Save";
                                    editBtn._editMode = true;
                                } else {
                                    await editReservation(roomId, editBtn);
                                }
                            };
                        }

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
                                    const keyInput = document.getElementById('keyBox').value.trim();
                                    if (!keyInput) {
                                        alert('Please enter your key!');
                                        return;
                                    }
                                    const eventId = info.event.id;
                                    console.log(eventId);
                                    if (!eventId) {
                                        alert('No reservation ID found for this event.');
                                        return;
                                    }

                                    let publicKey = keyInput;
                                    const isPrivate = !isPublicKey(keyInput);
                                    if (!isPublicKey(keyInput)) {
                                        const pubKeyResp = await fetch('/api/key/calculate', {
                                            method: 'POST',
                                            headers: { 'Content-Type': 'application/json' },
                                            body: keyInput
                                        });
                                        if (!pubKeyResp.ok) {
                                            alert('Invalid key.');
                                            return;
                                        }
                                        publicKey = await pubKeyResp.text();
                                    }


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

                                    if (editBtn) editBtn.disabled = !isPrivate;
                                    if (deleteBtn) deleteBtn.disabled = !isPrivate;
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
    document.getElementById('keyBox').addEventListener('input', updateReserveButtons);
    updateReserveButtons();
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
        window.currentReservationId = data.id;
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
            const start = r.reservationRoomTime.startTime;
            const end = r.reservationRoomTime.endTime;
            const date = r.reservationRoomTime.reservationDate;

            const match = allRes.find(ar => {
                    const arDate = ar.reservation.reservationRoomTime.reservationDate;
                    const arStart = ar.reservation.reservationRoomTime.startTime;
                    const arEnd = ar.reservation.reservationRoomTime.endTime;
                    return (
                        String(ar.reservation.roomNumber) === String(roomId) &&
                        arDate === date &&
                        arStart === start &&
                        arEnd === end
                    );
            });
            console.log(r, match);

            return {
                id: match && match.id !=null ? match.id : r.id,
                title: 'Reserved',
                start: `${date}T${start}`,
                end: `${date}T${end}`
            };
        });
    }
    return reservations.map(r => ({
        id: r.id,
        title: 'Reserved',
        start: `${r.reservationRoomTime.reservationDate}T${r.reservationRoomTime.startTime}`,
        end: `${r.reservationRoomTime.reservationDate}T${r.reservationRoomTime.endTime}`
    }));
}


async function editReservation(roomId, editBtn) {
    const id = window.currentReservationId;
    const privateKey = document.getElementById('keyBox').value.trim();
    const reservation = {
        roomNumber: roomId,
        reservationRoomTime: {
            reservationDate: document.getElementById('dateStart' + roomId).value,
            startTime: document.getElementById('timeStart' + roomId).value,
            endTime: document.getElementById('timeEnd' + roomId).value
        },
        note: document.getElementById('description' + roomId).value,
        participantList: document.getElementById('participants' + roomId).value
    };
    const response = await fetch(`/api/reservation/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ reservationPlain: reservation, key: privateKey })
    });
    if (response.ok) {
        const data = await response.json();
        if (data.id) window.currentReservationId = data.id;
        if (data.privateKey && data.publicKey) {
            document.getElementById('keyBox').value = data.privateKey;
        }
        alert('Edit succeded!');
        setInputsDisabled(roomId, true);
        if (editBtn) {
            editBtn.textContent = "Edit";
            editBtn._editMode = false;
        }
    } else {
        const errorMsg = await response.text();
        alert('Edit failed:\n' + errorMsg);
    }
    await loadReservationsForRoom(roomId);
}

async function deleteReservation(roomId) {
    const id = window.currentReservationId;
    const privateKey = document.getElementById('keyBox').value.trim();
    const response = await fetch(`/api/reservation/${id}`, {
        method: 'DELETE',
        headers: { 'Content-Type': 'application/json' },
        body: privateKey
    });
    if (response.ok) {
        alert('Reservation got successfully deleted!');
        await loadReservationsForRoom(roomId);
        setupRoomCardListeners();
    } else {
        const errorMsg = await response.text();
        alert('Deletion failed:\n' + errorMsg);
    }
    /*await loadReservationsForRoom(roomId);*/
}






