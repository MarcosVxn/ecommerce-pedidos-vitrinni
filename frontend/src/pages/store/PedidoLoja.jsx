import { Link, useLocation, useParams } from "react-router-dom";
import { PedidoView } from "../../components/PedidoView.jsx";
import { Icon } from "../../components/ui.jsx";

export default function PedidoLoja() {
  const { id } = useParams();
  const { state } = useLocation();
  return (
    <>
      <Link to="/" className="d-inline-flex align-items-center gap-1 mb-3">
        <Icon name="arrow-left" /> Continuar comprando
      </Link>
      <PedidoView key={id} id={id} aviso={state} />
    </>
  );
}
