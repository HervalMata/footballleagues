import {useCallback, useEffect, useState} from 'react'
import './App.css'
import {api, type League, type Match, type StageStandings} from "./api/client.ts";
import {StandingsTable} from "./components/StandingsTable.tsx";
import {RoundsPanel} from "./components/RoundsPanel.tsx";
import * as React from "react";

const COUTRY_FLAGS: Record<string, string> = {
  Brasil: 'BR',
  Inglaterra: 'UK',
  França: 'FR',
  Itália: 'IT',
  Alemanha: 'DE',
  Espanha: 'ES',
  Portugal: 'PT'
}

function App() {
  const [leagues, setLeagues] = useState<League[]>([])
  const [selectedLeague, setSelectedLeague] = useState<League | null>(null)
  const [standings, setStandings] = useState<StageStandings[]>([])
  const [allMatches, setAllMatches] = useState<Match[]>([])
  const [round, setRound] = useState<number>(1)
  const [loading, setLoading] = useState<boolean>(true)

  // Estado de Autenticação Admin
  const [isAdmin, setIsAdmin] = useState<boolean>(() => Boolean(localStorage.getItem('admin_jwt')))
  const [showLoginModal, setShowLoginModal] = useState<boolean>(false)
  const [username, setUsername] = useState('admin')
  const [password, setPassword] = useState('admin123')
  const [loginError, setLoginError] = useState<string | null>(null)

  useEffect(() => {
    api.getLeagues().then((data) => {
      setLeagues(data);
      if (data.length > 0) setSelectedLeague(data[0])
    })
  }, [])

  const loadSeasonData = useCallback(async () => {
    const seasonId = selectedLeague?.activeSeason?.id

    if (!seasonId) return

    setLoading(true)

    try {
      const [standingsData, matchesData] = await Promise.all([
          api.getStandings(seasonId),
          api.getMatches(seasonId)
      ])

      setStandings(standingsData)
      setAllMatches(matchesData)

    } finally {
      setLoading(false)
    }
  }, [selectedLeague])

  useEffect(() => {
      setRound(1)
      loadSeasonData()
  }, [loadSeasonData])

  const handleLogin = async (e: React.FormEvent) => {
      e.preventDefault()
      setLoginError(null)

      try {
        const { token } = await api.login(username, password)
        localStorage.setItem('admin_jwt', token)
        setIsAdmin(true)
        setShowLoginModal(false)
      } catch (error: any) {
          setLoginError(error.message)
      }
  }

  const handleLogout = () => {
      localStorage.removeItem('admin_jwt')
      setIsAdmin(false)
  }

  const maxRound = allMatches.reduce((max, m) => Math.max(max, m.roundNumber), 0)

  const roundMatches = allMatches.filter((m) => m.roundNumber === round)

  return (
    <div className="min-h-screen bg-slate-100 text-slate-400">
      {/* Header */}
      <header className="bg-slate-400 text-white shadow">
        <div className="max-w-7xl mx-auto px-4 py-4 flex items-center justify-between">
          <div>
            <h1 className="text-lg text-white font-bold tracking-tight">
              Central de Classificações
            </h1>
            <p className="text-xs text-slate-800">
              Brasil (Séries A-D) & Principais Ligas Européias
            </p>
          </div>

          {isAdmin ? (
              <div className="flex items-center gap-3">
                <span className="px-2.5 py-1 rounded-full bg-emerald-500/20 text-emerald-300 text-xs font-semibold">
                  Modo Admin Ativo
                </span>
                <button
                    onClick={handleLogout}
                    className="px-3 py-1.5 rounded bg-slate-800 hover:bg-slate-700 text-xs font-semibold"
                >
                  Sair
                </button>
              </div>
          ) : (
              <button
                  onClick={() => setShowLoginModal(true)}
                  className="px-3.5 py-1.5 rounded bg-emerald-600 hover:bg-emerald-500 text-xs font-semibold transition-colors"
              >
                Acesso Admin
              </button>
          )}
        </div>

        {/* Barra Seletora das 10 Ligas */}
        <div className="bg-slate-400 border-t border-slate-700">
          <div className="max-w-7xl mx-auto px-4 py-2.5 flex gap-2 overflow-x-auto no-scrollbar">
            {leagues.map(league => {
              const active = selectedLeague?.id === league.id

              return (
                  <button
                    key={league.id}
                    onClick={() => setSelectedLeague(league)}
                    className={`px-3.5 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap flex items-center gap-1.5 transition-colors ${
                        active
                            ? 'bg-emerald-600 text-white shadow-sm'
                            : 'bg-slate-700/60 text-slate-300 hover:bg-slate-700'
                    }`}
                  >
                    <span>
                      {COUTRY_FLAGS[league.country] ?? '⚽'}
                    </span>
                    <span>
                      {league.name}
                    </span>
                  </button>
              )
            })}
          </div>
        </div>
      </header>

      {/* Conteúdo Principal: Tabela (7 cols) + Rodada (5 cols) */}
      <main className="max-w-7xl mx-auto px-4 py-6">
        {selectedLeague && (
            <div className="mb-5 flex items-baseline justify-between">
              <div>
                <h2 className="text-2xl font-bold text-slate-900">
                  {COUTRY_FLAGS[selectedLeague.country]} {selectedLeague.name}
                </h2>
                <p className="text-sm text-slate-500">
                  Temporada {selectedLeague.activeSeason?.yearLabel}
                </p>
              </div>
            </div>
        )}

        {loading ? (
            <div className="text-center py-12 text-slate-5-- text-sm">
              Carregando dados da competição...
            </div>
        ) : (
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
              <div className="lg:col-span-7">
                <StandingsTable stages={standings} leagueCode={selectedLeague?.code ?? ''} />
              </div>
              <div className="lg:col-span-5">
                <RoundsPanel
                    matches={roundMatches}
                    currentRound={round}
                    maxRound={maxRound}
                    onRoundChange={setRound}
                    isAdmin={isAdmin}
                    onScoreSaved={loadSeasonData}
                />
              </div>
            </div>
        )}
      </main>

      {/* Modal de login Admin */}
      {showLoginModal && (
          <div className="fixed inset-0 bg-black/50 flex items-center justify-center px-4 z-50">
            <form onSubmit={handleLogin} className="bg-white rounded-xl max-w-sm w-full p-6 shadow-xl space-y-4">
              <h3 className="text-lg font-bold text-slate-900">
                Login Administrativo
              </h3>
              {loginError && (
                  <p className="text-xs text-red-600 bg-red-50 p-2 rounded">
                    {loginError}
                  </p>
              )}
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">Usuário</label>
                <input
                    type="text"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    className="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm"
                    required
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-700 mb-1">Senha</label>
                <input
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm"
                    required
                />
              </div>
              <div>
                <button
                  type="button"
                  onClick={() => setShowLoginModal(false)}
                  className="px-3.5 py-2 text-xs font-medium text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Cancelar
                </button>
                <button
                    type="submit"
                    className="px-3.5 py-2 text-xs font-medium text-slate-600 hover:bg-slate-100 rounded-lg"
                >
                  Entrar
                </button>
              </div>
            </form>
          </div>
      )}
    </div>
  )
}

export default App
