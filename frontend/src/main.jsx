import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  Check,
  ChevronRight,
  Copy,
  History,
  ListChecks,
  LogOut,
  Minus,
  PackageSearch,
  Plus,
  Search,
  ShoppingBasket,
  Store,
  Trash2,
  X
} from "lucide-react";
import "./styles.css";

const runtimeConfig = window.__APP_CONFIG__ || {};
const API_URL = runtimeConfig.VITE_API_URL || import.meta.env.VITE_API_URL || "http://localhost:8080/api";
const BACKEND_URL = runtimeConfig.VITE_BACKEND_URL || import.meta.env.VITE_BACKEND_URL || "http://localhost:8080";
const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

const DEMO_CATALOG = {
  dataReferencia: new Date().toISOString().slice(0, 10),
  mercados: [
    { id: "demo-mercado-1", nome: "Recanto da Economia", cidade: "Boa Vista", estado: "RR", ofertas: 18 },
    { id: "demo-mercado-2", nome: "Novo Tempo", cidade: "Boa Vista", estado: "RR", ofertas: 24 },
    { id: "demo-mercado-3", nome: "Super Consumidor", cidade: "Boa Vista", estado: "RR", ofertas: 12 }
  ],
  categorias: ["Hortifruti", "Laticinios", "Mercearia"],
  produtos: [
    demoProduct("arroz", "Arroz branco", "Prato Chic", "Mercearia", 1, "kg", [
      demoOffer("oferta-arroz-1", "demo-mercado-1", "Recanto da Economia", "Arroz branco", "Prato Chic", 3.79),
      demoOffer("oferta-arroz-2", "demo-mercado-2", "Novo Tempo", "Arroz branco", "Prato Chic", 4.15),
      demoOffer("oferta-arroz-3", "demo-mercado-3", "Super Consumidor", "Arroz branco", "Prato Chic", 4.39)
    ]),
    demoProduct("tomate", "Tomate", "", "Hortifruti", 1, "kg", [
      demoOffer("oferta-tomate-1", "demo-mercado-2", "Novo Tempo", "Tomate", "", 5.79),
      demoOffer("oferta-tomate-2", "demo-mercado-3", "Super Consumidor", "Tomate", "", 8.99)
    ]),
    demoProduct("ovos", "Ovos brancos", "Granja Passarao", "Hortifruti", 30, "un", [
      demoOffer("oferta-ovos-1", "demo-mercado-1", "Recanto da Economia", "Ovos brancos", "Granja Passarao", 12.29),
      demoOffer("oferta-ovos-2", "demo-mercado-3", "Super Consumidor", "Ovos brancos", "Granja Passarao", 14.99)
    ]),
    demoProduct("leite", "Leite em po integral", "Itambe", "Laticinios", 400, "g", [
      demoOffer("oferta-leite-1", "demo-mercado-2", "Novo Tempo", "Leite em po integral", "Itambe", 12.99)
    ])
  ]
};

function demoOffer(id, supermercadoId, supermercado, produto, marca, preco) {
  const validUntil = new Date();
  validUntil.setDate(validUntil.getDate() + 7);
  return { id, supermercadoId, supermercado, produto, marca, preco, imagemUrl: "", validaAte: validUntil.toISOString().slice(0, 10) };
}

function demoProduct(chave, nome, marca, categoria, apresentacaoQuantidade, apresentacaoUnidade, ofertas) {
  return { chave, nome, marca, categoria, imagemUrl: "", menorPreco: ofertas[0].preco, apresentacaoQuantidade, apresentacaoUnidade, mercados: ofertas.length, ofertas };
}

function newDemoList(nome = "Minha compra", cep = "") {
  return { id: crypto.randomUUID(), nome, cep, criadaEm: new Date().toISOString(), totalEstimado: 0, items: [] };
}

function withDemoTotal(list) {
  return { ...list, totalEstimado: list.items.reduce((total, item) => total + Number(item.subtotal), 0) };
}

const tokens = {
  get accessToken() { return localStorage.getItem("accessToken"); },
  set(value) {
    localStorage.setItem("accessToken", value.accessToken);
    localStorage.setItem("refreshToken", value.refreshToken);
  },
  clear() {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
  }
};

