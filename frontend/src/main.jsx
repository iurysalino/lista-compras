import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import { Check, Copy, LogOut, Plus, ShoppingBasket, Trash2 } from "lucide-react";
import "./styles.css";

const runtimeConfig = window.__APP_CONFIG__ || {};
const API_URL = runtimeConfig.VITE_API_URL || import.meta.env.VITE_API_URL || "http://localhost:8080/api";
const BACKEND_URL = runtimeConfig.VITE_BACKEND_URL || import.meta.env.VITE_BACKEND_URL || "http://localhost:8080";

const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

function tokenStore() {
  return {
    accessToken: localStorage.getItem("accessToken"),
    refreshToken: localStorage.getItem("refreshToken"),
    set(tokens) {
      localStorage.setItem("accessToken", tokens.accessToken);
      localStorage.setItem("refreshToken", tokens.refreshToken);
    },
    clear() {
      localStorage.removeItem("accessToken");
      localStorage.removeItem("refreshToken");
    }
  };
}

async function api(path, options = {}) {
  const token = tokenStore().accessToken;
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {})
    }
  });
  if (!response.ok) throw new Error("Nao foi possivel completar a acao.");
  return response.status === 204 ? null : response.json();
}

function App() {
  const [user, setUser] = useState(null);
  const [lists, setLists] = useState([]);
  const [active, setActive] = useState(null);
  const [showOnboarding, setShowOnboarding] = useState(localStorage.getItem("onboardingDone") !== "true");
  const [loading, setLoading] = useState(true);
  const [offersModal, setOffersModal] = useState(null);

  useEffect(() => {
    if ("serviceWorker" in navigator) navigator.serviceWorker.register("/sw.js");
    const params = new URLSearchParams(window.location.search);
    if (window.location.pathname === "/auth/callback" && params.get("accessToken")) {
      tokenStore().set({ accessToken: params.get("accessToken"), refreshToken: params.get("refreshToken") });
      window.history.replaceState({}, "", "/");
    }
    bootstrap();
  }, []);

  async function bootstrap() {
    try {
      if (!tokenStore().accessToken) return;
      const me = await api("/me");
      const data = await api("/lists");
      setUser(me);
      setLists(data);
      setActive(data[0] || null);
      setShowOnboarding(!me.onboardingConcluido && localStorage.getItem("onboardingDone") !== "true");
    } catch {
      tokenStore().clear();
    } finally {
      setLoading(false);
    }
  }

  async function loginDemo() {
    const tokens = await api("/auth/dev-login", { method: "POST" });
    tokenStore().set(tokens);
    setUser(tokens.user);
    const data = await api("/lists");
    setLists(data);
    setActive(data[0] || null);
  }

  async function finishOnboarding() {
    localStorage.setItem("onboardingDone", "true");
    setShowOnboarding(false);
    if (user) {
      const me = await api("/me/onboarding?completed=true", { method: "PATCH" });
      setUser(me);
    }
  }

  async function createList(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const list = await api("/lists", {
      method: "POST",
      body: JSON.stringify({ nome: form.get("nome"), cep: form.get("cep") })
    });
    setLists([list, ...lists]);
    setActive(list);
    event.currentTarget.reset();
  }

  async function addItem(event) {
    event.preventDefault();
    if (!active) return;
    const form = new FormData(event.currentTarget);
    const updated = await api(`/lists/${active.id}/items`, {
      method: "POST",
      body: JSON.stringify({
        nome: form.get("nome"),
        categoria: form.get("categoria"),
        quantidade: Number(form.get("quantidade") || 1),
        unidadeMedida: form.get("unidadeMedida")
      })
    });
    syncList(updated);
    event.currentTarget.reset();
  }

  async function updateItem(item, patch) {
    const updated = await api(`/lists/${active.id}/items/${item.id}`, {
      method: "PATCH",
      body: JSON.stringify(patch)
    });
    syncList(updated);
  }

  async function removeItem(item) {
    const updated = await api(`/lists/${active.id}/items/${item.id}`, { method: "DELETE" });
    syncList(updated);
  }

  async function duplicate(list) {
    const copy = await api(`/lists/${list.id}/duplicate`, { method: "POST" });
    setLists([copy, ...lists]);
    setActive(copy);
  }

  function syncList(updated) {
    setActive(updated);
    setLists((current) => current.map((item) => (item.id === updated.id ? updated : item)));
  }

  if (loading) return <Splash />;
  if (showOnboarding) return <Onboarding onDone={finishOnboarding} />;
  if (!user) return <Login onDemo={loginDemo} />;
  return (
    <main className="shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">Lista Compras</p>
          <h1>Planeje o mercado antes de sair</h1>
        </div>
        <button className="icon-button" title="Sair" onClick={() => { tokenStore().clear(); setUser(null); }}>
          <LogOut size={20} />
        </button>
      </header>

      <section className="summary">
        <div>
          <span>Total estimado</span>
          <strong>{currency.format(active?.totalEstimado || 0)}</strong>
        </div>
        <ShoppingBasket size={34} />
      </section>

      <form className="panel form-grid" onSubmit={createList}>
        <input name="nome" placeholder="Compras da semana" required />
        <input name="cep" placeholder="CEP" inputMode="numeric" />
        <button className="primary" type="submit"><Plus size={18} /> Nova lista</button>
      </form>

      <div className="layout">
        <section className="panel">
          <div className="section-title">
            <h2>{active?.nome || "Sua lista"}</h2>
            <span>{active?.items?.length || 0} itens</span>
          </div>
          {active ? <ItemForm onSubmit={addItem} /> : <Empty text="Crie uma lista para comecar." />}
          <div className="items">
            {active?.items?.map((item) => (
              <article className={`item ${item.comprado ? "done" : ""}`} key={item.id}>
                <button className="check" title="Marcar comprado" onClick={() => updateItem(item, { comprado: !item.comprado })}>
                  {item.comprado && <Check size={16} />}
                </button>
                <div className="product-image">
                  {item.imagemUrl ? <img src={item.imagemUrl} alt="" loading="lazy" /> : <ShoppingBasket size={18} />}
                </div>
                <div>
                  <strong>{item.nome}</strong>
                  <small>{item.categoria || "Sem categoria"} · {currency.format(item.precoEstimado)} / {item.unidadeMedida || "un"}</small>
                  <small>{item.fontePreco || "Estimativa local"}</small>
                </div>
                <input aria-label="Quantidade" type="number" min="0.1" step="0.1" value={item.quantidade} onChange={(event) => updateItem(item, { quantidade: Number(event.target.value) })} />
                <select aria-label="Unidade" value={item.unidadeMedida || "un"} onChange={(event) => updateItem(item, { unidadeMedida: event.target.value })}>
                  <UnitOptions />
                </select>
                <b>{currency.format(item.subtotal)}</b>
                <div className="offer-actions">
                  {item.mercadoMaisBarato && <span>{item.mercadoMaisBarato}</span>}
                  {priceOptions(item).length > 0 && <button type="button" onClick={() => setOffersModal(item)}>Ver todos &gt;</button>}
                  <button className="icon-button" title="Remover" onClick={() => removeItem(item)}><Trash2 size={18} /></button>
                </div>
              </article>
            ))}
          </div>
        </section>

        <aside className="panel history">
          <div className="section-title">
            <h2>Historico</h2>
            <span>{lists.length}</span>
          </div>
          {lists.length === 0 && <Empty text="Listas antigas aparecem aqui." />}
          {lists.map((list) => (
            <button className={`history-row ${active?.id === list.id ? "active" : ""}`} key={list.id} onClick={() => setActive(list)}>
              <span>{list.nome}</span>
              <b>{currency.format(list.totalEstimado)}</b>
              <Copy size={17} onClick={(event) => { event.stopPropagation(); duplicate(list); }} />
            </button>
          ))}
        </aside>
      </div>
      {offersModal && <OffersModal item={offersModal} onClose={() => setOffersModal(null)} />}
    </main>
  );
}

