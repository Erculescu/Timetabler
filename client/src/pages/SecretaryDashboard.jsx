import { useState, useEffect } from 'react';
import api from '../api/axios';

const SecretaryDashboard = () => {
    const [swaps, setSwaps] = useState([]);
    const [loading, setLoading] = useState(true);
    const [isGenerating, setIsGenerating] = useState(false);
    const [generateMessage, setGenerateMessage] = useState(null);

    const [requests, setRequests] = useState([]); // Provide a way to view requests if needed, or just keep swaps
    const [disciplines, setDisciplines] = useState([]);
    const [series, setSeries] = useState([]);
    const [groups, setGroups] = useState([]);
    const [professors, setProfessors] = useState([]);
    const [unfulfilledRequests, setUnfulfilledRequests] = useState([]);

    // Form State
    const [selectedDiscipline, setSelectedDiscipline] = useState('');
    const [targetType, setTargetType] = useState('SERIES'); // SERIES or GROUP
    const [selectedTarget, setSelectedTarget] = useState('');
    const [selectedProfessor, setSelectedProfessor] = useState('');
    const [submissionMessage, setSubmissionMessage] = useState('');

    useEffect(() => {
        const fetchData = async () => {
            try {
                const [swapsRes, discRes, seriesRes, groupsRes, profRes, unfulfilledRes] = await Promise.all([
                    api.get('/secretary/swaps'),
                    api.get('/secretary/disciplines'),
                    api.get('/secretary/series'),
                    api.get('/secretary/groups'),
                    api.get('/secretary/professors'),
                    api.get('/secretary/unfulfilled-requests')
                ]);
                setSwaps(swapsRes.data);
                setDisciplines(discRes.data);
                setSeries(seriesRes.data);
                setGroups(groupsRes.data);
                setProfessors(profRes.data);
                setUnfulfilledRequests(unfulfilledRes.data);
            } catch (err) {
                console.error("Failed to fetch data", err);
            } finally {
                setLoading(false);
            }
        }

        fetchData();
    }, []);

    const handleApprove = async (id) => {
        try {
            await api.post(`/secretary/swaps/${id}/approve`);
            setSwaps(swaps.map(s => s.id === id ? { ...s, statusSwap: 'APPROVED' } : s));
        } catch (err) {
            console.error("Failed to approve", err);
        }
    }

    const handleCreateRequest = async (e) => {
        e.preventDefault();
        setSubmissionMessage('');
        if (!selectedDiscipline || !selectedTarget) {
            setSubmissionMessage('Vă rugăm să completați toate câmpurile.');
            return;
        }

        const newRequest = {
            idDisciplina: parseInt(selectedDiscipline),
            idSerieGrupa: parseInt(selectedTarget),
            idCadruDidactic: selectedProfessor ? parseInt(selectedProfessor) : null,
            tip: targetType // Validation: "SERIES" or "GROUP"
        };

        try {
            await api.post('/secretary/requests', newRequest);
            setSubmissionMessage('Cererea a fost creată cu succes!');
            setSelectedDiscipline('');
            setSelectedTarget('');
        } catch (err) {
            console.error("Failed to create request", err);
            setSubmissionMessage('Nu s-a putut crea cererea.');
        }
    }

    const handleGenerateSuggestions = async () => {
        if (!confirm("Sigur doriți să generați orarul sugerat pentru toți profesorii? Această acțiune necesită ca toți profesorii să fi completat preferințele.")) return;
        setIsGenerating(true);
        setGenerateMessage(null);
        try {
            const res = await api.post('/secretary/generate-suggestions');
            setGenerateMessage({ type: 'success', text: res.data });
        } catch (err) {
            console.error("Failed to generate suggestions", err);
            setGenerateMessage({ type: 'error', text: err.response?.data || "Eroare la generarea orarului." });
        } finally {
            setIsGenerating(false);
        }
    }

    const formatTimeslot = (timeslot) => {
        if (!timeslot || timeslot.length < 2) return timeslot;
        const dayIdx = parseInt(timeslot.charAt(0));
        const slotIdx = parseInt(timeslot.charAt(1));
        
        const days = ["", "Luni", "Marți", "Miercuri", "Joi", "Vineri"];
        const dayName = days[dayIdx] || "Necunoscut";
        
        const startHour = 8 + (slotIdx - 1) * 2;
        const endHour = startHour + 2;
        
        const startStr = startHour.toString().padStart(2, '0') + ":00";
        const endStr = endHour.toString().padStart(2, '0') + ":00";
        
        return `${dayName} ${startStr} - ${endStr}`;
    };

    if (loading) return <div>Loading...</div>;

    return (
        <div className="min-h-screen bg-gray-50 font-sans">
            <header className="bg-secondary text-primary p-6 text-center text-3xl font-bold shadow-md">
                Platforma Digitală de Planificare a Utilizării Sălilor de Curs: Panou Secretariat
            </header>
            <section className="container mx-auto p-6">

                {/* Generated Suggestions Panel */}
                <div className="bg-white shadow-lg rounded-xl p-8 mb-8 border border-gray-100 flex justify-between items-center">
                    <div>
                        <h2 className="text-2xl font-bold text-gray-800">Generare Orar Sugerat</h2>
                        <p className="text-gray-600 mt-1">Acest algoritm generează orarul pentru toți profesorii. Toți trebuie să își fi setat preferințele.</p>
                        {generateMessage && (
                            <p className={`mt-2 font-medium ${generateMessage.type === 'success' ? 'text-green-600' : 'text-red-600'}`}>
                                {generateMessage.text}
                            </p>
                        )}
                    </div>
                    <button
                        onClick={handleGenerateSuggestions}
                        disabled={isGenerating}
                        className="bg-indigo-600 text-white font-bold py-3 px-6 rounded-lg hover:bg-indigo-700 transition"
                    >
                        {isGenerating ? 'Se generează...' : 'Generează Orar Sugerat Global'}
                    </button>
                </div>

                {/* Create Request Form */}
                <div className="bg-white shadow-lg rounded-xl p-8 mb-8 border border-gray-100">
                    <h2 className="text-2xl font-bold mb-6 text-gray-800 border-b pb-2">Creează Cerere de Orar</h2>
                    <form onSubmit={handleCreateRequest} className="space-y-4">
                        <div>
                            <label className="block text-sm font-medium text-gray-700">Disciplină</label>
                            <select
                                value={selectedDiscipline}
                                onChange={(e) => setSelectedDiscipline(e.target.value)}
                                className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm rounded-md"
                            >
                                <option value="">Selectează Disciplină</option>
                                {disciplines.map(d => (
                                    <option key={d.id} value={d.id}>{d.denumire}</option>
                                ))}
                            </select>
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-700">Tip Țintă</label>
                            <div className="mt-2 space-x-4">
                                <label className="inline-flex items-center">
                                    <input
                                        type="radio"
                                        className="form-radio"
                                        name="targetType"
                                        value="SERIES"
                                        checked={targetType === 'SERIES'}
                                        onChange={() => { setTargetType('SERIES'); setSelectedTarget(''); }}
                                    />
                                    <span className="ml-2">Serie</span>
                                </label>
                                <label className="inline-flex items-center">
                                    <input
                                        type="radio"
                                        className="form-radio"
                                        name="targetType"
                                        value="GROUP"
                                        checked={targetType === 'GROUP'}
                                        onChange={() => { setTargetType('GROUP'); setSelectedTarget(''); }}
                                    />
                                    <span className="ml-2">Grupă</span>
                                </label>
                            </div>
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-700">
                                {targetType === 'SERIES' ? 'Serie' : 'Grupă'}
                            </label>
                            <select
                                value={selectedTarget}
                                onChange={(e) => setSelectedTarget(e.target.value)}
                                className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm rounded-md"
                            >
                                <option value="">Selectează {targetType === 'SERIES' ? 'Serie' : 'Grupă'}</option>
                                {targetType === 'SERIES'
                                    ? series.map(s => <option key={s.id} value={s.id}>{s.nume}</option>)
                                    : groups.map(g => <option key={g.id} value={g.id}>{g.nume}</option>)
                                }
                            </select>
                        </div>

                        <div>
                            <label className="block text-sm font-medium text-gray-700">Profesor (Opțional)</label>
                            <select
                                value={selectedProfessor}
                                onChange={(e) => setSelectedProfessor(e.target.value)}
                                className="mt-1 block w-full pl-3 pr-10 py-2 text-base border-gray-300 focus:outline-none focus:ring-indigo-500 focus:border-indigo-500 sm:text-sm rounded-md"
                            >
                                <option value="">Selectează Profesor (Implicit 'Profesor')</option>
                                {professors.map(p => (
                                    <option key={p.id} value={p.id}>{p.nume}</option>
                                ))}
                            </select>
                        </div>

                        <button
                            type="submit"
                            className="btn btn-primary w-full"
                        >
                            Creează Cerere
                        </button>
                        {submissionMessage && (
                            <p className={`mt-2 text-sm ${submissionMessage.includes('success') ? 'text-green-600' : 'text-red-600'}`}>
                                {submissionMessage}
                            </p>
                        )}
                    </form>
                </div >

                <div className="bg-white shadow rounded-lg p-6 mb-8">
                    <h2 className="text-xl font-semibold mb-4">Cereri de Schimb</h2>
                    {swaps.length === 0 ? (
                        <p className="text-gray-500">Nu s-au găsit cereri de schimb.</p>
                    ) : (
                        <table className="min-w-full leading-normal">
                            <thead>
                                <tr>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">ID</th>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Status</th>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-gray-100 text-left text-xs font-semibold text-gray-600 uppercase tracking-wider">Acțiuni</th>
                                </tr>
                            </thead>
                            <tbody>
                                {swaps.map(swap => (
                                    <tr key={swap.id}>
                                        <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">{swap.id}</td>
                                        <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">
                                            <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${swap.statusSwap === 'APPROVED' ? 'bg-green-100 text-green-800' : 'bg-yellow-100 text-yellow-800'}`}>
                                                {swap.statusSwap}
                                            </span>
                                        </td>
                                        <td className="px-5 py-5 border-b border-gray-200 bg-white text-sm">
                                            {swap.statusSwap === 'PENDING' && (
                                                <button
                                                    onClick={() => handleApprove(swap.id)}
                                                    className="bg-blue-500 hover:bg-blue-700 text-white font-bold py-1 px-2 rounded text-xs"
                                                >
                                                    Aprobă
                                                </button>
                                            )}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    )}
                </div>

                {/* Unfulfilled Requests Table */}
                <div className="bg-white shadow rounded-lg p-6 mb-8 border-l-4 border-red-500">
                    <h2 className="text-xl font-semibold mb-2 text-red-700">Cereri Neîndeplinite (Alocări Forțate)</h2>
                    <p className="text-gray-600 mb-4 text-sm">
                        Aceste cereri au fost alocate de algoritm în intervale orare pe care profesorii le-au marcat ca fiind nedorite.
                    </p>
                    {unfulfilledRequests.length === 0 ? (
                        <p className="text-gray-500 font-medium">Nu există cereri neîndeplinite.</p>
                    ) : (
                        <table className="min-w-full leading-normal">
                            <thead>
                                <tr>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-red-50 text-left text-xs font-semibold text-red-800 uppercase tracking-wider">Profesor</th>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-red-50 text-left text-xs font-semibold text-red-800 uppercase tracking-wider">Disciplină</th>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-red-50 text-left text-xs font-semibold text-red-800 uppercase tracking-wider">Serie / Grupă</th>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-red-50 text-left text-xs font-semibold text-red-800 uppercase tracking-wider">Sală Alocată</th>
                                    <th className="px-5 py-3 border-b-2 border-gray-200 bg-red-50 text-left text-xs font-semibold text-red-800 uppercase tracking-wider">Interval Orar (Nedorit)</th>
                                </tr>
                            </thead>
                            <tbody>
                                {unfulfilledRequests.map((req, index) => (
                                    <tr key={index} className="hover:bg-red-50 transition-colors duration-150">
                                        <td className="px-5 py-5 border-b border-gray-200 text-sm font-medium text-gray-800">{req.professorName}</td>
                                        <td className="px-5 py-5 border-b border-gray-200 text-sm text-gray-700">{req.disciplineName}</td>
                                        <td className="px-5 py-5 border-b border-gray-200 text-sm text-gray-700">{req.targetName}</td>
                                        <td className="px-5 py-5 border-b border-gray-200 text-sm text-gray-700">{req.roomName}</td>
                                        <td className="px-5 py-5 border-b border-gray-200 text-sm text-red-600 font-semibold">{formatTimeslot(req.timeslot)}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    )}
                </div>
            </section>
        </div>
    )
}

export default SecretaryDashboard;
