
/*
 * api.js
 *
 * Centraliza a comunicação do frontend com o backend.
 *
 * Enquanto o backend não estiver pronto, utilizamos dados simulados.
 * Quando a API Java estiver disponível, basta alterar USE_MOCK_API.
 */

(function () {
    'use strict';

    // CONFIGURAÇÃO
    const API_BASE_URL = '/poupatempo/api';

    // true  = utiliza dados simulados
    // false = utiliza o backend Java
    const USE_MOCK_API = true;

    // Dados temporários para desenvolvimento
    const tiposSimulados = [
        { id: 1, nome: 'Emissão de documentos' },
        { id: 2, nome: 'Serviços de habilitação' },
        { id: 3, nome: 'Serviços de veículos' }
    ];

    let proximoNumero = 1;
    const senhasSimuladas = [];

    /*
     * Realiza uma requisição HTTP ao backend.
     */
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
            const mensagem = await resposta.text();

            throw new Error(
                mensagem || `Erro HTTP: ${resposta.status}`
            );
        }

        if (resposta.status === 204) {
            return null;
        }

        return resposta.json();
    }

    /*
     * Implementação simulada dos serviços.
     */
    const simulacao = {
        async getTipos() {
            return tiposSimulados;
        },

        async emitirSenha(dados) {
            const tipo = tiposSimulados.find(
                item => item.id === Number(dados.tipoId)
            );

            if (!tipo) {
                throw new Error('Tipo de atendimento inválido.');
            }

            const senha = {
                id: senhasSimuladas.length + 1,
                numero: String(proximoNumero++).padStart(3, '0'),
                tipoId: tipo.id,
                tipo: tipo.nome,
                prioridade: Boolean(dados.prioridade),
                pessoasAFrente: senhasSimuladas.length,
                status: 'AGUARDANDO'
            };

            senhasSimuladas.push(senha);

            return senha;
        },

        async getSenha(id) {
            const senha = senhasSimuladas.find(
                item => item.id === Number(id)
            );

            if (!senha) {
                throw new Error('Senha não encontrada.');
            }

            return senha;
        },

        async getFila(guicheId) {
            return senhasSimuladas.filter(
                senha => senha.status === 'AGUARDANDO'
            );
        },

        async chamarProxima(guicheId) {
            const senha = senhasSimuladas.find(
                item => item.status === 'AGUARDANDO'
            );

            if (!senha) {
                return null;
            }

            senha.status = 'CHAMADA';
            senha.guicheId = guicheId;

            return senha;
        },

        async iniciar(id) {
            return alterarStatus(id, 'EM_ATENDIMENTO');
        },

        async finalizar(id) {
            return alterarStatus(id, 'FINALIZADA');
        },

        async ausente(id) {
            return alterarStatus(id, 'AUSENTE');
        },

        async getPainel() {
            return {
                atual: senhasSimuladas.find(
                    senha => senha.status === 'CHAMADA'
                ) || null,

                recentes: senhasSimuladas
                    .filter(senha =>
                        ['CHAMADA', 'EM_ATENDIMENTO', 'FINALIZADA', 'AUSENTE']
                            .includes(senha.status)
                    )
                    .slice(-5)
                    .reverse()
            };
        }
    };

    function alterarStatus(id, status) {
        const senha = senhasSimuladas.find(
            item => item.id === Number(id)
        );

        if (!senha) {
            throw new Error('Senha não encontrada.');
        }

        senha.status = status;

        return senha;
    }

    /*
     * Serviços públicos utilizados pelas interfaces.
     */
    const API = {
        async getTipos() {
            if (USE_MOCK_API) {
                return simulacao.getTipos();
            }

            return requisicao('/tipos');
        },

        async emitirSenha(dados) {
            if (USE_MOCK_API) {
                return simulacao.emitirSenha(dados);
            }

            return requisicao('/senhas', {
                method: 'POST',
                body: JSON.stringify(dados)
            });
        },

        async getSenha(id) {
            if (USE_MOCK_API) {
                return simulacao.getSenha(id);
            }

            return requisicao(`/senhas/${id}`);
        },

        async getFila(guicheId) {
            if (USE_MOCK_API) {
                return simulacao.getFila(guicheId);
            }

            return requisicao(`/fila/${guicheId}`);
        },

        async chamarProxima(guicheId) {
            if (USE_MOCK_API) {
                return simulacao.chamarProxima(guicheId);
            }

            return requisicao(`/guiches/${guicheId}/chamar`, {
                method: 'POST'
            });
        },

        async iniciar(id) {
            if (USE_MOCK_API) {
                return simulacao.iniciar(id);
            }

            return requisicao(`/senhas/${id}/iniciar`, {
                method: 'POST'
            });
        },

        async finalizar(id) {
            if (USE_MOCK_API) {
                return simulacao.finalizar(id);
            }

            return requisicao(`/senhas/${id}/finalizar`, {
                method: 'POST'
            });
        },

        async ausente(id) {
            if (USE_MOCK_API) {
                return simulacao.ausente(id);
            }

            return requisicao(`/senhas/${id}/ausente`, {
                method: 'POST'
            });
        },

        async getPainel() {
            if (USE_MOCK_API) {
                return simulacao.getPainel();
            }

            return requisicao('/painel');
        }
    };

    // Disponibiliza os serviços para os demais arquivos JavaScript.
    window.API = API;

})();
