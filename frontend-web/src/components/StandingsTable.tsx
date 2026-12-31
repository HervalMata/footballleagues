import type {StageStandings} from "../api/client.ts";
import * as React from "react";
import {getLeagueZones} from "../utils/leagueZones.ts";

interface Props {
    stages: StageStandings[];
    leagueCode: string;
}

export const StandingsTable: React.FC<Props> = (
    {
        stages,
        leagueCode
    }
) => {
    if (stages.length === 0) {
        return (
            <div className="bg-white rounded-xl border border-slate-200 p-8 text-center text-slate-500">
                Nenhuma classificação gerada para esta temporada ainda.
            </div>
        );
    }

    return (
        <div className="space-y-6">
            {stages.map((stage) => {
                const zones = getLeagueZones(leagueCode, stage.table.length);
                const getRowBorder = (pos: number) => {
                    const found = zones.find((z) => z.positions.includes(pos));
                    return found ? found.colorClass : 'border-l-4 border-l-transparent';
                };

                return (
                    <div key={`${stage.stageId}-${stage.groupName}`} className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
                        <div className="px-4 py-3 bg-slate-50 border-b border-slate-200 flex items-center justify-between">
                            <h3 className="font-semibold text-slate-800">
                                {stage.stageName} {stage.groupName ? `— ${stage.groupName}` : ''}
                                <span className="text-xs text-slate-500">{stage.table.length} clubes</span>
                            </h3>
                        </div>

                        <div className="overflow-x-auto">
                            <table className="w-full text-sm text-left">
                                <thead className="text-xs uppercase text-slate-500 bg-slate-50/70 border-b border-slate-200">
                                    <tr>
                                        <th className="py-3 px-3 w-12 text-center">#</th>
                                        <th className="py-3 px-3">Clube</th>
                                        <th className="py-3 px-3 text-center font-bold text-slate-800">P</th>
                                        <th className="py-3 px-3 text-center">J</th>
                                        <th className="py-3 px-3 text-center">V</th>
                                        <th className="py-3 px-3 text-center">E</th>
                                        <th className="py-3 px-3 text-center">D</th>
                                        <th className="py-3 px-3 text-center hidden sm:table-cell">GP</th>
                                        <th className="py-3 px-3 text-center hidden sm:table-cell">GC</th>
                                        <th className="py-3 px-3 text-center">SG</th>
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-slate-100">
                                {stage.table.map((row) => (
                                    <tr key={row.clubId} className={`hover:bg-slate-50 transition-colors ${getRowBorder(row.position)}`}>
                                        <td className="py-2.5 px-3 text-center font-semibold text-slate-700">{row.position}</td>
                                        <td className="py-2.5 px-3 font-medium text-slate-900 flex items-center gap-2.5">
                                            <span className="w-7 h-7 rounded-full bg-slate-100 border border-slate-200
                                            flex items-center justify-center text-[10px] font-bold text-slate-600 shrink-0">{row.shortName}</span>
                                            <span className="truncate">{row.clubName}</span>
                                        </td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-900 bg-slate-50/50">{row.points}</td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-600">{row.played}</td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-600">{row.won}</td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-600">{row.drawn}</td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-600">{row.lost}</td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-500 hidden sm:table-cell">{row.goalsFor}</td>
                                        <td className="py-2.5 px-2 text-center font-bold text-slate-500 hidden sm:table-cell">{row.goalsAgainst}</td>
                                        <td className="py-2.5 px-2 text-center font-medium text-slate-700">{row.goalsDifference > 0 ? `+${row.goalsDifference}` : row.goalsDifference}</td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>

                        {zones.length > 0 && (
                            <div className="px-4 py-3 bg-slate-40 border-t border-slate-200 flex flex-wrap gap-4 text-xs text-slate-600n">
                                {zones.map((z) => (
                                    <div key={z.label} className="flex items-center gap-1.5">
                                        <span className={`w-2.5 h-2.5 rounded-sm ${z.dotClass}`} />
                                        <span>{z.label}</span>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>
                )
            })}
        </div>
    )
}