function Splash() {
  return <main className="center"><ShoppingBasket size={42} /><h1>Lista Compras</h1></main>;
}

function Onboarding({ onDone }) {
  const slides = useMemo(() => [
    ["Monte sua lista", "Organize tudo que precisa comprar em poucos toques."],
    ["Veja a estimativa", "O app calcula uma media regional com base no seu CEP."],
    ["Compre com clareza", "Acompanhe o total e marque os itens durante a compra."],
    ["Repita listas antigas", "Duplique compras recorrentes e ajuste somente o que mudou."]
  ], []);
  const [index, setIndex] = useState(0);
  const slide = slides[index];
  return (
    <main className="onboarding">
      <button className="skip" onClick={onDone}>Pular</button>
      <ShoppingBasket size={52} />
      <h1>{slide[0]}</h1>
      <p>{slide[1]}</p>
      <div className="dots">{slides.map((_, dot) => <span className={dot === index ? "on" : ""} key={dot} />)}</div>
      <button className="primary wide" onClick={() => index === slides.length - 1 ? onDone() : setIndex(index + 1)}>
        {index === slides.length - 1 ? "Comecar" : "Continuar"}
      </button>
    </main>
  );
}

function Login({ onDemo }) {
  return (
    <main className="login">
      <section>
        <ShoppingBasket size={46} />
        <h1>Lista Compras</h1>
        <p>Entre para salvar suas listas e estimar quanto vai gastar no mercado.</p>
        <a className="primary wide" href={`${BACKEND_URL}/oauth2/authorization/google`}>Entrar com Google</a>
        <a className="secondary wide" href={`${BACKEND_URL}/oauth2/authorization/facebook`}>Entrar com Facebook</a>
        <button className="secondary wide" onClick={onDemo}>Entrar em modo demo</button>
      </section>
    </main>
  );
}

