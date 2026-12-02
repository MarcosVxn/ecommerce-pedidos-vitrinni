import { Link, Navigate, Route, Routes } from "react-router-dom";
import { CartProvider } from "./cart.jsx";
import { AdminLayout, StoreLayout } from "./components/Layouts.jsx";
import { Empty } from "./components/ui.jsx";
import Clientes from "./pages/admin/Clientes.jsx";
import Pedidos, { PedidoDetalhe } from "./pages/admin/Pedidos.jsx";
import Produtos from "./pages/admin/Produtos.jsx";
import Carrinho from "./pages/store/Carrinho.jsx";
import Catalogo from "./pages/store/Catalogo.jsx";
import Checkout from "./pages/store/Checkout.jsx";
import PedidoLoja from "./pages/store/PedidoLoja.jsx";
import Produto from "./pages/store/Produto.jsx";

const NaoEncontrada = () => (
  <Empty icon="signpost-split" title="Página não encontrada.">
    <Link to="/">Voltar ao catálogo</Link>
  </Empty>
);

export default function App() {
  return (
    <CartProvider>
      <Routes>
        <Route element={<StoreLayout />}>
          <Route index element={<Catalogo />} />
          <Route path="produto/:id" element={<Produto />} />
          <Route path="carrinho" element={<Carrinho />} />
          <Route path="checkout" element={<Checkout />} />
          <Route path="pedido/:id" element={<PedidoLoja />} />
          <Route path="*" element={<NaoEncontrada />} />
        </Route>
        <Route path="admin" element={<AdminLayout />}>
          <Route index element={<Navigate to="pedidos" replace />} />
          <Route path="pedidos" element={<Pedidos />} />
          <Route path="pedidos/:id" element={<PedidoDetalhe />} />
          <Route path="produtos" element={<Produtos />} />
          <Route path="clientes" element={<Clientes />} />
          <Route path="*" element={<NaoEncontrada />} />
        </Route>
      </Routes>
    </CartProvider>
  );
}