async function api(path, options = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(tokens.accessToken ? { Authorization: `Bearer ${tokens.accessToken}` } : {}),
      ...(options.headers || {})
    }
  });
  if (!response.ok) {
    const error = await response.json().catch(() => null);
    throw new Error(error?.message || "Nao foi possivel completar a acao.");
  }
  return response.status === 204 ? null : response.json();
}

function App() {
  const [user, setUser] = useState(null);
  const [lists, setLists] = useState([]);
  const [active, setActive] = useState(null);
  const [catalog, setCatalog] = useState({ produtos: [], mercados: [], categorias: [] });
  const [view, setView] = useState("catalog");
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("");
  const [marketId, setMarketId] = useState("");
  const [compare, setCompare] = useState(null);
  const [showNewList, setShowNewList] = useState(false);
  const [busyOffer, setBusyOffer] = useState(null);
  const [message, setMessage] = useState("");
  const [demoMode, setDemoMode] = useState(false);
  const [loading, setLoading] = useState(true);
  const [showOnboarding, setShowOnboarding] = useState(localStorage.getItem("onboardingDone") !== "true");

  useEffect(() => {
    if ("serviceWorker" in navigator) navigator.serviceWorker.register("/sw.js");
    const params = new URLSearchParams(window.location.search);
    if (window.location.pathname === "/auth/callback" && params.get("accessToken")) {
      tokens.set({ accessToken: params.get("accessToken"), refreshToken: params.get("refreshToken") });
      window.history.replaceState({}, "", "/");
    }
    bootstrap();
  }, []);

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: "auto" });
  }, [view]);

  async function bootstrap() {
    try {
      if (localStorage.getItem("localDemo") === "true") {
        startLocalDemo();
        return;
      }
      if (!tokens.accessToken) return;
      const [me, savedLists, currentCatalog] = await Promise.all([api("/me"), api("/lists"), api("/catalog")]);
      setUser(me);
      setLists(savedLists);
      setActive(savedLists[0] || null);
      setCatalog(currentCatalog);
      setShowOnboarding(!me.onboardingConcluido && localStorage.getItem("onboardingDone") !== "true");
    } catch {
      tokens.clear();
    } finally {
      setLoading(false);
    }
  }

  async function loginDemo() {
    if (["localhost", "127.0.0.1"].includes(window.location.hostname)) {
      startLocalDemo();
      return;
    }
    try {
      setLoading(true);
      const auth = await api("/auth/dev-login", { method: "POST" });
      tokens.set(auth);
      const [savedLists, currentCatalog] = await Promise.all([api("/lists"), api("/catalog")]);
      setUser(auth.user);
      setLists(savedLists);
      setActive(savedLists[0] || null);
      setCatalog(currentCatalog);
    } catch {
      startLocalDemo();
    } finally {
      setLoading(false);
    }
  }

  function startLocalDemo() {
    const list = newDemoList();
    localStorage.setItem("localDemo", "true");
    setDemoMode(true);
    setUser({ nome: "Visitante", onboardingConcluido: true });
    setLists([list]);
    setActive(list);
    setCatalog(DEMO_CATALOG);
    setShowOnboarding(false);
    setLoading(false);
  }

  async function finishOnboarding() {
    localStorage.setItem("onboardingDone", "true");
    setShowOnboarding(false);
    if (user) setUser(await api("/me/onboarding?completed=true", { method: "PATCH" }));
  }

  async function createList(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    if (demoMode) {
      const list = newDemoList(form.get("nome"), form.get("cep"));
      setLists((current) => [list, ...current]);
      setActive(list);
      setShowNewList(false);
      setView("list");
      event.currentTarget.reset();
      return list;
    }
    const list = await api("/lists", {
      method: "POST",
      body: JSON.stringify({ nome: form.get("nome"), cep: form.get("cep") })
    });
    setLists((current) => [list, ...current]);
    setActive(list);
    setShowNewList(false);
    setView("list");
    event.currentTarget.reset();
    return list;
  }

  async function ensureList() {
    if (active) return active;
    if (demoMode) {
      const list = newDemoList();
      setLists((current) => [list, ...current]);
      setActive(list);
      return list;
    }
    const list = await api("/lists", {
      method: "POST",
      body: JSON.stringify({ nome: "Minha compra", cep: "" })
    });
    setLists((current) => [list, ...current]);
    setActive(list);
    return list;
  }

  async function addOffer(offer) {
    try {
      setBusyOffer(offer.id);
      const list = await ensureList();
      if (demoMode) {
        const product = catalog.produtos.find((item) => item.ofertas.some((option) => option.id === offer.id));
        const existing = list.items.find((item) => item.ofertaId === offer.id);
        const items = existing
          ? list.items.map((item) => item.id === existing.id
            ? { ...item, quantidade: Number(item.quantidade) + 1, subtotal: Number(item.precoEstimado) * (Number(item.quantidade) + 1) }
            : item)
          : [...list.items, {
              id: crypto.randomUUID(),
              nome: product.nome,
              categoria: product.categoria,
              quantidade: 1,
              unidadeMedida: "un",
              precoEstimado: offer.preco,
              subtotal: offer.preco,
              imagemUrl: offer.imagemUrl || product.imagemUrl,
              fontePreco: offer.supermercado,
              mercadoMaisBarato: offer.supermercado,
              comprado: false,
              ofertaId: offer.id,
              apresentacaoQuantidade: product.apresentacaoQuantidade,
              apresentacaoUnidade: product.apresentacaoUnidade,
              ofertaValidaAte: offer.validaAte
            }];
        const updated = withDemoTotal({ ...list, items });
        syncList(updated);
        setMessage(`${offer.produto} adicionado a ${updated.nome}`);
        window.setTimeout(() => setMessage(""), 2600);
        return;
      }
      const updated = await api(`/lists/${list.id}/items/from-offer`, {
        method: "POST",
        body: JSON.stringify({ offerId: offer.id, quantidade: 1 })
      });
      syncList(updated);
      setMessage(`${offer.produto} adicionado a ${updated.nome}`);
      window.setTimeout(() => setMessage(""), 2600);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusyOffer(null);
    }
  }

  async function updateItem(item, patch) {
    if (demoMode) {
      const items = active.items.map((current) => {
        if (current.id !== item.id) return current;
        const updated = { ...current, ...patch };
        return { ...updated, subtotal: Number(updated.precoEstimado) * Number(updated.quantidade) };
      });
      syncList(withDemoTotal({ ...active, items }));
      return;
    }
    const updated = await api(`/lists/${active.id}/items/${item.id}`, {
      method: "PATCH",
      body: JSON.stringify(patch)
    });
    syncList(updated);
  }

  async function removeItem(item) {
    if (demoMode) {
      syncList(withDemoTotal({ ...active, items: active.items.filter((current) => current.id !== item.id) }));
      return;
    }
    syncList(await api(`/lists/${active.id}/items/${item.id}`, { method: "DELETE" }));
  }

  async function duplicate(list) {
    if (demoMode) {
      const copy = withDemoTotal({ ...list, id: crypto.randomUUID(), nome: `${list.nome} - copia`, criadaEm: new Date().toISOString(), items: list.items.map((item) => ({ ...item, id: crypto.randomUUID(), comprado: false })) });
      setLists((current) => [copy, ...current]);
      setActive(copy);
      setView("list");
      return;
    }
    const copy = await api(`/lists/${list.id}/duplicate`, { method: "POST" });
    setLists((current) => [copy, ...current]);
    setActive(copy);
    setView("list");
  }

  function syncList(updated) {
    setActive(updated);
    setLists((current) => {
      const exists = current.some((list) => list.id === updated.id);
      return exists ? current.map((list) => list.id === updated.id ? updated : list) : [updated, ...current];
    });
  }

  const visibleProducts = useMemo(() => {
    const term = normalize(search);
    return catalog.produtos
      .filter((product) => !category || product.categoria === category)
      .map((product) => {
        const ofertas = product.ofertas.filter((offer) => !marketId || offer.supermercadoId === marketId);
        if (!ofertas.length) return null;
        const cheapest = ofertas[0];
        return {
          ...product,
          ofertas,
          menorPreco: cheapest.preco,
          imagemUrl: cheapest.imagemUrl || product.imagemUrl,
          mercados: new Set(ofertas.map((offer) => offer.supermercadoId)).size
        };
      })
      .filter(Boolean)
      .filter((product) => !term || normalize(`${product.nome} ${product.marca || ""} ${product.categoria || ""}`).includes(term))
      .sort((a, b) => Number(a.menorPreco) - Number(b.menorPreco) || a.nome.localeCompare(b.nome, "pt-BR"));
  }, [catalog, search, category, marketId]);

  if (loading) return <Splash />;
  if (showOnboarding) return <Onboarding onDone={finishOnboarding} />;
  if (!user) return <Login onDemo={loginDemo} />;

  return (
    <div className="app-shell">
      <header className="app-header">
        <button className="brand" onClick={() => setView("catalog")} aria-label="Ir para produtos">
          <span className="brand-mark"><ShoppingBasket size={22} /></span>
          <span><strong>Lista Compras</strong><small>Ofertas em Boa Vista, RR</small></span>
        </button>
        <div className="header-actions">
          <button className="list-total" onClick={() => setView("list")}>
            <span>{active?.nome || "Minha lista"}</span>
            <strong>{currency.format(active?.totalEstimado || 0)}</strong>
          </button>
          <button className="icon-button" title="Sair" onClick={() => { tokens.clear(); localStorage.removeItem("localDemo"); setDemoMode(false); setUser(null); }}>
            <LogOut size={19} />
          </button>
        </div>
      </header>

      <main className="app-content">
        {view === "catalog" && (
          <Catalog
            catalog={catalog}
            products={visibleProducts}
            search={search}
            setSearch={setSearch}
            category={category}
            setCategory={setCategory}
            marketId={marketId}
            setMarketId={setMarketId}
            onAdd={addOffer}
            onCompare={setCompare}
            busyOffer={busyOffer}
          />
        )}
        {view === "list" && (
          <ListView
            active={active}
            lists={lists}
            showNewList={showNewList}
            setShowNewList={setShowNewList}
            onCreate={createList}
            onSelect={setActive}
            onUpdate={updateItem}
            onRemove={removeItem}
            onBrowse={() => setView("catalog")}
          />
        )}
        {view === "history" && <HistoryView lists={lists} active={active} onOpen={(list) => { setActive(list); setView("list"); }} onDuplicate={duplicate} />}
      </main>

      <nav className="bottom-nav" aria-label="Navegacao principal">
        <NavButton active={view === "catalog"} icon={<PackageSearch />} label="Produtos" onClick={() => setView("catalog")} />
        <NavButton active={view === "list"} icon={<ListChecks />} label="Minha lista" badge={active?.items?.length || 0} onClick={() => setView("list")} />
        <NavButton active={view === "history"} icon={<History />} label="Historico" onClick={() => setView("history")} />
      </nav>

      {compare && <CompareModal product={compare} onAdd={addOffer} busyOffer={busyOffer} onClose={() => setCompare(null)} />}
      {message && <div className="toast" role="status">{message}</div>}
    </div>
  );
}

