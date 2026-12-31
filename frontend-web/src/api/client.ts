export type MatchStatus = 'SCHEDULED' | 'FINISHED'

export interface League {
    id: string;
    code: string;
    name: string;
    country: string;
    activeSeason: {
        id: string;
        yearLabel: string;
    } | null;
}

export interface StandingRow {
    position: number;
    clubId: string;
    clubName: string;
    shortName: string;
    badgeUrl: string | null;
    points: number;
    played: number;
    won: number;
    drawn: number;
    lost: number;
    goalsFor: number;
    goalsAgainst: number;
    goalsDifference: number;
}

export interface StageStandings {
    stageId: string;
    stageName: string;
    groupName: string;
    table: StandingRow[];
}

export interface Match {
    id: string;
    groupName: string | null;
    roundNumber: number;
    homeClub: {
        id: string;
        name: string;
        shortName: string;
        badgeUrl: string | null;
    };
    awayClub: {
        id: string;
        name: string;
        shortName: string;
        badgeUrl: string | null;
    };
    homeScore: number | null;
    awayScore: number | null;
    status: MatchStatus;
    matchDate: string | null;
    version: number;
}

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1';

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const token = localStorage.getItem('admin_jwt');
    const headers = new Headers(options.headers);

    headers.set('Content-Type', `application/json`);

    if (token) {
        headers.set('Authorization', `Bearer ${token}`);
    }

    const res = await fetch(`${API_BASE}${path}`, { ...options, headers })

    if (!res.ok) {
        const problem = await res.json().catch(() => {});
        throw new Error(problem.detail || `Erro HTTP ${res.status}`);
    }

    return res.json();
}

export const api = {
    login: (username: string, password: string) => request<{ token: string }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username, password }),
    }),
    getLeagues: () => request<League[]>('/leagues'),
    getStandings: (seasonId: string) => request<StageStandings[]>(`/seasons/${seasonId}/standings`),
    getMatches: (seasonId: string, round?: number) =>
        request<Match[]>(`/seasons/${seasonId}/matches${round ? `?round=${round}` : ''}`),
    updateScore: (matchId: string, homeScore: number, awayScore: number, version: number) =>
        request<Match>(`/admin/matches/${matchId}/score`, {
            method: 'PATCH',
            body: JSON.stringify({ homeScore, awayScore, version }),
        }),
}