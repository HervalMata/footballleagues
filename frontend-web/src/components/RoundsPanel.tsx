import {api, type Match} from "../api/client.ts";
import * as React from "react";
import {useState} from "react";

interface Props {
    matches: Match[];
    currentRound: number;
    maxRound: number;
    onRoundChange: (round: number) => void;
    isAdmin: boolean;
    onScoreSaved: () => void;
}

export const RoundsPanel: React.FC<Props> = (
    {
        matches,
        currentRound,
        maxRound,
        onRoundChange,
        isAdmin,
        onScoreSaved,
    }
) => {
    const [drafts, setDrafts] = useState<Record<string, { home: string; away: string }>>({});
    const [savingId, setSavingId] = useState<string | null>(null);
    const [error, setError] = useState<string | null>(null);

    const handleInputChange = (match: Match, side: 'home' | 'away', value: string) => {
        const current = drafts[match.id] ?? {
            home: match.homeScore?.toString() ?? '',
            away: match.awayScore?.toString() ?? '',
        };
        setDrafts({
            ...drafts,
            [match.id]: {...current, [side]: value},
        });
    }

    const handleSave = async (match: Match) => {
        const draft = drafts[match.id] ?? {
            home: match.homeScore?.toString() ?? '',
            away: match.awayScore?.toString() ?? '',
        };

        const homeGoals = parseInt(draft.home, 10);
        const awayGoals = parseInt(draft.away, 10);

        if (isNaN(homeGoals) || isNaN(awayGoals) || homeGoals < 0 || awayGoals < 0) {
            setError('Informe placares válidos (o ou maior).');
            return;
        }

        setError(null);
        setSavingId(match.id);

        try {
            await api.updateScore(match.id, homeGoals, awayGoals, match.version);
            onScoreSaved();
        } catch (err: any) {
            setError(err.message);
        } finally {
            setSavingId(null);
        }
    }

    return (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden'">
            {/* Naveegador de Rodadas */}
            <div className="px-4 py-3 bg-slate-50 border-b border-slate-200 flex items-center justify-between">
                <button
                    onClick={() => onRoundChange(Math.max(1, currentRound - 1))}
                    disabled={currentRound <= 1}
                    className="px-2.5 py-1 rounded bg-white border border-slate-300 text-slate-700 disabled:opacity-40 hover:bg-slate-100 text-sm font-medium"
                >
                    ←
                </button>
                <span className="font-semibold text-slate-800 text-sm">
                    Rodada {currentRound} {maxRound > 0 ? `de ${maxRound}` : ''}
                </span>
                <button
                    onClick={() => onRoundChange(Math.min(maxRound || 38, currentRound + 1))}
                    disabled={maxRound > 0 && currentRound >= maxRound}
                    className="px-2.5 py-1 rounded bg-white border border-slate-300 text-slate-700 disabled:opacity-40 hover:bg-slate-100 text-sm font-medium"
                >
                    →
                </button>
            </div>

            {error && (
                <div className="p-3 bg-red-50 border-b border-red-200 text-xs text-red-700">
                    {error}
                </div>
            )}

            {/* Lista de Jogos da Rodada */}
            <div className="divide-y divide-slate-100">
                {matches.length === 0 && (
                    <p className="p-6 text-center text-sm text-slate-500">
                        Nenhuma partida nesta rodada.
                    </p>
                )}

                {matches.map((m) => {
                    const draft = drafts[m.id] ?? {
                        home: m.homeScore?.toString() ?? '',
                        away: m.awayScore?.toString() ?? '',
                    };
                    return (
                        <div key={m.id} className="p-3.5 hover:bg-slate-50/70 transitions-colors">
                            {m.groupName && (
                                <div className="text-[11px] font-medium text-slate-400 mb-1.5 uppercase">
                                    {m.groupName}
                                </div>
                            )}

                            <div className="flex items-center justify-between gap-2">
                                {/* Mandante */}
                                <div className="flex-1 flex items-center justify-end gap-2 text-right">
                                    <span className="text-sm font-medium text-slate-800 truncate">
                                        {m.homeClub.name}
                                    </span>
                                    <span className="text-xs font-bold text-slate-500">
                                        {m.homeClub.shortName}
                                    </span>
                                </div>

                                {/* Placar ou Inputs Admin */}
                                {isAdmin ? (
                                    <div className="flex items-center gap-1.5">
                                        <input
                                            type="number"
                                            min={0}
                                            value={draft.home}
                                            onChange={(e) => handleInputChange(m, 'home', e.target.value)}
                                            className="w-11 h-8 text-center border border-slate-300 rounded font-bold text-sm focus:ring-2 focus:ring-emerald-500 focus:outline-none"
                                        />
                                        <span className="text-slate-400 text-xs">x</span>
                                        <input
                                            type="number"
                                            min={0}
                                            value={draft.away}
                                            onChange={(e) => handleInputChange(m, 'away', e.target.value)}
                                            className="w-11 h-8 text-center border border-slate-300 rounded font-bold text-sm focus:ring-2 focus:ring-emerald-500 focus:outline-none"
                                        />
                                        <button
                                            onClick={() => handleSave(m)}
                                            disabled={savingId === m.id}
                                            className="ml-1 px-2.5 h-8 rounded bg-emerald-600 text-white text-xs font-semibold hover:bg-emerald-700 disabled:opacity-50"
                                        >
                                            {savingId === m.id ? '...' : 'OK'}
                                        </button>
                                    </div>
                                ) : (
                                    <div
                                        className="px-3 py-1 rounded bg-slate-100 font-bold text-sm text-slate-900 min-w-[60px] text-center">
                                        {m.status === 'FINISHED' ? `${m.homeScore} × ${m.awayScore}` : 'vs'}
                                    </div>
                                )}

                                {/* Visitante */}
                                <div className="flex-1 flex items-center justify-end gap-2 text-right">
                                    <span className="text-sm font-medium text-slate-800 truncate">
                                        {m.awayClub.name}
                                    </span>
                                    <span className="text-xs font-bold text-slate-500">
                                        {m.awayClub.shortName}
                                    </span>
                                </div>
                            </div>
                        </div>
                    );
                })}
            </div>
        </div>
    )
}