function Catalog({ catalog, products, search, setSearch, category, setCategory, marketId, setMarketId, onAdd, onCompare, busyOffer }) {
  const selectedMarket = catalog.mercados.find((market) => market.id === marketId);
  return (
    <>
      <section className="catalog-heading">
        <div>
          <p className="eyebrow">Ofertas validas hoje</p>
          <h1>Escolha seus produtos pelo menor preco</h1>
          <p>Compare mercados e monte sua compra com as ofertas disponiveis agora.</p>
        </div>
        <div className="search-box">
          <Search size={19} />
          <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar arroz, leite, carne..." aria-label="Buscar produtos" />
          {search && <button title="Limpar busca" onClick={() => setSearch("")}><X size={17} /></button>}
        </div>
      </section>

      <section className="market-strip" aria-label="Mercados">
        <button className={!marketId ? "market-filter active" : "market-filter"} onClick={() => setMarketId("")}>
          <span className="market-icon"><Store size={20} /></span>
          <span><strong>Todos</strong><small>{catalog.mercados.length} mercados</small></span>
        </button>
        {catalog.mercados.map((market) => (
          <button key={market.id} className={marketId === market.id ? "market-filter active" : "market-filter"} onClick={() => setMarketId(market.id === marketId ? "" : market.id)}>
            <MarketAvatar market={market} />
            <span><strong>{market.nome}</strong><small>{market.ofertas} ofertas</small></span>
          </button>
        ))}
      </section>

      <div className="category-strip">
        <button className={!category ? "chip active" : "chip"} onClick={() => setCategory("")}>Todos</button>
        {catalog.categorias.map((item) => <button key={item} className={category === item ? "chip active" : "chip"} onClick={() => setCategory(item === category ? "" : item)}>{item}</button>)}
      </div>

      <div className="result-title">
        <div><h2>{selectedMarket?.nome || category || "Todas as ofertas"}</h2><span>{products.length} produtos encontrados</span></div>
      </div>

      {products.length ? (
        <section className="product-grid">
          {products.map((product) => <ProductCard key={product.chave} product={product} onAdd={onAdd} onCompare={onCompare} busy={busyOffer === product.ofertas[0].id} />)}
        </section>
      ) : <Empty icon={<PackageSearch />} title="Nenhuma oferta encontrada" text="Tente outro produto, categoria ou mercado." />}
    </>
  );
}

