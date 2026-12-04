const campo = (id) => document.getElementById(id);
const pagamentos = { DINHEIRO: 'Dinheiro', CARTAO_CORPORATIVO: 'Cartão corporativo', REEMBOLSO: 'Reembolso' };
let viagens = [];
let despesas = [];
let viagemAtual = null;
let despesaEditada = null;
let ocupado = false;
let despesaParaExcluir = null;

// Os ícones acompanham os textos, que continuam disponíveis aos leitores de tela.
function icone(nome) {
    const elemento = document.createElement('i');
    elemento.className = `bi bi-${nome}`;
    elemento.setAttribute('aria-hidden', 'true');
    return elemento;
}

async function requisitar(url, opcoes = {}) {
    const resposta = await fetch(url, opcoes);
    if (!resposta.ok) {
        const texto = await resposta.text();
        throw new Error(texto || `Não foi possível concluir a operação (${resposta.status}).`);
    }
    if (resposta.status === 204) return null;
    return resposta.json();
}

function mensagem(texto, erro = false) {
    campo('mensagem').replaceChildren();
    if (texto) campo('mensagem').append(icone(erro ? 'exclamation-circle' : texto.startsWith('Carregando') ? 'hourglass-split' : 'check-circle'), document.createTextNode(texto));
    campo('mensagem').classList.toggle('erro', erro);
    campo('mensagem').classList.toggle('carregando', texto.startsWith('Carregando'));
}

function atualizarBotoes() {
    const editavel = viagemAtual && viagemAtual.permiteAlterarDespesas;
    campo('viagem').disabled = ocupado;
    campo('nova').disabled = ocupado || !editavel;
    campo('exportar').disabled = ocupado || !viagemAtual;
    campo('salvar').disabled = ocupado;
    campo('cancelar').disabled = ocupado;
    campo('cancelar-exclusao').disabled = ocupado;
    campo('confirmar-exclusao').disabled = ocupado;
    document.querySelectorAll('#despesas button').forEach((botao) => { botao.disabled = ocupado || !editavel; });
}

function moeda(valor) {
    return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: viagemAtual?.moeda.unidade || 'BRL' }).format(valor);
}

function desenharTabela(total) {
    const corpo = campo('despesas');
    corpo.replaceChildren();
    campo('total').textContent = moeda(total);
    campo('quantidade').textContent = despesas.length === 0 ? 'Nenhuma despesa' : `${despesas.length} ${despesas.length === 1 ? 'despesa registrada' : 'despesas registradas'}`;
    if (!despesas.length) {
        const linha = corpo.insertRow();
        const celula = linha.insertCell();
        celula.colSpan = 6;
        celula.className = 'vazio';
        const titulo = document.createElement('strong');
        titulo.textContent = 'Nenhuma despesa cadastrada nesta viagem.';
        const orientacao = document.createElement('p');
        orientacao.textContent = viagemAtual?.permiteAlterarDespesas
            ? 'Use Nova despesa para registrar o primeiro gasto.'
            : 'Os lançamentos desta viagem aparecerão aqui.';
        celula.append(icone('receipt'), titulo, orientacao);
        return;
    }
    for (const despesa of despesas) {
        const linha = corpo.insertRow();
        const colunas = [despesa.data.split('-').reverse().join('/'), despesa.categoria,
            despesa.observacao, pagamentos[despesa.pagamento], moeda(despesa.valor)];
        for (const texto of colunas) linha.insertCell().textContent = texto;
        linha.cells[4].className = 'numero';
        const acoes = linha.insertCell();
        acoes.className = 'acoes-linha';
        const editar = document.createElement('button');
        editar.append(icone('pencil-square'), document.createTextNode('Editar'));
        editar.className = 'secundario';
        editar.setAttribute('aria-label', `Editar despesa ${despesa.id}`);
        editar.addEventListener('click', () => abrirFormulario(despesa));
        const excluir = document.createElement('button');
        excluir.append(icone('trash3'), document.createTextNode('Excluir'));
        excluir.className = 'perigo';
        excluir.setAttribute('aria-label', `Excluir despesa ${despesa.id}`);
        excluir.addEventListener('click', () => solicitarExclusao(despesa));
        acoes.append(editar, excluir);
    }
}

async function carregarDespesas() {
    const resumo = await requisitar(`/api/viagens/${viagemAtual.id}/despesas`);
    despesas = resumo.despesas;
    desenharTabela(resumo.total);
}

async function selecionarViagem() {
    viagemAtual = viagens.find((viagem) => viagem.id === Number(campo('viagem').value));
    ocupado = true;
    atualizarBotoes();
    campo('responsavel').textContent = `Responsável · ${viagemAtual.funcionario.nome}`;
    campo('situacao').textContent = `Situação · ${viagemAtual.status} · ${viagemAtual.moeda.unidade}`;
    campo('regra').textContent = viagemAtual.permiteAlterarDespesas
        ? 'Esta viagem permite cadastrar, editar e excluir despesas.'
        : 'Somente consulta. Viagens aprovadas em reais permitem alterar despesas.';
    campo('modo').textContent = viagemAtual.permiteAlterarDespesas ? 'Edição liberada' : 'Somente consulta';
    campo('modo').classList.toggle('consulta', !viagemAtual.permiteAlterarDespesas);
    despesas = [];
    desenharTabela(0);
    mensagem('Carregando despesas…');
    try {
        await carregarDespesas();
        mensagem('');
    } catch (erro) { mensagem(erro.message, true); }
    finally { ocupado = false; atualizarBotoes(); }
}

