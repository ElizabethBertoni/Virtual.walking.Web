(function () {
    'use strict';

    const API_BASE_URL = 'http://localhost:8080/poupatempo/api';


    async function requisicao(endpoint, options = {}) {
        const configuracao = {
            ...options,
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            }
        };

        const resposta = await fetch(
            `${API_BASE_URL}${endpoint}`,
            configuracao
        );

        if (!resposta.ok) {
            const texto = await resposta.text();

            let mensagem = texto;

            try {
                const erro = JSON.parse(texto);
                mensagem = erro.erro || erro.message || texto;
            } catch {
                // Mantém a mensagem original caso não seja JSON.
            }

            throw new Error(
                mensagem || `Erro HTTP: ${resposta.status}`
            );
        }

        if (resposta.status === 204) {
            return null;
        }

        return resposta.json();
    }

    const API = {

        // GET /api/tipos-atendimento
        async getTipos() {
            return requisicao('/tipos-atendimento');
        },

        // GET /api/guiches
        async getGuiches() {
            return requisicao('/guiches');
        },

        // GET /api/guiches/{id}/tipos
        async getTiposGuiche(guicheId) {
            return requisicao(`/guiches/${guicheId}/tipos`);
        },

        // GET /api/senhas
        async getSenhas() {
            return requisicao('/senhas');
        },

        // GET /api/senhas
        // Localiza uma senha pelo ID na lista retornada pelo backend.
        async getSenha(id) {
            const senhas = await this.getSenhas();

            const senha = senhas.find(
                item => item.id === Number(id)
            );

            if (!senha) {
                throw new Error('Senha não encontrada.');
            }

            return senha;
        },

        // POST /api/senhas
        async emitirSenha(dados) {
            return requisicao('/senhas', {
                method: 'POST',
                body: JSON.stringify({
                    tipoAtendimentoId: Number(dados.tipoAtendimentoId),
                    prioridade: Boolean(dados.prioridade)
                })
            });
        },

  async getFila(guicheId) {
            return requisicao(
                `/senhas/fila?guicheId=${Number(guicheId)}`
            );
        },

        async chamarProxima(guicheId) {
            return requisicao('/senhas/chamar-proxima', {
                method: 'POST',
                body: JSON.stringify({
                    guicheId: Number(guicheId)
                })
            });
        },

        async getPessoasAFrente(senhaId) {
            return requisicao(`/senhas/${Number(senhaId)}/a-frente`);
        },

        async iniciar(senhaId, guicheId) {
            return requisicao(`/senhas/${senhaId}/iniciar`, {
                method: 'PUT',
                body: JSON.stringify({
                    guicheId: Number(guicheId)
                })
            });
        },

        async finalizar(senhaId, guicheId) {
            return requisicao(`/senhas/${senhaId}/finalizar`, {
                method: 'PUT',
                body: JSON.stringify({
                    guicheId: Number(guicheId)
                })
            });
        },

        async ausente(senhaId, guicheId) {
            return requisicao(`/senhas/${senhaId}/ausente`, {
                method: 'PUT',
                body: JSON.stringify({
                    guicheId: Number(guicheId)
                })
            });
        },



        async getPainel() {
            const senhas = await this.getSenhas();

            return senhas
                .filter(senha => senha.chamadoEm != null)
                .sort((a, b) => Number(b.id) - Number(a.id));
        },
    };

    // Disponibiliza os serviços globalmente.
    window.API = API;

})();
