import { Field } from "./ui.jsx";

// Chaves planas iguais às de `campos` no ErroResponse (ex.: "endereco.cep"), para casar erro e campo.
const CAMPOS = [
  { name: "nome", label: "Nome completo", col: "col-md-6", autoComplete: "name" },
  { name: "documento", label: "CPF/CNPJ", col: "col-md-6", inputMode: "numeric" },
  { name: "email", label: "E-mail", col: "col-md-6", type: "email", autoComplete: "email" },
  { name: "telefone", label: "Telefone", col: "col-md-6", type: "tel", autoComplete: "tel" },
  { name: "endereco.cep", label: "CEP", col: "col-sm-4", inputMode: "numeric", autoComplete: "postal-code" },
  { name: "endereco.logradouro", label: "Logradouro", col: "col-sm-8", autoComplete: "address-line1" },
  { name: "endereco.numero", label: "Número", col: "col-sm-4" },
  { name: "endereco.bairro", label: "Bairro", col: "col-sm-8" },
  { name: "endereco.cidade", label: "Cidade", col: "col-sm-8", autoComplete: "address-level2" },
  { name: "endereco.estado", label: "UF", col: "col-sm-4", autoComplete: "address-level1", maxLength: 2 },
];

export const CLIENTE_VAZIO = Object.fromEntries(CAMPOS.map((c) => [c.name, ""]));

export function clienteParaForm(cliente) {
  const { endereco = {}, ...resto } = cliente;
  return Object.fromEntries(
    CAMPOS.map(({ name }) => [name, (name.startsWith("endereco.") ? endereco[name.slice(9)] : resto[name]) ?? ""]),
  );
}

export function formParaCliente(form) {
  const cliente = { endereco: {} };
  for (const [chave, valor] of Object.entries(form)) {
    if (chave.startsWith("endereco.")) cliente.endereco[chave.slice(9)] = valor.trim();
    else cliente[chave] = valor.trim();
  }
  return cliente;
}

export function ClienteFields({ form, setForm, campos = {}, disabled }) {
  return (
    <fieldset className="row g-3" disabled={disabled}>
      {CAMPOS.map(({ name, label, col, ...props }) => (
        <Field
          key={name}
          className={col}
          label={label}
          name={name}
          value={form[name]}
          onChange={(e) => setForm((f) => ({ ...f, [name]: e.target.value }))}
          error={campos[name]}
          {...props}
        />
      ))}
    </fieldset>
  );
}
