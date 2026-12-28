import {useState} from 'react';
type Stat={nome:string;valor:number};
type Pokemon={id:number;nome:string;altura:number;peso:number;tipos:string[];stats:Stat[];sprite:string;artwork:string;habilidades:string[]};
const cores:Record<string,string>={fire:'#f97316',water:'#38bdf8',grass:'#22c55e',electric:'#facc15',psychic:'#ec4899',ice:'#67e8f9',dragon:'#6366f1',dark:'#475569',fairy:'#f9a8d4',normal:'#a8a29e',fighting:'#dc2626',flying:'#93c5fd',poison:'#a855f7',ground:'#d97706',rock:'#78716c',bug:'#84cc16',ghost:'#7c3aed',steel:'#94a3b8'};
export default function App(){
 const [busca,setBusca]=useState('pikachu'); const [p,setP]=useState<Pokemon|null>(null); const [erro,setErro]=useState(''); const [loading,setLoading]=useState(false);
 async function buscar(){ if(!busca.trim())return; setLoading(true);setErro('');
  try{ const r=await fetch(`http://localhost:8080/api/pokemon/${encodeURIComponent(busca.trim().toLowerCase())}`); const d=await r.json(); if(!r.ok) throw new Error(d.erro||'Pokémon não encontrado'); setP(d); }
  catch(e){ setP(null); setErro(e instanceof Error?e.message:'Erro ao buscar. O backend está rodando na porta 8080?'); } finally{setLoading(false);} }
 const cor=p?cores[p.tipos[0]]||'#eab308':'#eab308';
 return <main>
  <h1>Pokédex</h1><p className="sub">Spring Boot consumindo a PokéAPI + React</p>
  <div className="busca"><input value={busca} onChange={e=>setBusca(e.target.value)} onKeyDown={e=>e.key==='Enter'&&buscar()} placeholder="Nome ou número, ex: pikachu ou 25"/><button onClick={buscar} disabled={loading}>{loading?'Buscando...':'Buscar'}</button></div>
  {erro&&<div className="erro">{erro}</div>}
  {p&&<article className="card" style={{'--cor':cor} as React.CSSProperties}>
   <div className="topo"><span>#{String(p.id).padStart(3,'0')}</span><h2>{p.nome}</h2></div>
   <img src={p.artwork||p.sprite} alt={p.nome}/>
   <div className="tipos">{p.tipos.map(t=><span key={t} style={{background:cores[t]||'#666'}}>{t}</span>)}</div>
   <p>{p.altura} m · {p.peso} kg</p><p className="hab">Habilidades: {p.habilidades.join(', ')}</p>
   {p.stats.map(s=><div className="stat" key={s.nome}><span>{s.nome}</span><div className="barra"><i style={{width:`${Math.min(100,s.valor/2)}%`}}/></div><b>{s.valor}</b></div>)}
  </article>}
 </main>;
}
