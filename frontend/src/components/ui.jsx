import { useCallback, useEffect, useId, useRef, useState } from "react";

/** Carrega dados ao montar e quando `deps` mudam. `reload()` repete a chamada. */
export function useLoad(carregar, deps) {
  const [estado, setEstado] = useState({ loading: true, data: undefined, error: null });
  const [versao, setVersao] = useState(0);
  useEffect(() => {
    let vivo = true;
    setEstado((s) => ({ ...s, loading: true, error: null }));
    carregar().then(
      (data) => vivo && setEstado({ loading: false, data, error: null }),
      (error) => vivo && setEstado({ loading: false, data: undefined, error }),
    );
    return () => {
      vivo = false;
    };
  }, [...deps, versao]);
  const reload = useCallback(() => setVersao((v) => v + 1), []);
  return { ...estado, reload };
}

/** Executa uma ação (submit/clique) guardando pendência e erro da API. Devolve true em sucesso. */
export function useSubmit() {
  const [pending, setPending] = useState(false);
  const [error, setError] = useState(null);
  const run = useCallback(async (acao) => {
    setPending(true);
    setError(null);
    try {
      await acao();
      return true;
    } catch (e) {
      setError(e);
      return false;
    } finally {
      setPending(false);
    }
  }, []);
  return { pending, error, setError, run };
}

const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
export const Money = ({ value }) => <span className="num">{moeda.format(Number(value ?? 0))}</span>;
export const formatarMoeda = (v) => moeda.format(Number(v ?? 0));

/** `data` do pedido é um inteiro; só formata quando segue a convenção AAAAMMDD. */
export function formatarData(data) {
  const s = String(data ?? "");
  return /^\d{8}$/.test(s) ? `${s.slice(6, 8)}/${s.slice(4, 6)}/${s.slice(0, 4)}` : s || "—";
}

export const Icon = ({ name, className = "" }) => <i className={`bi bi-${name} ${className}`} aria-hidden="true" />;

export function Loading({ label = "Carregando…" }) {
  return (
    <div className="d-flex align-items-center gap-2 py-4 text-secondary" role="status">
      <span className="spinner-border spinner-border-sm" aria-hidden="true" />
      <span>{label}</span>
    </div>
  );
}

export function ErrorAlert({ error, onRetry }) {
  if (!error) return null;
  const temCampos = error.campos && Object.keys(error.campos).length > 0;
  return (
    <div className="alert alert-danger d-flex align-items-start gap-2" role="alert">
      <Icon name="exclamation-triangle-fill" className="mt-1" />
      <div className="flex-grow-1">
        {error.titulo && <strong className="d-block">{error.titulo}</strong>}
        <span>{error.message}</span>
        {temCampos && <span className="d-block small mt-1">Corrija os campos destacados abaixo.</span>}
      </div>
      {onRetry && (
        <button type="button" className="btn btn-sm btn-outline-danger" onClick={onRetry}>
          Tentar de novo
        </button>
      )}
    </div>
  );
}

export function SuccessAlert({ children, onClose }) {
  if (!children) return null;
  return (
    <div className="alert alert-success d-flex align-items-start gap-2" role="status">
      <Icon name="check-circle-fill" className="mt-1" />
      <div className="flex-grow-1">{children}</div>
      {onClose && <button type="button" className="btn-close" aria-label="Fechar aviso" onClick={onClose} />}
    </div>
  );
}

export function Empty({ icon = "inbox", title, children }) {
  return (
    <div className="surface text-center px-3 py-5">
      <Icon name={icon} className="fs-1 text-secondary" />
      <p className="fw-semibold mt-2 mb-1">{title}</p>
      {children && <div className="text-secondary">{children}</div>}
    </div>
  );
}

/** Campo de formulário Bootstrap com label, ajuda e erro acessíveis. */
export function Field({ label, error, hint, as = "input", children, className = "", ...props }) {
  const id = useId();
  const Tag = as;
  const descricao = [hint && `${id}-hint`, error && `${id}-erro`].filter(Boolean).join(" ") || undefined;
  const base = as === "select" ? "form-select" : "form-control";
  return (
    <div className={className}>
      <label htmlFor={id} className="form-label">
        {label}
      </label>
      <Tag id={id} className={`${base}${error ? " is-invalid" : ""}`} aria-invalid={error ? true : undefined} aria-describedby={descricao} {...props}>
        {children}
      </Tag>
      {hint && !error && (
        <div id={`${id}-hint`} className="form-text">
          {hint}
        </div>
      )}
      {error && (
        <div id={`${id}-erro`} className="invalid-feedback">
          {error}
        </div>
      )}
    </div>
  );
}

const ROTULO_SITUACAO = { ABERTO: "Aberto", PAGO: "Pago", CANCELADO: "Cancelado" };
export const Situacao = ({ value }) => <span className={`situacao situacao-${value}`}>{ROTULO_SITUACAO[value] ?? value}</span>;
export const rotuloSituacao = (v) => ROTULO_SITUACAO[v] ?? v;

/** Confirmação com <dialog> nativo: foco preso, Esc fecha, sem JS do Bootstrap. */
export function ConfirmDialog({ open, title, children, confirmLabel, danger, pending, onConfirm, onCancel }) {
  const ref = useRef(null);
  const tituloId = useId();
  useEffect(() => {
    const dialog = ref.current;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);
  return (
    <dialog ref={ref} className="confirm" onCancel={(e) => (e.preventDefault(), pending || onCancel())} aria-labelledby={tituloId}>
      <div className="p-4">
        <h2 id={tituloId} className="h5 mb-2">
          {title}
        </h2>
        <div className="text-secondary mb-4">{children}</div>
        <div className="d-flex justify-content-end gap-2">
          <button type="button" className="btn btn-outline-secondary" onClick={onCancel} disabled={pending} autoFocus>
            Voltar
          </button>
          <button type="button" className={`btn ${danger ? "btn-danger" : "btn-primary"}`} onClick={onConfirm} disabled={pending}>
            {pending && <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />}
            {confirmLabel}
          </button>
        </div>
      </div>
    </dialog>
  );
}

export function SubmitButton({ pending, children, className = "btn btn-primary", ...props }) {
  return (
    <button type="submit" className={className} disabled={pending} {...props}>
      {pending && <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />}
      {children}
    </button>
  );
}

export function PageHeader({ title, children }) {
  return (
    <div className="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <h1 className="h3 mb-0">{title}</h1>
      {children && <div className="d-flex flex-wrap gap-2">{children}</div>}
    </div>
  );
}