function ItemForm({ onSubmit }) {
  return (
    <form className="item-form" onSubmit={onSubmit}>
      <input name="nome" placeholder="Arroz 5kg" required />
      <input name="categoria" placeholder="Categoria" />
      <input name="quantidade" type="number" min="0.1" step="0.1" placeholder="Qtd" />
      <select name="unidadeMedida" defaultValue="un" aria-label="Unidade de medida">
        <UnitOptions />
      </select>
      <button className="primary" type="submit"><Plus size={18} /> Adicionar</button>
    </form>
  );
}

function UnitOptions() {
  return (
    <>
      <option value="un">un</option>
      <option value="kg">kg</option>
      <option value="g">g</option>
      <option value="l">l</option>
      <option value="ml">ml</option>
      <option value="pct">pct</option>
      <option value="cx">cx</option>
      <option value="dz">dz</option>
    </>
  );
}

function priceOptions(item) {
  try {
    return JSON.parse(item.opcoesPrecoJson || "[]")
      .sort((a, b) => (a.preco - b.preco) || String(a.supermercado).localeCompare(String(b.supermercado), "pt-BR"));
  } catch {
    return [];
  }
}

function OffersModal({ item, onClose }) {
  const options = priceOptions(item);
  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <section className="modal" role="dialog" aria-modal="true" aria-label={`Ofertas de ${item.nome}`} onClick={(event) => event.stopPropagation()}>
        <div className="section-title">
          <div>
            <h2>{item.nome}</h2>
            <span>{options.length} ofertas encontradas</span>
          </div>
          <button className="secondary" onClick={onClose}>Fechar</button>
        </div>
        <div className="offer-list">
          {options.map((option, index) => (
            <article key={`${option.supermercado}-${index}`} className="offer-row">
              <div>
                <strong>{option.supermercado}</strong>
                <small>{option.produto}</small>
              </div>
              <b>{currency.format(option.preco)} / {item.unidadeMedida || option.unidadeMedida || "un"}</b>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}

function Empty({ text }) {
  return <p className="empty">{text}</p>;
}

createRoot(document.getElementById("root")).render(<App />);