function ProductCard({ product, onAdd, onCompare, busy }) {
  const offer = product.ofertas[0];
  return (
    <article className="product-card">
      <ProductImage src={product.imagemUrl} name={product.nome} />
      <div className="product-body">
        <div className="product-copy">
          <small>{product.categoria || "Mercado"}</small>
          <h3>{product.nome}</h3>
          <p>{product.marca || "Produto fresco"} · {presentation(product)}</p>
        </div>
        <div className="price-line">
          <span>A partir de</span>
          <strong>{currency.format(product.menorPreco)}</strong>
        </div>
        <div className="cheapest"><Store size={15} /><span>{offer.supermercado}</span></div>
        <button className="primary add-button" disabled={busy} onClick={() => onAdd(offer)}>
          <Plus size={18} /> {busy ? "Adicionando..." : "Adicionar"}
        </button>
        <button className="compare-button" onClick={() => onCompare(product)}>
          {product.mercados > 1 ? `Comparar ${product.mercados} mercados` : "Ver oferta"} <ChevronRight size={16} />
        </button>
      </div>
    </article>
  );
}

function ListView({ active, lists, showNewList, setShowNewList, onCreate, onSelect, onUpdate, onRemove, onBrowse }) {
  return (
    <section className="list-page">
      <div className="page-title">
        <div><p className="eyebrow">Sua compra</p><h1>{active?.nome || "Minha lista"}</h1><p>{active ? `${active.items.length} itens escolhidos em ofertas validas` : "Crie uma lista e comece a escolher produtos."}</p></div>
        <button className="secondary" onClick={() => setShowNewList(!showNewList)}><Plus size={18} /> Nova lista</button>
      </div>

      {showNewList && (
        <form className="new-list-form" onSubmit={onCreate}>
          <label>Nome da lista<input name="nome" placeholder="Compras da semana" required autoFocus /></label>
          <label>CEP<input name="cep" placeholder="69300-000" inputMode="numeric" /></label>
          <button className="primary" type="submit">Criar lista</button>
        </form>
      )}

      {lists.length > 1 && (
        <div className="list-switcher">
          {lists.map((list) => <button key={list.id} className={list.id === active?.id ? "chip active" : "chip"} onClick={() => onSelect(list)}>{list.nome}</button>)}
        </div>
      )}

      {!active || !active.items.length ? (
        <Empty icon={<ShoppingBasket />} title="Sua lista esta vazia" text="Encontre ofertas validas e adicione os produtos que deseja comprar." action={<button className="primary" onClick={onBrowse}>Ver produtos</button>} />
      ) : (
        <div className="shopping-layout">
          <div className="shopping-items">
            {active.items.map((item) => (
              <article className={item.comprado ? "shopping-row checked" : "shopping-row"} key={item.id}>
                <button className="check" title="Marcar como comprado" onClick={() => onUpdate(item, { comprado: !item.comprado })}>{item.comprado && <Check size={16} />}</button>
                <ProductImage src={item.imagemUrl} name={item.nome} compact />
                <div className="item-copy">
                  <h3>{item.nome}</h3>
                  <p>{item.apresentacaoQuantidade ? `${formatQuantity(item.apresentacaoQuantidade)} ${item.apresentacaoUnidade}` : item.unidadeMedida}</p>
                  <span><Store size={14} /> {item.mercadoMaisBarato || item.fontePreco}</span>
                </div>
                <div className="quantity-control">
                  <button title="Diminuir" disabled={Number(item.quantidade) <= 1} onClick={() => onUpdate(item, { quantidade: Number(item.quantidade) - 1 })}><Minus size={16} /></button>
                  <span>{formatQuantity(item.quantidade)}</span>
                  <button title="Aumentar" onClick={() => onUpdate(item, { quantidade: Number(item.quantidade) + 1 })}><Plus size={16} /></button>
                </div>
                <div className="item-price"><span>{currency.format(item.precoEstimado)} cada</span><strong>{currency.format(item.subtotal)}</strong></div>
                <button className="trash-button" title="Remover" onClick={() => onRemove(item)}><Trash2 size={18} /></button>
              </article>
            ))}
          </div>
          <aside className="order-summary">
            <p>Resumo da lista</p>
            <div><span>Itens</span><strong>{active.items.reduce((sum, item) => sum + Number(item.quantidade), 0)}</strong></div>
            <div className="summary-total"><span>Total estimado</span><strong>{currency.format(active.totalEstimado)}</strong></div>
            <small>O valor considera as ofertas selecionadas e pode mudar no mercado.</small>
            <button className="secondary wide" onClick={onBrowse}>Adicionar mais produtos</button>
          </aside>
        </div>
      )}
    </section>
  );
}

