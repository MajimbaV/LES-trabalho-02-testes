const API_URL = '/api/tarefas';
const COLUNAS = {
    'A Fazer': 'col-a-fazer',
    'Fazendo': 'col-fazendo',
    'Feita': 'col-feita',
    'Cancelada': 'col-cancelada'
};
const mensagem = document.getElementById('mensagem');

function mostrarMensagem(texto, tipo = 'danger') {
    mensagem.textContent = texto;
    mensagem.className = `alert alert-${tipo}`;
}

async function requisitar(url, opcoes) {
    const resposta = await fetch(url, opcoes);
    if (!resposta.ok) {
        let detalhe = `Erro ${resposta.status}`;
        try {
            const corpo = await resposta.json();
            detalhe = corpo.detail || corpo.message || corpo.error || detalhe;
        } catch {
            // Mantém a mensagem HTTP quando a resposta não contém JSON.
        }
        throw new Error(detalhe);
    }
    return resposta.status === 204 ? null : resposta.json();
}

function opcoesJson(metodo, corpo) {
    return {
        method: metodo,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(corpo)
    };
}

async function carregarTarefas() {
    try {
        const parametros = new URLSearchParams();
        for (const [nome, entrada] of new FormData(document.getElementById('form-filtros'))) {
            const valor = entrada.trim();
            if (valor) parametros.set(nome, valor);
        }
        let url = parametros.size ? `${API_URL}?${parametros}` : API_URL;
        if (parametros.size === 1 && parametros.get('status') === 'Feita') {
            url = `${API_URL}/finalizadas`;
        }
        const tarefas = await requisitar(url);
        renderizar(tarefas);
        mensagem.className = 'alert d-none';
    } catch (erro) {
        mostrarMensagem(`Não foi possível carregar as tarefas: ${erro.message}`);
    }
}

async function atualizarTarefa(id, alteracoes) {
    const tarefa = await requisitar(`${API_URL}/${encodeURIComponent(id)}`);
    await requisitar(
        `${API_URL}/${encodeURIComponent(id)}`,
        opcoesJson('PUT', { ...tarefa, ...alteracoes })
    );
    await carregarTarefas();
}

async function executarAcaoTarefa(id, acao, mensagemErro, dados) {
    const url = `${API_URL}/${encodeURIComponent(id)}/${acao}`;
    try {
        await requisitar(url, dados ? opcoesJson('PATCH', dados) : { method: 'PATCH' });
        await carregarTarefas();
    } catch (erro) {
        mostrarMensagem(`${mensagemErro}: ${erro.message}`);
    }
}

function criarBotao(rotulo, classe, acao, titulo = rotulo) {
    const botao = document.createElement('button');
    botao.type = 'button';
    botao.className = `btn ${classe}`;
    botao.textContent = rotulo;
    botao.title = titulo;
    botao.addEventListener('click', acao);
    return botao;
}

