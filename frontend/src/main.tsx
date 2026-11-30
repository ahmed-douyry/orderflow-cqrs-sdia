import { useCallback, useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  ArrowDownLeft,
  ArrowRight,
  ArrowUpRight,
  Box,
  Check,
  ChevronDown,
  ChevronRight,
  Clock3,
  LayoutDashboard,
  LogOut,
  Package,
  Plus,
  RefreshCw,
  Search,
  ShoppingBag,
  Users,
  X,
  Radio,
  Layers,
  Menu,
  AlertCircle,
} from "lucide-react";
import { api, auth, initializeAuth } from "./auth";
import type {
  Customer,
  Category,
  Product,
  Order,
  Window,
  Status,
  ProductState,
} from "./types";
import { money, statuses, states, transitions } from "./types";
import "./style.css";
const localDate = (d = new Date()) =>
  [
    d.getFullYear(),
    String(d.getMonth() + 1).padStart(2, "0"),
    String(d.getDate()).padStart(2, "0"),
  ].join("-");
type Page =
  | "overview"
  | "orders"
  | "customers"
  | "products"
  | "categories"
  | "analytics";
type Modal =
  | { kind: "customer"; item?: Customer }
  | { kind: "category" }
  | { kind: "product" }
  | { kind: "order" }
  | { kind: "detail"; item: Order }
  | { kind: "stock"; item: Product };
