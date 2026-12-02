# Deploy: Render (backend + banco) e Vercel (frontend)

O navegador só fala com a Vercel. Ela repassa `/api/*` ao backend no Render (regra em `frontend/vercel.json`),
então **não precisa de CORS** no Spring e o frontend segue usando `/api` como em desenvolvimento.

## 1. Backend e banco no Render
1. No Render: **New → Blueprint**, conecte este repositório e escolha o branch. O `render.yaml` cria o
   PostgreSQL `vitrinni-db` e o serviço Docker `vitrinni-api`; as credenciais do banco são ligadas ao serviço
   automaticamente (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`). Nada de senha vai para o Git.
2. Espere o deploy ficar verde. Na criação do banco, o `schema.sql` monta as tabelas sozinho.
3. Anote a URL pública do serviço (ex.: `https://vitrinni-api.onrender.com`) e teste `<URL>/produtos` (deve
   devolver `[]`).

## 2. Frontend na Vercel
1. **Add New → Project**, importe o mesmo repositório e defina **Root Directory = `frontend`** (a Vercel detecta Vite).
2. Se a URL do Render do passo 1 for diferente de `https://vitrinni-api.onrender.com`, edite o `destination` em
   `frontend/vercel.json` e faça push. Não é preciso configurar variáveis de ambiente.
3. Deploy. A loja abre na URL da Vercel e o painel em `/admin`.

## Dados de exemplo (apresentação)
O `render.yaml` ativa o perfil `demo` (`SPRING_PROFILES_ACTIVE=demo`), que na subida do backend carrega
`demo-data.sql`: 8 produtos (7 com foto e 1 sem, para mostrar o monograma; 1 esgotado), 2 clientes e 2 pedidos
(#1001 pago, #1002 em aberto). O script não duplica nada se o serviço reiniciar. As fotos vêm do Unsplash, então
o computador da apresentação precisa de internet. Para um banco limpo, apague essa variável no Render.

**Antes de apresentar:** abra a URL da Vercel uns 2 minutos antes, para acordar o backend (plano gratuito).

## Limites do plano gratuito
- O serviço do Render **dorme** após ~15 min sem uso: a primeira requisição leva cerca de 1 minuto.
- O PostgreSQL gratuito do Render **expira após 30 dias** (os dados se perdem se não for migrado/pago).
- O projeto **não tem login**: quem souber a URL consegue abrir o painel e editar produtos, clientes e pedidos.
  Não coloque dados reais. O pagamento é só demonstração.

## Rodar o backend local
Sem variáveis, `application.properties` usa o Postgres local (`localhost:5432/vitrinni`, usuário `postgres`).
Para mudar, defina `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.
