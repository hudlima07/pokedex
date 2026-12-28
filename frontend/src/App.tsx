import { useCallback, useEffect, useState } from 'react';

type Stat = { nome: string; valor: number };
type Pokemon = {
  id: number; nome: string; altura: number; peso: number;
  tipos: string[]; stats: Stat[]; sprite: string; artwork: string; habilidades: string[];
};
type Resumo = { id: number; nome: string; tipos: string[]; sprite: string; artwork: string };
type Pagina = { total: number; limit: number; offset: number; resultados: Resumo[] };

const API = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';
const POR_PAGINA = 20;
const CHAVE_FAVORITOS = 'pokedex-favoritos';

const cores: Record<string, string> = {
  fire: '#f97316', water: '#38bdf8', grass: '#22c55e', electric: '#facc15',
  psychic: '#ec4899', ice: '#67e8f9', dragon: '#6366f1', dark: '#475569',
  fairy: '#f9a8d4', normal: '#a8a29e', fighting: '#dc2626', flying: '#93c5fd',
  poison: '#a855f7', ground: '#d97706', rock: '#78716c', bug: '#84cc16',
  ghost: '#7c3aed', steel: '#94a3b8',
};

const tiposPt: Record<string, string> = {
  normal: 'Normal', fire: 'Fogo', water: 'Água', electric: 'Elétrico', grass: 'Grama',
  ice: 'Gelo', fighting: 'Lutador', poison: 'Veneno', ground: 'Terra', flying: 'Voador',
  psychic: 'Psíquico', bug: 'Inseto', rock: 'Pedra', ghost: 'Fantasma', dragon: 'Dragão',
  dark: 'Sombrio', steel: 'Aço', fairy: 'Fada',
};

async function pegar<T>(caminho: string): Promise<T> {
  const r = await fetch(`${API}${caminho}`);
  const d = await r.json().catch(() => ({}));
  if (!r.ok) throw new Error((d as { erro?: string }).erro || 'Algo deu errado. O backend está rodando na porta 8080?');
  return d as T;
}

function lerFavoritos(): number[] {
  try {
    const salvo = JSON.parse(localStorage.getItem(CHAVE_FAVORITOS) ?? '[]');
    return Array.isArray(salvo) ? salvo.filter((n) => typeof n === 'number') : [];
  } catch {
    return [];
  }
}