function abrirFormulario(despesa = null) {
    despesaEditada = despesa;
    campo('formulario').reset();
    campo('erro-formulario').textContent = '';
    campo('titulo-formulario').textContent = despesa ? 'Editar despesa' : 'Nova despesa';
    campo('viagem-formulario').textContent = `Viagem #${viagemAtual.id} · ${viagemAtual.cidade.nome} · ${viagemAtual.justificativa}`;
    const hoje = new Date();
    const dataLocal = `${hoje.getFullYear()}-${String(hoje.getMonth() + 1).padStart(2, '0')}-${String(hoje.getDate()).padStart(2, '0')}`;
    campo('data').value = despesa?.data || dataLocal;
    if (despesa) {
        campo('categoria').value = despesa.categoriaId;
        for (const nome of ['pagamento', 'valor', 'anexo', 'observacao']) campo(nome).value = despesa[nome];
    }
    campo('cadastro').showModal();
}

campo('formulario').addEventListener('submit', async (evento) => {
    evento.preventDefault();
    if (ocupado) return;
    ocupado = true;
    atualizarBotoes();
    campo('erro-formulario').textContent = '';
    const dados = { categoria: { id: Number(campo('categoria').value) }, data: campo('data').value,
        pagamento: campo('pagamento').value, valor: campo('valor').value,
        anexo: campo('anexo').value.trim(), observacao: campo('observacao').value.trim() };
    let caminho = `/api/viagens/${viagemAtual.id}/despesas`;
    let metodo = 'POST';
    if (despesaEditada) { caminho += `/${despesaEditada.id}`; metodo = 'PUT'; }
    try {
        await requisitar(caminho, { method: metodo, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(dados) });
    } catch (erro) {
        campo('erro-formulario').textContent = erro.message;
        ocupado = false;
        atualizarBotoes();
        return;
    }
    campo('cadastro').close();
    mensagem('Despesa salva.');
    try { await carregarDespesas(); }
    catch (erro) { mensagem(`Despesa salva. Falha ao atualizar a lista. Selecione a viagem novamente. ${erro.message}`, true); }
    finally { ocupado = false; atualizarBotoes(); }
});

function solicitarExclusao(despesa) {
    if (ocupado) return;
    despesaParaExcluir = despesa;
    campo('detalhe-exclusao').textContent = `${despesa.categoria} · ${moeda(despesa.valor)} · ${despesa.observacao}`;
    campo('confirmacao').showModal();
}

async function excluirDespesa() {
    if (ocupado || !despesaParaExcluir) return;
    const despesa = despesaParaExcluir;
    ocupado = true;
    atualizarBotoes();
    try {
        await requisitar(`/api/viagens/${viagemAtual.id}/despesas/${despesa.id}`, { method: 'DELETE' });
        mensagem('Despesa excluída.');
    } catch (erro) { campo('confirmacao').close(); mensagem(erro.message, true); ocupado = false; atualizarBotoes(); return; }
    campo('confirmacao').close();
    despesaParaExcluir = null;
    try { await carregarDespesas(); }
    catch (erro) { mensagem(`Despesa excluída. Selecione a viagem novamente para atualizar a lista. ${erro.message}`, true); }
    finally { ocupado = false; atualizarBotoes(); }
}

campo('cadastro').addEventListener('cancel', (evento) => { if (ocupado) evento.preventDefault(); });
campo('confirmacao').addEventListener('cancel', (evento) => { if (ocupado) evento.preventDefault(); });
campo('cancelar-exclusao').addEventListener('click', () => { campo('confirmacao').close(); despesaParaExcluir = null; });
campo('confirmar-exclusao').addEventListener('click', excluirDespesa);
campo('cancelar').addEventListener('click', () => campo('cadastro').close());
campo('nova').addEventListener('click', () => abrirFormulario());
campo('viagem').addEventListener('change', selecionarViagem);
campo('exportar').addEventListener('click', () => { window.location.href = `/api/viagens/${viagemAtual.id}/despesas.csv`; });

async function iniciar() {
    try {
        const resultados = await Promise.all([requisitar('/api/viagens'), requisitar('/api/categorias')]);
        viagens = resultados[0];
        campo('viagem').replaceChildren();
        for (const viagem of viagens) {
            campo('viagem').add(new Option(`#${viagem.id} · ${viagem.cidade.nome} · ${viagem.justificativa}`, viagem.id));
        }
        for (const categoria of resultados[1]) campo('categoria').add(new Option(categoria.nome, categoria.id));
        if (!viagens.length) { mensagem('Cadastre os dados iniciais do projeto para consultar viagens.'); return; }
        const demo = viagens.find((viagem) => viagem.justificativa === 'Demonstração MVP A');
        if (demo) campo('viagem').value = demo.id;
        await selecionarViagem();
    } catch (erro) { mensagem(`Falha ao carregar o banco. ${erro.message}`, true); }
}
iniciar();