function criarCartao(tarefa) {
    const cartao = document.createElement('article');
    cartao.className = `card mb-3 shadow-sm task-card${tarefa.prioridade ? ' task-priority' : ''}`;
    cartao.draggable = true;
    cartao.dataset.id = tarefa.id;

    cartao.addEventListener('dragstart', evento => {
        evento.dataTransfer.setData('text/plain', tarefa.id);
        cartao.classList.add('dragging');
        requestAnimationFrame(() => cartao.classList.add('dragging-ghost'));
    });
    cartao.addEventListener('dragend', () => {
        cartao.classList.remove('dragging', 'dragging-ghost');
        document.querySelectorAll('.drop-zone').forEach(zona => zona.classList.remove('drag-over'));
    });

    const corpo = document.createElement('div');
    corpo.className = 'card-body p-3';

    const cabecalho = document.createElement('div');
    cabecalho.className = 'd-flex align-items-start gap-2';

    const arraste = document.createElement('span');
    arraste.className = 'drag-handle';
    arraste.textContent = '⠿';
    arraste.title = 'Arraste para mover';
    arraste.setAttribute('aria-hidden', 'true');

    const titulo = document.createElement('span');
    titulo.className = `tarefa-titulo flex-grow-1${tarefa.status === 'Feita' ? ' text-decoration-line-through text-muted' : ''}`;
    titulo.textContent = tarefa.titulo;
    cabecalho.append(arraste, titulo);

    if (tarefa.prioridade) {
        const selo = document.createElement('span');
        selo.className = 'badge text-bg-warning';
        selo.textContent = 'Prioritária';
        cabecalho.appendChild(selo);
    }
    corpo.appendChild(cabecalho);

    if (tarefa.dataLimite) {
        const prazo = document.createElement('p');
        prazo.className = 'text-muted small mt-2 mb-0';
        prazo.textContent = `Data limite: ${new Date(`${tarefa.dataLimite}T00:00:00`).toLocaleDateString('pt-BR')}`;
        corpo.appendChild(prazo);
    }

    const acoes = document.createElement('div');
    acoes.className = 'task-actions d-flex flex-wrap gap-2 mt-3';

    if (tarefa.status === 'A Fazer') {
        acoes.appendChild(criarBotao('Começar', 'btn-outline-primary btn-sm',
            () => atualizarTarefa(tarefa.id, { status: 'Fazendo' })));
    }
    if (tarefa.status === 'A Fazer' || tarefa.status === 'Fazendo') {
        acoes.appendChild(criarBotao('Concluir', 'btn-outline-success btn-sm',
            () => executarAcaoTarefa(tarefa.id, 'finalizar', 'Não foi possível concluir a tarefa')));
    }

    acoes.appendChild(criarBotao(
        tarefa.prioridade ? 'Tirar prioridade' : 'Priorizar',
        'btn-outline-warning btn-sm',
        () => executarAcaoTarefa(tarefa.id, 'prioridade', 'Não foi possível alterar a prioridade',
            { prioridade: !tarefa.prioridade })
    ));
    acoes.appendChild(criarBotao('Editar', 'btn-outline-secondary btn-sm', async () => {
        const novoTitulo = prompt('Edite o título da tarefa:', tarefa.titulo);
        if (novoTitulo === null || !novoTitulo.trim()) return;
        try {
            await atualizarTarefa(tarefa.id, { titulo: novoTitulo.trim() });
        } catch (erro) {
            mostrarMensagem(`Não foi possível editar a tarefa: ${erro.message}`);
        }
    }));

    if (tarefa.status !== 'Cancelada' && tarefa.status !== 'Feita') {
        acoes.appendChild(criarBotao('Cancelar', 'btn-outline-danger btn-sm',
            () => executarAcaoTarefa(tarefa.id, 'cancelar', 'Não foi possível cancelar a tarefa')));
    }

    acoes.appendChild(criarBotao('Excluir', 'btn-outline-dark btn-sm', async () => {
        if (!confirm('Deseja realmente excluir esta tarefa?')) return;
        try {
            await requisitar(`${API_URL}/${encodeURIComponent(tarefa.id)}`, { method: 'DELETE' });
            await carregarTarefas();
        } catch (erro) {
            mostrarMensagem(`Não foi possível excluir a tarefa: ${erro.message}`);
        }
    }));
    corpo.appendChild(acoes);
    cartao.appendChild(corpo);
    return cartao;
}

function renderizar(tarefas) {
    Object.values(COLUNAS).forEach(id => {
        document.getElementById(id).replaceChildren();
    });

    tarefas.forEach(tarefa => {
        const coluna = document.getElementById(COLUNAS[tarefa.status]);
        if (coluna) coluna.appendChild(criarCartao(tarefa));
    });
}

document.getElementById('form-tarefa').addEventListener('submit', async evento => {
    evento.preventDefault();
    const campoTitulo = document.getElementById('nova-tarefa-titulo');
    const campoDataLimite = document.getElementById('nova-tarefa-data-limite');
    const prioridade = document.getElementById('nova-tarefa-prioridade');
    const titulo = campoTitulo.value.trim();
    if (!titulo) return;

    try {
        await requisitar(API_URL, opcoesJson('POST', {
            titulo,
            prioridade: prioridade.checked,
            dataLimite: campoDataLimite.value || null
        }));
        campoTitulo.value = '';
        campoDataLimite.value = '';
        prioridade.checked = false;
        mensagem.className = 'alert d-none';
        await carregarTarefas();
    } catch (erro) {
        mostrarMensagem(`Não foi possível criar a tarefa: ${erro.message}`);
    }
});

document.getElementById('form-filtros').addEventListener('submit', evento => {
    evento.preventDefault();
    carregarTarefas();
});
document.getElementById('limpar-filtros').addEventListener('click', () => {
    document.getElementById('form-filtros').reset();
    carregarTarefas();
});

document.querySelectorAll('.drop-zone').forEach(zona => {
    zona.addEventListener('dragover', evento => {
        evento.preventDefault();
        zona.classList.add('drag-over');
    });
    zona.addEventListener('dragleave', evento => {
        if (!zona.contains(evento.relatedTarget)) zona.classList.remove('drag-over');
    });
    zona.addEventListener('drop', async evento => {
        evento.preventDefault();
        zona.classList.remove('drag-over');
        const id = evento.dataTransfer.getData('text/plain');
        const status = zona.dataset.status;
        try {
            if (status === 'Cancelada') {
                await requisitar(`${API_URL}/${encodeURIComponent(id)}/cancelar`, { method: 'PATCH' });
            } else {
                await atualizarTarefa(id, { status });
                return;
            }
            await carregarTarefas();
        } catch (erro) {
            mostrarMensagem(`Não foi possível mover a tarefa: ${erro.message}`);
        }
    });
});

carregarTarefas();
