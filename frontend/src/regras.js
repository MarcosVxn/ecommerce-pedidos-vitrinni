// Regras de formulário espelhadas do domínio (Pix, Boleto, CartaoCredito, Pedido).
// O backend responde 400 sem `campos` para elas; repetir aqui só serve para apontar o campo certo.
// O backend continua decidindo: estes checks nunca substituem a resposta da API.

export const SITUACOES = ["ABERTO", "PAGO", "CANCELADO"];
export const TIPOS_PAGAMENTO = { PIX: "Pix", BOLETO: "Boleto", CARTAO: "Cartão de crédito" };
export const TIPOS_CHAVE_PIX = { CPF: "CPF", CNPJ: "CNPJ", EMAIL: "E-mail", TELEFONE: "Telefone" };
export const BANDEIRAS = { VISA: "Visa", MASTERCARD: "Mastercard", ELO: "Elo", AMERICAN_EXPRESS: "American Express" };

const digitos = (v = "") => String(v).replace(/\D/g, "");

/** Data local no formato ISO aceito pelo LocalDate do backend (yyyy-MM-dd). */
export function hojeISO(agora = new Date()) {
  const p = (n) => String(n).padStart(2, "0");
  return `${agora.getFullYear()}-${p(agora.getMonth() + 1)}-${p(agora.getDate())}`;
}

/** `PedidoRequest.data` é um Integer sem validação; o projeto usa a convenção AAAAMMDD. */
export const hojeNumero = (agora = new Date()) => Number(hojeISO(agora).replaceAll("-", ""));

/** `numero` é único no banco e escolhido pelo cliente da API. */
export const proximoNumero = (pedidos) => Math.max(0, ...pedidos.map((p) => p.numero)) + 1;

/**
 * Monta o PagamentoRequest. `total` deve vir da última resposta do pedido:
 * o backend exige valor exatamente igual ao total.
 * @returns {{ payload?: object, erros: Record<string,string> }}
 */
export function montarPagamento(form, total, hoje = hojeISO()) {
  const erros = {};
  const payload = { tipo: form.tipo, valor: total, dataDoPagamento: hoje };

  if (form.tipo === "PIX") {
    const tipo = form.tipoChavePix;
    let chave = (form.chavePix ?? "").trim();
    if (!tipo) erros.tipoChavePix = "Escolha o tipo de chave.";
    if (tipo === "CPF" || tipo === "CNPJ" || tipo === "TELEFONE") chave = digitos(chave);
    if (!chave) erros.chavePix = "Informe a chave Pix.";
    else if (tipo === "CPF" && !/^\d{11}$/.test(chave)) erros.chavePix = "CPF deve ter 11 dígitos.";
    else if (tipo === "CNPJ" && !/^\d{14}$/.test(chave)) erros.chavePix = "CNPJ deve ter 14 dígitos.";
    else if (tipo === "TELEFONE" && !/^\d{10,11}$/.test(chave)) erros.chavePix = "Telefone deve ter 10 ou 11 dígitos.";
    else if (tipo === "EMAIL" && !chave.includes("@")) erros.chavePix = "E-mail inválido.";
    Object.assign(payload, { tipoChavePix: tipo, chavePix: chave });
  } else if (form.tipo === "BOLETO") {
    const codigo = digitos(form.codigoDeBarras);
    if (codigo.length !== 44) erros.codigoDeBarras = "O código de barras deve ter 44 dígitos.";
    if (!form.dataDeVencimento) erros.dataDeVencimento = "Informe o vencimento.";
    else if (form.dataDeVencimento < hoje) erros.dataDeVencimento = "O vencimento não pode estar no passado.";
    Object.assign(payload, { codigoDeBarras: codigo, dataDeVencimento: form.dataDeVencimento });
  } else if (form.tipo === "CARTAO") {
    const numero = digitos(form.numeroCartao);
    const parcelas = Number(form.parcelas || 1);
    if (numero.length !== 16) erros.numeroCartao = "O número do cartão deve ter 16 dígitos.";
    if (!form.bandeira) erros.bandeira = "Escolha a bandeira.";
    if (!Number.isInteger(parcelas) || parcelas < 1 || parcelas > 12) erros.parcelas = "Parcelas de 1 a 12.";
    Object.assign(payload, { numeroCartao: numero, bandeira: form.bandeira, parcelas });
  } else {
    erros.tipo = "Escolha a forma de pagamento.";
  }

  return Object.keys(erros).length ? { erros } : { payload, erros };
}
