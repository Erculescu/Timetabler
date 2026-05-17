import React, { useState, useEffect } from 'react';
import api from '../api/axios';

const ProfessorDashboard = () => {
    const [requests, setRequests] = useState([]);
    const [incomingSwaps, setIncomingSwaps] = useState([]);
    const [loading, setLoading] = useState(true);

    // Metadata state
    const [disciplines, setDisciplines] = useState([]);
    const [series, setSeries] = useState([]);
    const [groups, setGroups] = useState([]);

    // State for Swap Modal
    const [selectedRequest, setSelectedRequest] = useState(null);
    const [targetSlotId, setTargetSlotId] = useState('');
    const [isModalOpen, setIsModalOpen] = useState(false);

    // Swap / Needed State
    const [rooms, setRooms] = useState([]);
    const [availableRooms, setAvailableRooms] = useState([]);
    const [selectedRoom, setSelectedRoom] = useState('');
    const [selectedSlot, setSelectedSlot] = useState(''); // Used if needed for swap

    // Global Availability State
    const [approvedRequests, setApprovedRequests] = useState([]);
    const [fulfillmentPercentage, setFulfillmentPercentage] = useState(null);

    // Constraints State
    const [constraints, setConstraints] = useState({
        onlyMorning: false,
        consecutiveCourses: false,
        maxDays: '',
        blockedDay: '',
        unwantedSlots: []
    });
    const [isSavingConstraints, setIsSavingConstraints] = useState(false);

    useEffect(() => {
        api.get('/professor/rooms').then(res => setRooms(res.data)).catch(err => console.error(err));
    }, []);

    const days = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday'];
    const slots = [1, 2, 3, 4, 5, 6, 7]; // 1=8:00, etc.

    const handleApproveRequest = async (id) => {
        try {
            await api.post(`/professor/requests/${id}/approve`);
            setRequests(requests.map(r => r.id === id ? { ...r, status: 'APPROVED' } : r));
            // Update approved list for overlaps
            const updatedApproved = await api.get('/professor/requests/approved');
            setApprovedRequests(updatedApproved.data);
        } catch (err) {
            console.error("Failed to approve request", err);
            alert("Aprobarea a eșuat. Vă rugăm să încercați din nou.");
        }
    }

    useEffect(() => {
        const fetchData = async () => {
            try {
                const [reqRes, swapRes, discRes, seriesRes, groupsRes, approvedRes, constraintsRes, suggestRes] = await Promise.all([
                    api.get('/professor/requests'),
                    api.get('/professor/swaps/incoming'),
                    api.get('/secretary/disciplines'),
                    api.get('/secretary/series'),
                    api.get('/secretary/groups'),
                    api.get('/professor/requests/approved'),
                    api.get('/professor/constraints'),
                    api.get('/professor/suggest-timetable').catch(() => ({ data: null }))
                ]);
                setRequests(reqRes.data);
                setIncomingSwaps(swapRes.data);
                setDisciplines(discRes.data);
                setSeries(seriesRes.data);
                setGroups(groupsRes.data);
                setApprovedRequests(approvedRes.data);
                if (constraintsRes.data) {
                    setConstraints({
                        ...constraintsRes.data,
                        maxDays: constraintsRes.data.maxDays || '',
                        blockedDay: constraintsRes.data.blockedDay || '',
                        unwantedSlots: constraintsRes.data.unwantedSlots || []
                    });
                }
                if (suggestRes.data && suggestRes.data.totalConstraints > 0) {
                    setFulfillmentPercentage(suggestRes.data.fulfillmentPercentage);
                }
            } catch (err) {
                console.error("Failed to fetch data", err);
            } finally {
                setLoading(false);
            }
        }

        fetchData();
    }, []);

    const getDisciplineName = (id) => {
        const d = disciplines.find(d => d.id === id);
        return d ? d.denumire : `Unknown Discipline (${id})`;
    };

    const getTargetName = (id) => {
        const s = series.find(s => s.id === id);
        if (s) return `Series: ${s.nume}`;
        const g = groups.find(g => g.id === id);
        if (g) return `Group: ${g.nume}`;
        return `Unknown Target (${id})`;
    };

    const handleAcceptSwap = async (id) => {
        try {
            await api.post(`/professor/swaps/${id}/accept`);
            setIncomingSwaps(incomingSwaps.map(s => s.id === id ? { ...s, statusSwap: 'ACCEPTED_BY_PEER' } : s));
        } catch (err) {
            console.error("Failed to accept swap", err);
        }
    }



    const handleRejectRequest = async (id) => {
        try {
            await api.post(`/professor/requests/${id}/reject`);
            setRequests(requests.map(r => r.id === id ? { ...r, status: 'REJECTED' } : r));
        } catch (err) {
            console.error("Failed to reject request", err);
        }
    }

    const openSwapModal = (req) => {
        setSelectedRequest(req);
        // Filter rooms based on the request type (same logic as schedule)
        const isSeries = req.tip === 'SERIES';
        const filtered = rooms.filter(r => {
            if (isSeries) {
                return r.cursSeminar === true;
            } else {
                return r.echipare === 'LABORATOR';
            }
        });
        setAvailableRooms(filtered);
        setSelectedRoom('');
        setTargetSlotId('');
        setIsModalOpen(true);
    };

    const handleCreateSwap = async (targetRequestId) => {
        if (!confirm("Sigur doriți să trimiteți o cerere de schimb?")) {
            return;
        }
        try {
            await api.post(`/professor/swaps?fromId=${selectedRequest.id}&toId=${targetRequestId}`);
            alert("Cererea de schimb a fost trimisă cu succes!");
            setIsModalOpen(false);
        } catch (err) {
            console.error("Failed to create swap", err);
            alert("Nu s-a putut crea cererea de schimb");
        }
    };

    const isSlotOccupied = (room, slotId) => {
        return approvedRequests.find(r => r.idSala === parseInt(room) && r.timeslot === slotId);
    }

    const handleSaveConstraints = async () => {
        setIsSavingConstraints(true);
        try {
            await api.post('/professor/constraints', {
                ...constraints,
                maxDays: constraints.maxDays === '' ? null : parseInt(constraints.maxDays)
            });
            alert("Preferințele au fost salvate cu succes!");
        } catch (err) {
            console.error("Failed to save constraints", err);
            alert("Eroare la salvarea preferințelor.");
        } finally {
            setIsSavingConstraints(false);
        }
    };



    if (loading) return <div>Loading...</div>;



    return (
        <div className="min-h-screen bg-gray-50 font-sans">
            <header className="bg-secondary text-primary p-6 text-center text-3xl font-bold shadow-md">
                Platforma Digitală de Planificare a Utilizării Sălilor de Curs: Panou Profesor
            </header>
            <section className="container mx-auto p-6">

                {/* Preferinte Orar */}
                <div className="bg-white shadow-lg rounded-xl p-8 mb-8 border border-gray-100">
                    <h2 className="text-2xl font-bold mb-6 text-gray-800 border-b pb-2">Preferințe Orar</h2>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        <div className="flex flex-col gap-4">
                            <label className="flex items-center space-x-3">
                                <input type="checkbox" checked={constraints.onlyMorning} onChange={e => setConstraints({ ...constraints, onlyMorning: e.target.checked })} className="form-checkbox h-5 w-5 text-indigo-600 rounded" />
                                <span className="text-gray-700 font-medium">Doar de dimineață (max. 14:00)</span>
                            </label>

                            <label className="flex items-center space-x-3">
                                <input type="checkbox" checked={constraints.consecutiveCourses} onChange={e => setConstraints({ ...constraints, consecutiveCourses: e.target.checked })} className="form-checkbox h-5 w-5 text-indigo-600 rounded" />
                                <span className="text-gray-700 font-medium">Cursuri consecutive (fără ferestre)</span>
                            </label>
                        </div>

                        <div className="flex flex-col gap-4">
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">Număr maxim de zile pe săptămână</label>
                                <input type="number" min="1" max="5" value={constraints.maxDays} onChange={e => setConstraints({ ...constraints, maxDays: e.target.value })} className="border border-gray-300 rounded-md p-2 w-full focus:ring-indigo-500 focus:border-indigo-500" placeholder="Ex: 2" />
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">Zi liberă dorită (Fără cursuri)</label>
                                <select value={constraints.blockedDay} onChange={e => setConstraints({ ...constraints, blockedDay: e.target.value })} className="border border-gray-300 rounded-md p-2 w-full focus:ring-indigo-500 focus:border-indigo-500">
                                    <option value="">-- Nicio preferință --</option>
                                    <option value="Monday">Luni</option>
                                    <option value="Tuesday">Marți</option>
                                    <option value="Wednesday">Miercuri</option>
                                    <option value="Thursday">Joi</option>
                                    <option value="Friday">Vineri</option>
                                </select>
                            </div>
                        </div>
                    </div>

                    <div className="mt-8">
                        <h3 className="text-lg font-semibold text-gray-800 mb-4 border-b pb-2">Selectați intervalele nedorite (Click pentru a bloca)</h3>
                        <div className="overflow-x-auto">
                            <div className="grid grid-cols-6 gap-2 text-xs min-w-[600px]">
                                <div className="font-bold flex items-center justify-center p-2 bg-gray-100 rounded">Interval</div>
                                <div className="font-bold text-center p-2 bg-gray-100 rounded">Luni</div>
                                <div className="font-bold text-center p-2 bg-gray-100 rounded">Marți</div>
                                <div className="font-bold text-center p-2 bg-gray-100 rounded">Miercuri</div>
                                <div className="font-bold text-center p-2 bg-gray-100 rounded">Joi</div>
                                <div className="font-bold text-center p-2 bg-gray-100 rounded">Vineri</div>

                                {slots.map(slot => (
                                    <React.Fragment key={`slot-row-${slot}`}>
                                        <div className="flex items-center justify-center bg-gray-100 font-bold p-2 rounded">
                                            Slot {slot}
                                        </div>
                                        {days.map((day, dayIdx) => {
                                            const slotId = parseInt(`${dayIdx + 1}${slot}`);
                                            const isUnwanted = constraints.unwantedSlots.includes(slotId);

                                            return (
                                                <button
                                                    key={slotId}
                                                    onClick={() => {
                                                        const newUnwanted = isUnwanted
                                                            ? constraints.unwantedSlots.filter(id => id !== slotId)
                                                            : [...constraints.unwantedSlots, slotId];
                                                        setConstraints({ ...constraints, unwantedSlots: newUnwanted });
                                                    }}
                                                    className={`rounded border p-2 text-center h-12 flex flex-col items-center justify-center transition-colors
                                                        ${isUnwanted ? 'bg-red-100 border-red-500 text-red-700 hover:bg-red-200' : 'bg-white border-gray-300 hover:bg-gray-50 text-gray-600'}`}
                                                    title={isUnwanted ? "Deblochează Interval" : "Marchează ca Nedorit"}
                                                >
                                                    {isUnwanted ? 'Indisponibil' : 'Disponibil'}
                                                </button>
                                            );
                                        })}
                                    </React.Fragment>
                                ))}
                            </div>
                        </div>
                    </div>

                    <div className="mt-6 flex justify-end">
                        <button onClick={handleSaveConstraints} disabled={isSavingConstraints} className="bg-indigo-600 text-white font-bold py-2 px-6 rounded hover:bg-indigo-700 transition">
                            {isSavingConstraints ? 'Se salvează...' : 'Salvează Preferințele'}
                        </button>
                    </div>
                </div>



                <div className="bg-white shadow-lg rounded-xl p-8 mb-8 border border-gray-100">
                    <div className="flex justify-between items-center border-b pb-2 mb-6">
                        <h2 className="text-2xl font-bold text-gray-800">Cursurile Mele Atribuite</h2>
                        {fulfillmentPercentage !== null && (
                            <span className="text-lg font-semibold text-indigo-700 bg-indigo-50 px-4 py-1.5 rounded-full border border-indigo-200">
                                Restricții respectate: {fulfillmentPercentage}%
                            </span>
                        )}
                    </div>
                    {requests.length === 0 ? (
                        <p className="text-gray-500">Nu s-au găsit cursuri atribuite.</p>
                    ) : (
                        <div className="overflow-x-auto">
                            <table className="min-w-full leading-normal">
                                <thead>
                                    <tr>
                                        <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Disciplină</th>
                                        <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Grup/Serie Țintă</th>
                                        <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Status</th>
                                        <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Program</th>
                                        <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Acțiuni</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {requests.map(req => (
                                        <tr key={req.id}>
                                            <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">
                                                {getDisciplineName(req.idDisciplina)}
                                                <div className="text-xs text-gray-500">{req.tip}</div>
                                            </td>
                                            <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">
                                                {getTargetName(req.idSerieGrupa)}
                                            </td>
                                            <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">
                                                <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${req.status === 'APPROVED' ? 'bg-green-100 text-green-800' : req.status === 'REJECTED' ? 'bg-red-100 text-red-800' : 'bg-yellow-100 text-yellow-800'}`}>
                                                    {req.status || 'PENDING'}
                                                </span>
                                            </td>
                                            <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">
                                                {req.status === 'APPROVED' && req.timeslot ? (
                                                    <span className="text-xs">
                                                        {days[parseInt(req.timeslot.charAt(0)) - 1]} Slot {req.timeslot.charAt(1)} <br />
                                                        Sala: {rooms.find(r => r.id == req.idSala)?.nume || req.idSala}
                                                    </span>
                                                ) : '-'}
                                            </td>
                                            <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm space-x-2">
                                                {req.status === 'PENDING' && (
                                                    <>
                                                        <button
                                                            onClick={() => handleApproveRequest(req.id)}
                                                            className="btn bg-green-600 text-white hover:bg-green-700"
                                                            title="Aprobă cu orarul sugerat de secretariat">
                                                            Aprobă
                                                        </button>
                                                        <button
                                                            onClick={() => handleRejectRequest(req.id)}
                                                            className="btn btn-danger">
                                                            Respinge
                                                        </button>
                                                    </>
                                                )}
                                                <button
                                                    onClick={() => openSwapModal(req)}
                                                    className="btn btn-primary">
                                                    Cere Schimb
                                                </button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>

                <div className="bg-white shadow-lg rounded-xl p-8 border border-gray-100">
                    <h2 className="text-2xl font-bold mb-6 text-gray-800 border-b pb-2">Cereri de Schimb Primite</h2>
                    {incomingSwaps.length === 0 ? (
                        <p className="text-gray-500">Nu există cereri primite.</p>
                    ) : (
                        <ul>
                            {incomingSwaps.map(req => (
                                <li key={req.id} className="border-b py-2 flex justify-between items-center">
                                    <span>Cerere Schimb #{req.id} de la {req.fromSolicitare?.cadruDidactic?.nume || 'Necunoscut'} (Status: {req.statusSwap})</span>
                                    {req.statusSwap === 'PENDING' && (
                                        <button
                                            onClick={() => handleAcceptSwap(req.id)}
                                            className="btn btn-primary text-sm py-2 px-4"
                                        >
                                            Acceptă
                                        </button>
                                    )}
                                </li>
                            ))}
                        </ul>
                    )}
                </div>



                {/* Modal for Creating Swap */}
                {isModalOpen && (
                    <div className="fixed inset-0 z-50 overflow-y-auto bg-gray-600 bg-opacity-50">
                        <div className="relative top-20 mx-auto w-full max-w-4xl rounded-md border bg-white p-5 shadow-lg">
                            <div className="mt-3 text-center">
                                <h3 className="text-lg leading-6 font-medium text-gray-900">Cere Schimb pentru {getDisciplineName(selectedRequest?.idDisciplina)}</h3>
                                <div className="mt-2 px-7 py-3">
                                    <div className="mb-4 text-left">
                                        <label className="block text-sm font-medium text-gray-700">Selectează Sala pentru a găsi Partener de Schimb</label>
                                        <select
                                            value={selectedRoom}
                                            onChange={(e) => setSelectedRoom(e.target.value)}
                                            className="mt-1 block w-full rounded-md border-gray-300 py-2 pl-3 pr-10 text-base focus:outline-none sm:text-sm"
                                        >
                                            <option value="">-- Alege Sala --</option>
                                            {availableRooms.map(r => (
                                                <option key={r.id} value={r.id}>{r.nume} (Cap: {r.scaune})</option>
                                            ))}
                                        </select>
                                    </div>

                                    {selectedRoom && (
                                        <div className="mb-4 text-left">
                                            <label className="mb-2 block text-sm font-medium text-gray-700">Selectează Interval Ocupat pentru Schimb</label>
                                            <div className="grid grid-cols-6 gap-2 text-xs">
                                                <div className="font-bold"></div>
                                                {days.map(d => <div key={d} className="font-bold text-center">{d}</div>)}

                                                {slots.map(slot => (
                                                    <>
                                                        <div key={`label-${slot}`} className="flex items-center justify-center bg-gray-100 font-bold text-center">
                                                            Slot {slot}
                                                        </div>
                                                        {days.map((day, dayIdx) => {
                                                            const slotId = `${dayIdx + 1}${slot}`;
                                                            const occupiedBy = isSlotOccupied(selectedRoom, slotId);
                                                            const isMyRequest = occupiedBy && occupiedBy.id === selectedRequest.id;
                                                            // We want to highlight occupied slots that are NOT mine as "Swappable"
                                                            // Empty slots are just empty (can't swap with empty)
                                                            // My slots are mine.

                                                            return (
                                                                <button
                                                                    key={slotId}
                                                                    onClick={() => occupiedBy && !isMyRequest && handleCreateSwap(occupiedBy.id)}
                                                                    disabled={!occupiedBy || isMyRequest}
                                                                    className={`rounded border p-2 text-center h-12 flex flex-col items-center justify-center
                                                                        ${isMyRequest ? 'bg-green-100 border-green-500' :
                                                                            occupiedBy ? 'bg-gray-200 hover:bg-yellow-100 cursor-pointer border-gray-400' : 'bg-white text-gray-300'}`}
                                                                    title={occupiedBy ? (isMyRequest ? "Slotul Tău" : "Cere Schimb") : "Gol"}
                                                                >
                                                                    {slotId}
                                                                    {occupiedBy && !isMyRequest && <span className="text-[9px] text-blue-600 font-bold">SCHIMB</span>}
                                                                    {isMyRequest && <span className="text-[9px]">AL TĂU</span>}
                                                                </button>
                                                            );
                                                        })}
                                                    </>
                                                ))}
                                            </div>
                                        </div>
                                    )}
                                </div>
                                <div className="items-center px-4 py-3">
                                    <button
                                        onClick={() => setIsModalOpen(false)}
                                        className="mt-3 px-4 py-2 bg-gray-300 text-gray-700 text-base font-medium rounded-md w-full shadow-sm hover:bg-gray-400 focus:outline-none"
                                    >
                                        Anulează
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                )}
            </section>
        </div>
    )
}
export default ProfessorDashboard;