const pages: [Page, string, typeof Box][] = [
  ["overview", "Vue d’ensemble", LayoutDashboard],
  ["orders", "Commandes", ShoppingBag],
  ["customers", "Clients", Users],
  ["products", "Produits", Package],
  ["categories", "Catégories", Layers],
  ["analytics", "Activité en direct", Radio],
];
function App() {
  const closeModal = useCallback(() => setModal(null), []);
  const [ready, setReady] = useState(false),
    [logged, setLogged] = useState(false),
    [authError, setAuthError] = useState("");
  const [page, setPage] = useState<Page>("overview"),
    [search, setSearch] = useState(""),
    [mobile, setMobile] = useState(false);
  const [customers, setCustomers] = useState<Customer[]>([]),
    [categories, setCategories] = useState<Category[]>([]),
    [products, setProducts] = useState<Product[]>([]),
    [orders, setOrders] = useState<Order[]>([]),
    [windows, setWindows] = useState<Window[]>([]);
  const [loading, setLoading] = useState(false),
    [error, setError] = useState(""),
    [analyticsError, setAnalyticsError] = useState(""),
    [toast, setToast] = useState(""),
    [modal, setModal] = useState<Modal | null>(null),
    [filter, setFilter] = useState("ALL");
  const admin = auth.hasRealmRole("ADMIN");
  useEffect(() => {
    initializeAuth()
      .then((ok) => {
        setLogged(ok);
        setReady(true);
      })
      .catch((e) => {
        setAuthError(`Connexion à Keycloak impossible : ${e.message}`);
        setReady(true);
      });
    auth.onTokenExpired = () => {
      auth.updateToken(30).catch(() => setLogged(false));
    };
  }, []);
  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [c, g, p, o] = await Promise.all([
        api<Customer[]>("queries/customers"),
        api<Category[]>("queries/categories"),
        api<Product[]>("queries/products"),
        api<Order[]>("queries/orders"),
      ]);
      setCustomers(c);
      setCategories(g);
      setProducts(p);
      setOrders(o.sort((a, b) => b.createdAt.localeCompare(a.createdAt)));
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  }, []);
  const loadWindows = useCallback(async () => {
    try {
      setWindows(await api<Window[]>("analytics/windows"));
      setAnalyticsError("");
    } catch (e) {
      setAnalyticsError((e as Error).message);
    }
  }, []);
  useEffect(() => {
    if (!logged) return;
    void load();
    void loadWindows();
    const timer = setInterval(() => void loadWindows(), 3000);
    return () => clearInterval(timer);
  }, [logged, load, loadWindows]);
  useEffect(() => {
    if (!toast) return;
    const t = setTimeout(() => setToast(""), 5000);
    return () => clearTimeout(t);
  }, [toast]);
  const mutate = async (path: string, body: unknown, method = "POST") =>
    api<{ id: string }>(`commands/${path}`, {
      method,
      body: JSON.stringify(body),
    });
  const afterSave = async (
    id: string,
    kind: string,
    expected: Record<string, unknown> = {},
  ) => {
    setModal(null);
    setToast("Commande acceptée. Synchronisation de la vue…");
    let projected = false;
    for (let i = 0; i < 20; i++) {
      await new Promise((r) => setTimeout(r, 500));
      try {
        const view = await api<Record<string, unknown>>(
          `queries/${kind}/${id}`,
        );
        if (Object.entries(expected).every(([k, v]) => view[k] === v)) {
          projected = true;
          break;
        }
      } catch {
        /* projection asynchrone */
      }
    }
    await load();
    void loadWindows();
    setToast(
      projected
        ? "Modifications enregistrées."
        : "Commande acceptée ; la projection est encore en cours. Actualisez dans quelques instants.",
    );
  };
  const title = pages.find((p) => p[0] === page)![1];
  const match = (...values: string[]) =>
    values.join(" ").toLocaleLowerCase().includes(search.toLocaleLowerCase());
  const visibleOrders = orders.filter(
    (o) =>
      match(o.id, o.customerName, statuses[o.status]) &&
      (filter === "ALL" || o.status === filter),
  );
  const turnover = orders
    .filter((o) => o.status !== "ABANDONED")
    .reduce((sum, o) => sum + o.total, 0);
  const pending = orders.filter(
    (o) => !["DELIVERED", "ABANDONED"].includes(o.status),
  ).length;
  const go = (p: Page) => {
    setPage(p);
    setSearch("");
    setFilter("ALL");
    setMobile(false);
  };
  if (!ready)
    return (
      <div className="splash">
        <div className="brand-mark">
          <Box />
        </div>
        <p>Ouverture de votre espace…</p>
      </div>
    );
  if (!logged)
    return (
      <main className="login">
        <section>
          <div className="login-brand">
            <Box /> OrderFlow<span>SDIA</span>
          </div>
          <p className="eyebrow">L’ESPACE DE VOS OPÉRATIONS</p>
          <h1>
            Chaque commande.
            <br />
            <em>Au bon endroit.</em>
          </h1>
          <p className="intro">
            Du catalogue à la livraison, gardez une vue claire sur vos clients,
            vos produits et vos commandes.
          </p>
          <button className="primary" onClick={() => void auth.login()}>
            Se connecter <ArrowRight size={18} />
          </button>
          {authError && (
            <p role="alert" className="login-error">
              {authError}
            </p>
          )}
          <footer>EXAMEN BLANC · SYSTÈMES DISTRIBUÉS · 2026 / 27</footer>
        </section>
        <aside className="login-art">
          <div className="orbit">
            <Box size={68} />
          </div>
          <div className="art-label">
            <span>01 — 06</span>
            <h2>
              Une vue sur
              <br />
              tout le parcours.
            </h2>
            <p>Clients → Produits → Commandes → Livraison</p>
          </div>
        </aside>
      </main>
    );
  return (
    <div className="shell">
      <aside className={`sidebar ${mobile ? "open" : ""}`}>
        <a
          href="#"
          className="brand"
          onClick={(e) => {
            e.preventDefault();
            go("overview");
          }}
        >
          <span className="brand-mark">
            <Box size={23} />
          </span>
          OrderFlow<span className="brand-dot">.</span>
        </a>
        <div className="workspace">
          <span className="workspace-icon">S</span>
          <div>
            Workspace SDIA<small>Gestion commerciale</small>
          </div>
          <ChevronDown size={14} />
        </div>
        <p className="nav-label">ESPACE DE TRAVAIL</p>
        <nav>
          {pages.map(([id, label, Icon]) => (
            <button
              key={id}
              className={page === id ? "selected" : ""}
              onClick={() => go(id)}
            >
              <Icon size={18} />
              {label}
              {id === "orders" && (
                <span className="nav-count">{orders.length}</span>
              )}
              {id === "analytics" && <span className="live-dot" />}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="edition">
            <span className="live-dot" />
            <span>Édition SDIA</span>
            <small>2026 / 27</small>
          </div>
          <button
            className="profile"
            aria-label="Se déconnecter"
            title="Se déconnecter"
            onClick={() => void auth.logout({ redirectUri: location.origin })}
          >
            <span className="avatar">
              {
                String(
                  auth.tokenParsed?.given_name ||
                    auth.tokenParsed?.preferred_username ||
                    "U",
                )[0]
              }
            </span>
            <div>
              {auth.tokenParsed?.given_name ||
                auth.tokenParsed?.preferred_username}
              <small>{admin ? "Administrateur" : "Consultation"}</small>
            </div>
            <LogOut size={17} />
          </button>
        </div>
      </aside>
      <div className="content">
        <header className="topbar">
          <button
            className="icon mobile-menu"
            aria-label="Ouvrir le menu"
            onClick={() => setMobile(!mobile)}
          >
            <Menu />
          </button>
          <div className="breadcrumb">
            Workspace SDIA <ChevronRight size={14} />
            <strong>{title}</strong>
          </div>
          <div className="top-right">
            <span className="today">
              {new Intl.DateTimeFormat("fr-MA", {
                day: "numeric",
                month: "long",
                year: "numeric",
              }).format(new Date())}
            </span>
            <span className="role">{admin ? "ADMIN" : "USER"}</span>
          </div>
        </header>
        <main>
          <div className="page-heading">
            <div>
              <p className="eyebrow">VOTRE ACTIVITÉ, EN CLAIR</p>
              <h1>{title}</h1>
              <p className="subtitle">
                {page === "overview"
                  ? "Un regard sur vos opérations et les commandes à suivre."
                  : page === "orders"
                    ? "Suivez chaque commande, de sa création à sa livraison."
                    : page === "customers"
                      ? "Les contacts et les adresses de vos clients."
                      : page === "products"
                        ? "Votre catalogue, vos disponibilités et vos stocks."
                        : page === "categories"
                          ? "Organisez les produits de votre catalogue."
                          : "Nombre et montant des commandes créées, par fenêtre de 5 secondes."}
              </p>
            </div>
            <div className="heading-actions">
              <button
                className="secondary"
                onClick={() => {
                  void load();
                  void loadWindows();
                }}
                disabled={loading}
              >
                <RefreshCw size={16} className={loading ? "spin" : ""} />
                Actualiser
              </button>
              {admin && (
                <button
                  className="primary"
                  onClick={() =>
                    setModal({
                      kind:
                        page === "customers"
                          ? "customer"
                          : page === "products"
                            ? "product"
                            : page === "categories"
                              ? "category"
                              : "order",
                    })
                  }
                >
                  <Plus size={17} />
                  {page === "customers"
                    ? "Nouveau client"
                    : page === "products"
                      ? "Nouveau produit"
                      : page === "categories"
                        ? "Nouvelle catégorie"
                        : "Nouvelle commande"}
                </button>
              )}
            </div>
          </div>
          {error && (
            <div className="alert" role="alert">
              <AlertCircle size={18} />
              {error}
              <button onClick={() => void load()}>Réessayer</button>
            </div>
          )}
          {(page === "overview" || page === "analytics") && (
            <div className="stats">
              <Metric
                label="COMMANDES"
                value={String(orders.length)}
                sub="Toutes les commandes"
                Icon={ShoppingBag}
              />
              <Metric
                label="MONTANT ENGAGÉ"
                value={money(turnover)}
                sub="Hors commandes abandonnées"
                Icon={ArrowUpRight}
              />
              <Metric
                label="À TRAITER"
                value={String(pending)}
                sub="Commandes en cours"
                Icon={Clock3}
              />
              <Metric
                label="CLIENTS"
                value={String(customers.length)}
                sub={`${products.length} produits au catalogue`}
                Icon={Users}
              />
            </div>
          )}
          {page === "overview" && (
            <div className="section-heading">
              <div>
                <h2>
                  Dernières commandes{" "}
                  <span className="count">{orders.length}</span>
                </h2>
                <p>Les derniers mouvements de votre activité.</p>
              </div>
              <button className="text-button" onClick={() => go("orders")}>
                Toutes les commandes <ArrowRight size={16} />
              </button>
            </div>
          )}
          {(page === "overview" || page === "orders") && (
            <section className="panel">
              <div className="table-toolbar">
                <div className="tabs">
                  {[
                    ["ALL", "Toutes"],
                    ["CREATED", "Créées"],
                    ["PREPARING", "En préparation"],
                    ["DELIVERED", "Livrées"],
                  ].map(([id, label]) => (
                    <button
                      key={id}
                      className={filter === id ? "active" : ""}
                      onClick={() => setFilter(id)}
                    >
                      {label}
                    </button>
                  ))}
                </div>
                <SearchBox
                  value={search}
                  set={setSearch}
                  placeholder="Rechercher une commande…"
                />
              </div>
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>COMMANDE</th>
                      <th>CLIENT</th>
                      <th>DATE</th>
                      <th>STATUT</th>
                      <th className="numeric">MONTANT</th>
                      <th />
                    </tr>
                  </thead>
                  <tbody>
                    {(page === "overview"
                      ? visibleOrders.slice(0, 6)
                      : visibleOrders
                    ).map((o) => (
                      <tr
                        key={o.id}
                        className="clickable"
                        onClick={() => setModal({ kind: "detail", item: o })}
                      >
                        <td>
                          <span className="order-code">
                            #{o.id.slice(0, 8).toUpperCase()}
                          </span>
                          <small>
                            {o.lines.length} article
                            {o.lines.length > 1 ? "s" : ""}
                          </small>
                        </td>
                        <td>
                          <div className="person">
                            <span className="mini-avatar">
                              {o.customerName.slice(0, 1)}
                            </span>
                            {o.customerName}
                          </div>
                        </td>
                        <td>
                          {new Date(o.createdAt).toLocaleDateString("fr-MA", {
                            day: "2-digit",
                            month: "short",
                          })}
                        </td>
                        <td>
                          <Badge value={o.status} label={statuses[o.status]} />
                        </td>
                        <td className="numeric amount">{money(o.total)}</td>
                        <td>
                          <button
                            className="icon"
                            aria-label={`Voir la commande ${o.id.slice(0, 8)}`}
                          >
                            <ArrowUpRight size={18} />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              {!visibleOrders.length && (
                <Empty
                  loading={loading}
                  text={
                    search || filter !== "ALL"
                      ? "Aucune commande correspondante."
                      : "Votre première commande commence ici."
                  }
                  action={admin ? () => setModal({ kind: "order" }) : undefined}
                  label="Créer une commande"
                />
              )}
              <div className="table-footer">
                {visibleOrders.length} commande
                {visibleOrders.length > 1 ? "s" : ""}
                <span>Montants en dirhams marocains · MAD</span>
              </div>
            </section>
          )}
          {page === "customers" && (
            <section className="panel">
              <div className="table-toolbar">
                <h2>
                  Répertoire <span className="count">{customers.length}</span>
                </h2>
                <SearchBox
                  value={search}
                  set={setSearch}
                  placeholder="Nom, email, téléphone…"
                />
              </div>
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>CLIENT</th>
                      <th>EMAIL</th>
                      <th>TÉLÉPHONE</th>
                      <th>ADRESSE</th>
                      <th />
                    </tr>
                  </thead>
                  <tbody>
                    {customers
                      .filter((c) => match(c.name, c.email, c.phone))
                      .map((c) => (
                        <tr key={c.id}>
                          <td>
                            <div className="person">
                              <span className="mini-avatar">{c.name[0]}</span>
                              <strong>{c.name}</strong>
                            </div>
                          </td>
                          <td>{c.email}</td>
                          <td>{c.phone}</td>
                          <td>{c.address}</td>
                          <td>
                            {admin && (
                              <button
                                className="text-button"
                                onClick={() =>
                                  setModal({ kind: "customer", item: c })
                                }
                              >
                                Modifier
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
              {!customers.length && (
                <Empty
                  loading={loading}
                  text="Ajoutez votre premier client."
                  action={
                    admin ? () => setModal({ kind: "customer" }) : undefined
                  }
                  label="Nouveau client"
                />
              )}
            </section>
          )}
          {page === "products" && (
            <section className="panel">
              <div className="table-toolbar">
                <h2>
                  Catalogue <span className="count">{products.length}</span>
                </h2>
                <SearchBox
                  value={search}
                  set={setSearch}
                  placeholder="Rechercher un produit…"
                />
              </div>
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>PRODUIT</th>
                      <th>CATÉGORIE</th>
                      <th>ÉTAT</th>
                      <th className="numeric">STOCK</th>
                      <th className="numeric">PRIX UNITAIRE</th>
                      <th />
                    </tr>
                  </thead>
                  <tbody>
                    {products
                      .filter((p) => match(p.name, states[p.state]))
                      .map((p) => (
                        <tr key={p.id}>
                          <td>
                            <div className="person">
                              <span className="product-icon">
                                <Package size={18} />
                              </span>
                              <strong>{p.name}</strong>
                            </div>
                          </td>
                          <td>
                            {categories.find((c) => c.id === p.categoryId)
                              ?.name || "—"}
                          </td>
                          <td>
                            <Badge value={p.state} label={states[p.state]} />
                          </td>
                          <td
                            className={`numeric ${p.stock < 5 ? "low-stock" : ""}`}
                          >
                            {p.stock} <span className="muted">unités</span>
                          </td>
                          <td className="numeric amount">{money(p.price)}</td>
                          <td>
                            {admin && (
                              <button
                                className="text-button"
                                onClick={() =>
                                  setModal({ kind: "stock", item: p })
                                }
                              >
                                Gérer
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
              {!products.length && (
                <Empty
                  loading={loading}
                  text="Votre catalogue est prêt à accueillir ses premiers produits."
                  action={
                    admin ? () => setModal({ kind: "product" }) : undefined
                  }
                  label="Nouveau produit"
                />
              )}
            </section>
          )}
          {page === "categories" && (
            <section className="panel">
              <div className="table-toolbar">
                <h2>
                  Catégories <span className="count">{categories.length}</span>
                </h2>
                <SearchBox
                  value={search}
                  set={setSearch}
                  placeholder="Rechercher une catégorie…"
                />
              </div>
              <div className="category-list">
                {categories
                  .filter((c) => match(c.name, c.description))
                  .map((c) => (
                    <article key={c.id}>
                      <div className="product-icon">
                        <Layers />
                      </div>
                      <div>
                        <h3>{c.name}</h3>
                        <p>{c.description}</p>
                      </div>
                      <span>
                        {products.filter((p) => p.categoryId === c.id).length}{" "}
                        produits
                      </span>
                    </article>
                  ))}
              </div>
              {!categories.length && (
                <Empty
                  loading={loading}
                  text="Créez une catégorie avant d’ajouter vos produits."
                  action={
                    admin ? () => setModal({ kind: "category" }) : undefined
                  }
                  label="Nouvelle catégorie"
                />
              )}
            </section>
          )}
          {(page === "overview" || page === "analytics") && (
            <section className="analytics-panel">
              <div className="section-heading">
                <div>
                  <p className="eyebrow">
                    <span className="live-dot" /> ACTIVITÉ EN DIRECT
                  </p>
                  <h2>Le rythme des commandes</h2>
                  <p>
                    Commandes créées · fenêtres de 5 secondes · actualisation
                    toutes les 3 secondes
                  </p>
                </div>
                <span className="live-badge">
                  {analyticsError ? "Connexion en attente" : "Kafka Streams"}
                </span>
              </div>
              {analyticsError ? (
                <div className="analytics-empty" role="status">
                  <Radio size={24} />
                  <p>{analyticsError}</p>
                </div>
              ) : windows.length ? (
                <>
                  <div
                    className="bar-chart"
                    aria-label="Nombre de commandes par fenêtre de 5 secondes"
                  >
                    {[...windows].reverse().map((w) => (
                      <div className="bar-column" key={w.start}>
                        <span>{w.count}</span>
                        <div
                          className="bar"
                          title={`${w.count} commandes · ${money(w.total)}`}
                          style={{
                            height: `${Math.max(8, (w.count / Math.max(...windows.map((v) => v.count))) * 115)}px`,
                          }}
                        />
                        <small>
                          {new Date(w.start).toLocaleTimeString("fr-MA", {
                            minute: "2-digit",
                            second: "2-digit",
                          })}
                        </small>
                      </div>
                    ))}
                  </div>
                  <div className="window-summary">
                    <span>
                      Dernière fenêtre ·{" "}
                      {new Date(windows[0].start).toLocaleTimeString("fr-MA")}
                    </span>
                    <strong>{windows[0].count} commandes</strong>
                    <strong>{money(windows[0].total)}</strong>
                  </div>
                </>
              ) : (
                <div className="analytics-empty">
                  <Radio size={24} />
                  <p>En attente de la première commande.</p>
                  <small>Les données apparaîtront ici dès sa création.</small>
                </div>
              )}
            </section>
          )}
          <footer className="main-footer">
            <span>
              <Box size={14} /> OrderFlow
            </span>
            <span>Examen blanc · Systèmes distribués · Master SDIA</span>
          </footer>
        </main>
      </div>
      {toast && (
        <div className="toast" role="status">
          <Check size={18} />
          {toast}
          <button
            className="icon"
            aria-label="Fermer la notification"
            onClick={() => setToast("")}
          >
            <X size={16} />
          </button>
        </div>
      )}
      {modal && (
        <ModalView
          modal={modal}
          close={closeModal}
          customers={customers}
          categories={categories}
          products={products}
          admin={admin}
          mutate={mutate}
          saved={afterSave}
        />
      )}
    </div>
  );
}
function Metric({
  label,
  value,
  sub,
  Icon,
}: {
  label: string;
  value: string;
  sub: string;
  Icon: typeof Box;
}) {
  return (
    <article className="metric">
      <div>
        {label}
        <Icon size={18} />
      </div>
      <strong>{value}</strong>
      <p>{sub}</p>
    </article>
  );
}
function SearchBox({
  value,
  set,
  placeholder,
}: {
  value: string;
  set: (v: string) => void;
  placeholder: string;
}) {
  return (
    <label className="search">
      <Search size={16} />
      <input
        aria-label={placeholder}
        placeholder={placeholder}
        value={value}
        onChange={(e) => set(e.target.value)}
      />
    </label>
  );
}
function Badge({ value, label }: { value: string; label: string }) {
  return (
    <span className={`badge ${value.toLowerCase()}`}>
      <i />
      {label}
    </span>
  );
}
function Empty({
  loading,
  text,
  action,
  label,
}: {
  loading: boolean;
  text: string;
  action?: () => void;
  label: string;
}) {
  return (
    <div className="empty">
      <ShoppingBag size={30} />
      <h3>{loading ? "Chargement des données…" : text}</h3>
      {action && !loading && (
        <button className="text-button" onClick={action}>
          {label}
          <ArrowRight size={16} />
        </button>
      )}
    </div>
  );
}
type ModalProps = {
  modal: Modal;
  close: () => void;
  customers: Customer[];
  categories: Category[];
  products: Product[];
  admin: boolean;
  mutate: (p: string, b: unknown, m?: string) => Promise<{ id: string }>;
  saved: (
    id: string,
    kind: string,
    expected?: Record<string, unknown>,
  ) => Promise<void>;
};
function ModalView({
  modal,
  close,
  customers,
  categories,
  products,
  admin,
  mutate,
  saved,
}: ModalProps) {
  const [busy, setBusy] = useState(false),
    [error, setError] = useState("");
  const [lines, setLines] = useState([
    { productId: "", quantity: 1, discount: 0 },
  ]);
  const [customerId, setCustomerId] = useState("");
  const title =
    modal.kind === "customer"
      ? modal.item
        ? "Modifier le client"
        : "Nouveau client"
      : modal.kind === "category"
        ? "Nouvelle catégorie"
        : modal.kind === "product"
          ? "Nouveau produit"
          : modal.kind === "order"
            ? "Nouvelle commande"
            : modal.kind === "stock"
              ? "Gérer le produit"
              : "Détail de la commande";
  useEffect(() => {
    const previous = document.activeElement as HTMLElement;
    const handler = (e: KeyboardEvent) => {
      if (e.key === "Escape" && !busy) close();
      if (e.key === "Tab") {
        const all = Array.from(
          document.querySelectorAll<HTMLElement>(
            ".modal button:not(:disabled),.modal input,.modal select,.modal textarea",
          ),
        );
        const first = all[0],
          last = all.at(-1);
        if (e.shiftKey && document.activeElement === first) {
          e.preventDefault();
          last?.focus();
        } else if (!e.shiftKey && document.activeElement === last) {
          e.preventDefault();
          first?.focus();
        }
      }
    };
    document.addEventListener("keydown", handler);
    document.body.style.overflow = "hidden";
    document
      .querySelector<HTMLElement>(".modal input,.modal select,.modal button")
      ?.focus();
    return () => {
      document.removeEventListener("keydown", handler);
      document.body.style.overflow = "";
      previous?.focus();
    };
  }, [busy, close]);
  const run = async (fn: () => Promise<void>) => {
    setBusy(true);
    setError("");
    try {
      await fn();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  };
  const submit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const data = new FormData(e.currentTarget),
      value = (k: string) => String(data.get(k) || "");
    void run(async () => {
      if (modal.kind === "customer") {
        const result = await mutate(
          modal.item ? `customers/${modal.item.id}` : "customers",
          {
            name: value("name"),
            address: value("address"),
            email: value("email"),
            phone: value("phone"),
          },
          modal.item ? "PUT" : "POST",
        );
        await saved(result.id, "customers", {
          name: value("name"),
          address: value("address"),
          email: value("email"),
          phone: value("phone"),
        });
      }
      if (modal.kind === "category") {
        const result = await mutate("categories", {
          name: value("name"),
          description: value("description"),
        });
        await saved(result.id, "categories");
      }
      if (modal.kind === "product") {
        const result = await mutate("products", {
          name: value("name"),
          categoryId: value("categoryId"),
          price: Number(value("price")),
          stock: Number(value("stock")),
          state: value("state"),
        });
        await saved(result.id, "products");
      }
      if (modal.kind === "order") {
        const result = await mutate("orders", {
          customerId,
          deliveryDate: value("deliveryDate"),
          deliveryAddress: value("deliveryAddress"),
          lines,
        });
        await saved(result.id, "orders");
      }
      if (modal.kind === "stock") {
        const delta = Number(value("delta"));
        if (delta) {
          const result = await mutate(
            `products/${modal.item.id}/stock`,
            { delta },
            "PATCH",
          );
          await saved(result.id, "products", {
            stock: modal.item.stock + delta,
          });
        } else {
          const result = await mutate(
            `products/${modal.item.id}/state`,
            { state: value("state") },
            "PATCH",
          );
          await saved(result.id, "products", { state: value("state") });
        }
      }
    });
  };
  const field = (
    label: string,
    name: string,
    type = "text",
    defaultValue = "",
    extra: Record<string, unknown> = {},
  ) => (
    <label className="field">
      {label}
      <input
        name={name}
        type={type}
        defaultValue={defaultValue}
        required
        {...extra}
      />
    </label>
  );
  return (
    <div
      className="modal-backdrop"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget && !busy) close();
      }}
    >
      <section
        className={`modal ${modal.kind === "order" || modal.kind === "detail" ? "wide" : ""}`}
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
      >
        <header>
          <div>
            <p className="eyebrow">ORDERFLOW</p>
            <h2 id="modal-title">{title}</h2>
          </div>
          <button
            className="icon"
            aria-label="Fermer"
            onClick={close}
            disabled={busy}
          >
            <X />
          </button>
        </header>
        {error && (
          <div className="alert" role="alert">
            {error}
          </div>
        )}
        {modal.kind === "detail" ? (
          <>
            <div className="order-detail-heading">
              <span className="order-code">
                #{modal.item.id.slice(0, 8).toUpperCase()}
              </span>
              <Badge
                value={modal.item.status}
                label={statuses[modal.item.status]}
              />
            </div>
            <div className="detail-grid">
              <div>
                <small>CLIENT</small>
                <strong>{modal.item.customerName}</strong>
              </div>
              <div>
                <small>LIVRAISON PRÉVUE</small>
                <strong>{modal.item.deliveryDate}</strong>
              </div>
              <div>
                <small>ADRESSE DE LIVRAISON</small>
                <strong>{modal.item.deliveryAddress}</strong>
              </div>
              <div>
                <small>COMMANDE CRÉÉE LE</small>
                <strong>
                  {new Date(modal.item.createdAt).toLocaleString("fr-MA")}
                </strong>
              </div>
            </div>
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>ARTICLE</th>
                    <th>QTÉ</th>
                    <th>PRIX</th>
                    <th>REMISE</th>
                    <th>TOTAL</th>
                  </tr>
                </thead>
                <tbody>
                  {modal.item.lines.map((l) => (
                    <tr key={l.id}>
                      <td>{l.productName}</td>
                      <td>{l.quantity}</td>
                      <td>{money(l.unitPrice)}</td>
                      <td>{l.discount * 100} %</td>
                      <td>
                        {money(
                          Math.round(
                            l.unitPrice * l.quantity * (1 - l.discount) * 100,
                          ) / 100,
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="order-total">
              <span>Total de la commande</span>
              <strong>{money(modal.item.total)}</strong>
            </div>
            {admin && (
              <div className="status-actions">
                {transitions[modal.item.status].map((s) => (
                  <button
                    disabled={busy}
                    className={
                      s === "ABANDONED" ? "secondary danger" : "primary"
                    }
                    key={s}
                    onClick={() =>
                      void run(async () => {
                        await mutate(
                          `orders/${modal.item.id}/status`,
                          { status: s },
                          "PATCH",
                        );
                        await saved(modal.item.id, "orders", { status: s });
                      })
                    }
                  >
                    {s === "ABANDONED"
                      ? "Abandonner"
                      : `Passer à « ${statuses[s]} »`}
                  </button>
                ))}
              </div>
            )}
          </>
        ) : (
          <form onSubmit={submit}>
            {modal.kind === "customer" && (
              <div className="form-grid">
                {field("Nom complet", "name", "text", modal.item?.name || "", {
                  maxLength: 200,
                })}
                {field("Email", "email", "email", modal.item?.email || "", {
                  maxLength: 254,
                })}
                {field("Téléphone", "phone", "tel", modal.item?.phone || "", {
                  maxLength: 50,
                })}
                {field(
                  "Adresse",
                  "address",
                  "text",
                  modal.item?.address || "",
                  { maxLength: 500 },
                )}
              </div>
            )}
            {modal.kind === "category" && (
              <>
                {field("Nom de la catégorie", "name", "text", "", {
                  maxLength: 200,
                })}
                <label className="field">
                  Description
                  <textarea
                    name="description"
                    required
                    maxLength={1000}
                    rows={3}
                  />
                </label>
              </>
            )}
            {modal.kind === "product" && (
              <div className="form-grid">
                {field("Nom du produit", "name", "text", "", {
                  maxLength: 200,
                })}
                <label className="field">
                  Catégorie
                  <select name="categoryId" required>
                    <option value="">Choisir une catégorie</option>
                    {categories.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.name}
                      </option>
                    ))}
                  </select>
                </label>
                {field("Prix unitaire (MAD)", "price", "number", "", {
                  min: 0.01,
                  step: 0.01,
                })}
                {field("Stock initial", "stock", "number", "0", {
                  min: 0,
                  step: 1,
                })}
                <label className="field">
                  État
                  <select name="state">
                    <option value="AVAILABLE">Disponible</option>
                    <option value="OUT_OF_STOCK">Rupture</option>
                    <option value="PRODUCTION">Production</option>
                    <option value="DISCONTINUED">Abandon</option>
                  </select>
                </label>
                {!categories.length && (
                  <p className="form-note">
                    Créez d’abord une catégorie depuis le catalogue.
                  </p>
                )}
              </div>
            )}
            {modal.kind === "stock" && (
              <>
                <p className="stock-summary">
                  {modal.item.name}
                  <strong>{modal.item.stock} unités en stock</strong>
                </p>
                {field(
                  "Variation du stock (+ ajout / − retrait)",
                  "delta",
                  "number",
                  "0",
                  { step: 1 },
                )}
                <label className="field">
                  État (appliqué si la variation est nulle)
                  <select name="state" defaultValue={modal.item.state}>
                    {Object.entries(states).map(([v, l]) => (
                      <option key={v} value={v}>
                        {l}
                      </option>
                    ))}
                  </select>
                </label>
              </>
            )}
            {modal.kind === "order" && (
              <>
                <div className="form-grid">
                  <label className="field">
                    Client
                    <select
                      required
                      value={customerId}
                      onChange={(e) => setCustomerId(e.target.value)}
                    >
                      <option value="">Choisir un client</option>
                      {customers.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.name}
                        </option>
                      ))}
                    </select>
                  </label>
                  {field(
                    "Date de livraison",
                    "deliveryDate",
                    "date",
                    localDate(new Date(Date.now() + 86400000)),
                    { min: localDate() },
                  )}
                </div>
                <label className="field">
                  Adresse de livraison
                  <input
                    key={customerId}
                    name="deliveryAddress"
                    required
                    maxLength={500}
                    defaultValue={
                      customers.find((c) => c.id === customerId)?.address || ""
                    }
                  />
                </label>
                <div className="line-heading">
                  <h3>Articles</h3>
                  <button
                    type="button"
                    className="text-button"
                    disabled={lines.length >= 100}
                    onClick={() =>
                      setLines([
                        ...lines,
                        { productId: "", quantity: 1, discount: 0 },
                      ])
                    }
                  >
                    <Plus size={16} />
                    Ajouter un article
                  </button>
                </div>
                {lines.map((line, i) => (
                  <div className="order-line" key={i}>
                    <label className="field">
                      Produit
                      <select
                        required
                        value={line.productId}
                        onChange={(e) =>
                          setLines(
                            lines.map((l, j) =>
                              j === i ? { ...l, productId: e.target.value } : l,
                            ),
                          )
                        }
                      >
                        <option value="">Choisir un produit</option>
                        {products
                          .filter((p) => p.state === "AVAILABLE")
                          .map((p) => (
                            <option
                              value={p.id}
                              key={p.id}
                              disabled={lines.some(
                                (l, j) => j !== i && l.productId === p.id,
                              )}
                            >
                              {p.name} · {money(p.price)} · {p.stock} en stock
                            </option>
                          ))}
                      </select>
                    </label>
                    <label className="field">
                      Quantité
                      <input
                        type="number"
                        min={1}
                        max={
                          products.find((p) => p.id === line.productId)?.stock
                        }
                        required
                        value={line.quantity}
                        onChange={(e) =>
                          setLines(
                            lines.map((l, j) =>
                              j === i
                                ? { ...l, quantity: Number(e.target.value) }
                                : l,
                            ),
                          )
                        }
                      />
                    </label>
                    <label className="field">
                      Remise %
                      <input
                        type="number"
                        min={0}
                        max={100}
                        step={0.01}
                        required
                        value={Number((line.discount * 100).toFixed(2))}
                        onChange={(e) =>
                          setLines(
                            lines.map((l, j) =>
                              j === i
                                ? {
                                    ...l,
                                    discount: Number(e.target.value) / 100,
                                  }
                                : l,
                            ),
                          )
                        }
                      />
                    </label>
                    <button
                      type="button"
                      className="icon"
                      aria-label={`Supprimer l’article ${i + 1}`}
                      disabled={lines.length === 1}
                      onClick={() => setLines(lines.filter((_, j) => j !== i))}
                    >
                      <X size={17} />
                    </button>
                  </div>
                ))}
                <div className="order-total">
                  <span>Total estimé</span>
                  <strong>
                    {money(
                      lines.reduce(
                        (sum, l) =>
                          sum +
                          Math.round(
                            (products.find((p) => p.id === l.productId)
                              ?.price || 0) *
                              l.quantity *
                              (1 - l.discount) *
                              100,
                          ) /
                            100,
                        0,
                      ),
                    )}
                  </strong>
                </div>
                {(!customers.length ||
                  !products.some((p) => p.state === "AVAILABLE")) && (
                  <p className="form-note">
                    Ajoutez un client et un produit disponible avant de créer
                    une commande.
                  </p>
                )}
              </>
            )}
            <div className="form-actions">
              <button
                type="button"
                className="secondary"
                onClick={close}
                disabled={busy}
              >
                Annuler
              </button>
              <button className="primary" type="submit" disabled={busy}>
                {busy ? "Enregistrement…" : "Enregistrer"}
                <ArrowRight size={16} />
              </button>
            </div>
          </form>
        )}
      </section>
    </div>
  );
}
createRoot(document.getElementById("root")!).render(<App />);