function HistoryView({ lists, active, onOpen, onDuplicate }) {
  return (
    <section>
      <div className="page-title"><div><p className="eyebrow">Listas salvas</p><h1>Historico de compras</h1><p>Abra uma compra anterior ou duplique para comecar de novo.</p></div></div>
      {lists.length ? <div className="history-list">{lists.map((list) => (
        <article className={list.id === active?.id ? "history-card active" : "history-card"} key={list.id}>
          <button className="history-main" onClick={() => onOpen(list)}>
            <span className="history-icon"><ListChecks size={21} /></span>
            <span><strong>{list.nome}</strong><small>{list.items.length} itens · {formatDate(list.criadaEm)}</small></span>
          </button>
          <strong>{currency.format(list.totalEstimado)}</strong>
          <button className="icon-button" title="Duplicar lista" onClick={() => onDuplicate(list)}><Copy size={18} /></button>
        </article>
      ))}</div> : <Empty icon={<History />} title="Nenhuma lista salva" text="Suas compras aparecerao aqui." />}
    </section>
  );
}

function CompareModal({ product, onAdd, busyOffer, onClose }) {
  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <section className="compare-modal" role="dialog" aria-modal="true" aria-label={`Ofertas de ${product.nome}`} onMouseDown={(event) => event.stopPropagation()}>
        <header>
          <div><small>Comparar precos</small><h2>{product.nome}</h2><p>{presentation(product)}</p></div>
          <button className="icon-button" title="Fechar" onClick={onClose}><X size={19} /></button>
        </header>
        <div className="offer-list">
          {product.ofertas.map((offer, index) => (
            <article className="offer-row" key={offer.id}>
              <MarketAvatar market={{ nome: offer.supermercado, logoUrl: offer.supermercadoLogoUrl }} />
              <div><strong>{offer.supermercado}</strong><small>Valido ate {formatLocalDate(offer.validaAte)}</small>{index === 0 && <span className="best-label">Menor preco</span>}</div>
              <b>{currency.format(offer.preco)}</b>
              <button className="primary" disabled={busyOffer === offer.id} onClick={() => onAdd(offer)}><Plus size={17} /> Adicionar</button>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}

function ProductImage({ src, name, compact = false }) {
  const [failed, setFailed] = useState(false);
  return (
    <div className={compact ? "product-image compact" : "product-image"}>
      {src && !failed ? <img src={assetUrl(src)} alt={name} loading="lazy" onError={() => setFailed(true)} /> : <ShoppingBasket size={compact ? 22 : 34} />}
    </div>
  );
}

function MarketAvatar({ market }) {
  const [failed, setFailed] = useState(false);
  return (
    <span className="market-icon">
      {market.logoUrl && !failed
        ? <img src={assetUrl(market.logoUrl)} alt={`Logo ${market.nome}`} loading="lazy" onError={() => setFailed(true)} />
        : initials(market.nome)}
    </span>
  );
}

function assetUrl(value) {
  if (!value || /^(?:https?:|data:|blob:)/i.test(value)) return value;
  return `${BACKEND_URL.replace(/\/$/, "")}/${String(value).replace(/^\//, "")}`;
}

function Empty({ icon, title, text, action }) {
  return <div className="empty-state">{icon}<h2>{title}</h2><p>{text}</p>{action}</div>;
}

function NavButton({ active, icon, label, badge, onClick }) {
  return <button className={active ? "active" : ""} onClick={onClick}><span>{icon}{badge > 0 && <b>{badge}</b>}</span><small>{label}</small></button>;
}

function Splash() {
  return <main className="center"><span className="brand-mark large"><ShoppingBasket size={30} /></span><h1>Lista Compras</h1><p>Carregando as melhores ofertas...</p></main>;
}

function Onboarding({ onDone }) {
  const slides = useMemo(() => [
    ["Ofertas validas perto de voce", "Veja produtos de supermercados da sua regiao em um unico lugar."],
    ["Compare antes de escolher", "Encontre rapidamente o menor preco e confira as opcoes de cada mercado."],
    ["Monte sua compra", "Adicione ofertas reais a lista e acompanhe o total antes de sair de casa."]
  ], []);
  const [index, setIndex] = useState(0);
  return (
    <main className="onboarding">
      <button className="skip" onClick={onDone}>Pular</button>
      <span className="brand-mark large">{index === 1 ? <Store size={30} /> : <ShoppingBasket size={30} />}</span>
      <h1>{slides[index][0]}</h1>
      <p>{slides[index][1]}</p>
      <div className="dots">{slides.map((_, dot) => <span className={dot === index ? "on" : ""} key={dot} />)}</div>
      <button className="primary wide" onClick={() => index === slides.length - 1 ? onDone() : setIndex(index + 1)}>{index === slides.length - 1 ? "Explorar ofertas" : "Continuar"}</button>
    </main>
  );
}

function Login({ onDemo }) {
  return (
    <main className="login">
      <section>
        <span className="brand-mark large"><ShoppingBasket size={30} /></span>
        <h1>Lista Compras</h1>
        <p>Compare ofertas de supermercados e monte uma lista que cabe no seu bolso.</p>
        <a className="primary wide" href={`${BACKEND_URL}/oauth2/authorization/google`}>Entrar com Google</a>
        <a className="secondary wide" href={`${BACKEND_URL}/oauth2/authorization/facebook`}>Entrar com Facebook</a>
        <button className="text-button wide" onClick={onDemo}>Continuar em modo demo</button>
      </section>
    </main>
  );
}

function presentation(product) {
  return `${formatQuantity(product.apresentacaoQuantidade)} ${product.apresentacaoUnidade || "un"}`;
}

function formatQuantity(value) {
  return Number(value || 0).toLocaleString("pt-BR", { maximumFractionDigits: 3 });
}

function formatDate(value) {
  return new Date(value).toLocaleDateString("pt-BR");
}

function formatLocalDate(value) {
  if (!value) return "";
  const [year, month, day] = value.split("-");
  return `${day}/${month}/${year}`;
}

function normalize(value) {
  return String(value || "").normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
}

function initials(name) {
  return String(name || "M").split(/\s+/).slice(0, 2).map((part) => part[0]).join("").toUpperCase();
}

createRoot(document.getElementById("root")).render(<App />);