export default function App() {
  const [busca, setBusca] = useState('');
  const [aba, setAba] = useState<'todos' | 'favoritos'>('todos');
  const [tipo, setTipo] = useState('');
  const [offset, setOffset] = useState(0);
  const [pagina, setPagina] = useState<Pagina | null>(null);
  const [favoritos, setFavoritos] = useState<number[]>(lerFavoritos);
  const [cardsFavoritos, setCardsFavoritos] = useState<Resumo[]>([]);
  const [detalhe, setDetalhe] = useState<Pokemon | null>(null);
  const [erro, setErro] = useState('');
  const [loading, setLoading] = useState(false);
  const [buscando, setBuscando] = useState(false);

  useEffect(() => {
    localStorage.setItem(CHAVE_FAVORITOS, JSON.stringify(favoritos));
  }, [favoritos]);

  const carregarPagina = useCallback(async () => {
    setLoading(true);
    setErro('');
    try {
      const caminho = tipo
        ? `/api/pokemon/tipo/${tipo}?limit=${POR_PAGINA}&offset=${offset}`
        : `/api/pokemon?limit=${POR_PAGINA}&offset=${offset}`;
      setPagina(await pegar<Pagina>(caminho));
    } catch (e) {
      setPagina(null);
      setErro(e instanceof Error ? e.message : 'Erro ao carregar a lista.');
    } finally {
      setLoading(false);
    }
  }, [tipo, offset]);

  useEffect(() => {
    if (aba === 'todos') void carregarPagina();
  }, [aba, carregarPagina]);

  useEffect(() => {
    if (aba !== 'favoritos') return;
    let ativo = true;
    setLoading(true);
    setErro('');
    Promise.all(favoritos.map((id) => pegar<Pokemon>(`/api/pokemon/${id}`)))
      .then((lista) => {
        if (ativo) {
          setCardsFavoritos(lista.map((p) => ({
            id: p.id, nome: p.nome, tipos: p.tipos, sprite: p.sprite, artwork: p.artwork,
          })));
        }
      })
      .catch((e) => { if (ativo) setErro(e instanceof Error ? e.message : 'Erro ao carregar favoritos.'); })
      .finally(() => { if (ativo) setLoading(false); });
    return () => { ativo = false; };
  }, [aba, favoritos]);

  useEffect(() => {
    const fechar = (e: KeyboardEvent) => { if (e.key === 'Escape') setDetalhe(null); };
    window.addEventListener('keydown', fechar);
    return () => window.removeEventListener('keydown', fechar);
  }, []);

  function alternarFavorito(id: number) {
    setFavoritos((atual) => (atual.includes(id) ? atual.filter((f) => f !== id) : [...atual, id]));
  }

  async function abrirDetalhe(nomeOuId: string | number) {
    setErro('');
    try {
      setDetalhe(await pegar<Pokemon>(`/api/pokemon/${encodeURIComponent(String(nomeOuId).toLowerCase())}`));
    } catch (e) {
      setErro(e instanceof Error ? e.message : 'Erro ao abrir o detalhe.');
    }
  }

  async function buscar() {
    if (!busca.trim()) return;
    setBuscando(true);
    await abrirDetalhe(busca.trim());
    setBuscando(false);
  }

  const total = pagina?.total ?? 0;
  const paginaAtual = Math.floor(offset / POR_PAGINA) + 1;
  const totalPaginas = Math.max(1, Math.ceil(total / POR_PAGINA));
  const cards = aba === 'favoritos' ? cardsFavoritos : pagina?.resultados ?? [];

  return (
    <main>
      <h1>Pokédex</h1>
      <p className="sub">Spring Boot consumindo a PokéAPI + React</p>

      <div className="busca">
        <input
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && buscar()}
          placeholder="Nome ou número, ex: pikachu ou 25"
        />
        <button onClick={buscar} disabled={buscando}>{buscando ? 'Buscando...' : 'Buscar'}</button>
      </div>

      <div className="controles">
        <div className="abas">
          <button className={aba === 'todos' ? 'ativa' : ''} onClick={() => setAba('todos')}>Todos</button>
          <button className={aba === 'favoritos' ? 'ativa' : ''} onClick={() => setAba('favoritos')}>
            ♥ Favoritos ({favoritos.length})
          </button>
        </div>
        {aba === 'todos' && (
          <select
            value={tipo}
            onChange={(e) => { setTipo(e.target.value); setOffset(0); }}
            aria-label="Filtrar por tipo"
          >
            <option value="">Todos os tipos</option>
            {Object.entries(tiposPt).map(([valor, rotulo]) => (
              <option key={valor} value={valor}>{rotulo}</option>
            ))}
          </select>
        )}
      </div>

      {erro && <div className="erro">{erro}</div>}

      {loading ? (
        <div className="grade">
          {Array.from({ length: 8 }).map((_, i) => <div key={i} className="mini esqueleto" />)}
        </div>
      ) : cards.length === 0 ? (
        <p className="vazio">
          {aba === 'favoritos'
            ? 'Nenhum favorito ainda. Toque no ♥ de um card para favoritar.'
            : 'Nenhum Pokémon encontrado.'}
        </p>
      ) : (
        <div className="grade">
          {cards.map((p, i) => (
            <article
              key={p.id}
              className="mini"
              style={{
                '--cor': cores[p.tipos[0]] || '#eab308',
                animationDelay: `${Math.min(i, 19) * 0.04}s`,
              } as React.CSSProperties}
              onClick={() => abrirDetalhe(p.id)}
            >
              <button
                className={`coracao ${favoritos.includes(p.id) ? 'ativo' : ''}`}
                aria-label={favoritos.includes(p.id) ? 'Remover dos favoritos' : 'Favoritar'}
                onClick={(e) => { e.stopPropagation(); alternarFavorito(p.id); }}
              >
                ♥
              </button>
              <span className="numero">#{String(p.id).padStart(3, '0')}</span>
              <img src={p.artwork || p.sprite} alt={p.nome} loading="lazy" />
              <h3>{p.nome}</h3>
              <div className="tipos">
                {p.tipos.map((t) => (
                  <span key={t} style={{ background: cores[t] || '#666' }}>{tiposPt[t] || t}</span>
                ))}
              </div>
            </article>
          ))}
        </div>
      )}

      {aba === 'todos' && total > POR_PAGINA && (
        <nav className="paginacao">
          <button disabled={offset === 0 || loading} onClick={() => setOffset(Math.max(0, offset - POR_PAGINA))}>
            ← Anterior
          </button>
          <span>Página {paginaAtual} de {totalPaginas} · {total} Pokémon</span>
          <button
            disabled={offset + POR_PAGINA >= total || loading}
            onClick={() => setOffset(offset + POR_PAGINA)}
          >
            Próxima →
          </button>
        </nav>
      )}

      {detalhe && (
        <div className="fundo-modal" onClick={() => setDetalhe(null)}>
          <article
            className="card"
            style={{ '--cor': cores[detalhe.tipos[0]] || '#eab308' } as React.CSSProperties}
            onClick={(e) => e.stopPropagation()}
          >
            <button className="fechar" aria-label="Fechar" onClick={() => setDetalhe(null)}>×</button>
            <button
              className={`coracao grande ${favoritos.includes(detalhe.id) ? 'ativo' : ''}`}
              aria-label={favoritos.includes(detalhe.id) ? 'Remover dos favoritos' : 'Favoritar'}
              onClick={() => alternarFavorito(detalhe.id)}
            >
              ♥
            </button>
            <div className="topo">
              <span>#{String(detalhe.id).padStart(3, '0')}</span>
              <h2>{detalhe.nome}</h2>
            </div>
            <img src={detalhe.artwork || detalhe.sprite} alt={detalhe.nome} />
            <div className="tipos">
              {detalhe.tipos.map((t) => (
                <span key={t} style={{ background: cores[t] || '#666' }}>{tiposPt[t] || t}</span>
              ))}
            </div>
            <p>{detalhe.altura} m · {detalhe.peso} kg</p>
            <p className="hab">Habilidades: {detalhe.habilidades.join(', ')}</p>
            {detalhe.stats.map((s) => (
              <div className="stat" key={s.nome}>
                <span>{s.nome}</span>
                <div className="barra"><i style={{ width: `${Math.min(100, s.valor / 2)}%` }} /></div>
                <b>{s.valor}</b>
              </div>
            ))}
          </article>
        </div>
      )}
    </main>
  );
}
