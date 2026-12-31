export interface ZoneConfig {
    label: string;
    colorClass: string; // Borda esquerda na tabela
    dotClass: string; // Indicador na legenda
    positions: number[];
}

export function getLeagueZones(leagueCode: string, totalTeams: number) : ZoneConfig[] {
    switch(leagueCode) {
        case 'BRA_A':
            return [
                { label: 'Libertadores (Fase de Grupos)', colorClass: 'border-l-4 border-l-blue-600', dotClass: 'bg-blue-600', positions: [1, 2, 3, 4] },
                { label: 'Pré-Libertadores', colorClass: 'border-l-4 border-l-cyan-500', dotClass: 'bg-cyan-600', positions: [5, 6] },
                { label: 'Copa SulAmericana', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [7, 8, 9, 10, 11, 12] },
                { label: 'Rebaixamento (Série B)', colorClass: 'border-l-4 border-l-red-500', dotClass: 'bg-red-600', positions: [17, 18, 19, 20] },
            ];
        case 'BRA_B':
            return [
                { label: 'Acesso a Série A', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [1, 2, 3, 4] },
                { label: 'Rebaixamento (Série C)', colorClass: 'border-l-4 border-l-red-500', dotClass: 'bg-red-600', positions: [17, 18, 19, 20] },
            ];
        case 'BRA_C':
            return [
                { label: 'Acesso a Série B', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [1, 2, 3, 4] },
                { label: 'Rebaixamento (Série D)', colorClass: 'border-l-4 border-l-red-500', dotClass: 'bg-red-600', positions: [17, 18, 19, 20] },
            ];
        case 'BRA_D':
            return [
                { label: 'Classificação (Mata-Mata)', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [1, 2, 3, 4] },
            ];
        case 'ENG_PL':
        case 'ESP-LL':
        case 'ITA_SA':
        case 'GER_BL':
            return [
                { label: 'Champions League', colorClass: 'border-l-4 border-l-blue-600', dotClass: 'bg-blue-600', positions: [1, 2, 3, 4] },
                { label: 'Europa League', colorClass: 'border-l-4 border-l-amber-500', dotClass: 'bg-amber-600', positions: [5] },
                { label: 'Conference League', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [6] },
                { label: 'Rebaixamento (Série B)', colorClass: 'border-l-4 border-l-red-500', dotClass: 'bg-red-600', positions: totalTeams === 18 ? [16, 17, 18] : [] },
            ];
        case 'FRA_L1':
            return [
                { label: 'Champions League', colorClass: 'border-l-4 border-l-blue-600', dotClass: 'bg-blue-600', positions: [1, 2, 3] },
                { label: 'Pré-Champions', colorClass: 'border-l-4 border-l-cyan-500', dotClass: 'bg-cyan-600', positions: [4] },
                { label: 'Europa League', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [5] },
                { label: 'Rebaixamento (Série B)', colorClass: 'border-l-4 border-l-red-500', dotClass: 'bg-red-600', positions: [16, 17, 18] },
            ];
        case 'POR_LP':
            return [
                { label: 'Champions League', colorClass: 'border-l-4 border-l-blue-600', dotClass: 'bg-blue-600', positions: [1, 2] },
                { label: 'Europa League', colorClass: 'border-l-4 border-l-amber-500', dotClass: 'bg-amber-600', positions: [3] },
                { label: 'Conference League', colorClass: 'border-l-4 border-l-emerald-500', dotClass: 'bg-emerald-600', positions: [4] },
                { label: 'Rebaixamento (Série B)', colorClass: 'border-l-4 border-l-red-500', dotClass: 'bg-red-600', positions: [16, 17, 18] },
            ];
        default:
            return [];
    }
}