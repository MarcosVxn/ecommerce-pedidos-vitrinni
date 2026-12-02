import { Link, NavLink, Outlet } from "react-router-dom";
import { useCart } from "../cart.jsx";
import { Icon } from "./ui.jsx";

// Logo oficial (PNG 88×88, já traz o nome "Vitrinni"); dimensões fixas evitam salto de layout.
const Brand = ({ to = "/", suffix }) => (
  <Link to={to} className="brand">
    <img src="/assets/branding/logo-vitrinni.png" width="88" height="88" alt="Vitrinni — início" />
    {suffix && <span className="fs-6 fw-semibold text-secondary">{suffix}</span>}
  </Link>
);

export function StoreLayout() {
  const { quantidadeTotal } = useCart();
  return (
    <>
      <a href="#conteudo" className="visually-hidden-focusable position-absolute m-2 btn btn-primary">
        Pular para o conteúdo
      </a>
      <header className="store-header">
        <nav className="container d-flex align-items-center gap-3 py-3" aria-label="Loja">
          <Brand />
          <div className="ms-auto d-flex align-items-center gap-1 gap-sm-3">
            <NavLink to="/" end className="btn btn-link text-decoration-none text-body">
              Catálogo
            </NavLink>
            <NavLink to="/carrinho" className="btn btn-outline-primary d-inline-flex align-items-center gap-2">
              <Icon name="bag" />
              <span className="d-none d-sm-inline">Carrinho</span>
              <span className="badge rounded-pill text-bg-primary cart-count">
                {quantidadeTotal}
                <span className="visually-hidden"> itens</span>
              </span>
            </NavLink>
            <NavLink to="/admin" className="btn btn-link text-decoration-none text-secondary d-none d-md-inline">
              Painel
            </NavLink>
          </div>
        </nav>
      </header>
      <main id="conteudo" className="container py-4 py-md-5">
        <Outlet />
      </main>
      <footer className="container pb-4 small text-secondary d-flex flex-wrap justify-content-between gap-2">
        <span>Vitrinni — projeto acadêmico. Pagamentos são demonstrativos.</span>
        <Link to="/admin" className="text-secondary d-md-none">
          Painel administrativo
        </Link>
      </footer>
    </>
  );
}

const NAV_ADMIN = [
  { to: "/admin/pedidos", label: "Pedidos", icon: "receipt" },
  { to: "/admin/produtos", label: "Produtos", icon: "box-seam" },
  { to: "/admin/clientes", label: "Clientes", icon: "people" },
];

export function AdminLayout() {
  return (
    <div className="admin-shell">
      <a href="#conteudo" className="visually-hidden-focusable position-absolute m-2 btn btn-primary">
        Pular para o conteúdo
      </a>
      <aside className="admin-nav">
        <div className="d-flex align-items-center justify-content-between mb-md-4 mb-2 px-md-2">
          <Brand to="/admin" suffix="Painel" />
        </div>
        <nav aria-label="Painel administrativo">
          <ul className="nav flex-column gap-1">
            {NAV_ADMIN.map((item) => (
              <li className="nav-item" key={item.to}>
                <NavLink to={item.to} className="nav-link">
                  <Icon name={item.icon} />
                  {item.label}
                </NavLink>
              </li>
            ))}
            <li className="nav-item mt-md-3">
              <NavLink to="/" end className="nav-link">
                <Icon name="shop" />
                Ver loja
              </NavLink>
            </li>
          </ul>
        </nav>
      </aside>
      <main id="conteudo" className="admin-main p-3 p-md-4 p-lg-5">
        <Outlet />
      </main>
    </div>
  );
}
