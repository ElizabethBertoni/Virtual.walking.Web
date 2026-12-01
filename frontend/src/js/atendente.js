
const { createApp } = Vue;

createApp({
    data() {
        return {
            guiches: [],
            guicheSelecionado: '',

            tipos: [],
            tiposGuiche: [],

            fila: [],
            senhaAtual: null,

            carregandoGuiches: false,
            carregandoFila: false,
            executandoOperacao: false,

            atualizandoAutomaticamente: false,
            intervaloAtualizacao: null,

            erro: null,
            mensagem: null
        };
    },

    async mounted() {
        await this.carregarGuiches();
        await this.carregarTipos();
    },

    beforeUnmount() {
        this.pararAtualizacaoAutomatica();
    },

    methods: {

        /*
         * Carrega os guichês disponíveis.
         */
        async carregarGuiches() {
            this.carregandoGuiches = true;
            this.erro = null;

            try {
                this.guiches = await API.getGuiches();
            } catch (error) {
                console.error('Erro ao carregar guichês:', error);
                this.erro = 'Não foi possível carregar os guichês.';
            } finally {
                this.carregandoGuiches = false;
            }
        },

        /*
         * Carrega os tipos de atendimento.
         */
        async carregarTipos() {
            try {
                this.tipos = await API.getTipos();
            } catch (error) {
                console.error('Erro ao carregar tipos:', error);
                this.erro = 'Não foi possível carregar os tipos de atendimento.';
            }
        },

        /*
         * Executa quando um guichê é selecionado.
         */
        async selecionarGuiche() {
            this.pararAtualizacaoAutomatica();

            this.tiposGuiche = [];
            this.fila = [];
            this.senhaAtual = null;
            this.mensagem = null;
            this.erro = null;

            if (!this.guicheSelecionado) {
                return;
            }

            const guicheId = this.guicheSelecionado;

            await this.carregarTiposGuiche();
            await this.carregarFila();
            await this.carregarAtendimentoAtual();

            // Inicia a atualização somente se o guichê
            // ainda for o mesmo selecionado.
            if (this.guicheSelecionado === guicheId) {
                this.iniciarAtualizacaoAutomatica();
            }
        },

        /*
         * Inicia a atualização automática a cada 3 segundos.
         */
        iniciarAtualizacaoAutomatica() {
            this.pararAtualizacaoAutomatica();

            this.intervaloAtualizacao = setInterval(() => {
                this.atualizarDadosAutomaticamente();
            }, 3000);
        },

        /*
         * Encerra a atualização automática.
         */
        pararAtualizacaoAutomatica() {
            if (this.intervaloAtualizacao !== null) {
                clearInterval(this.intervaloAtualizacao);
                this.intervaloAtualizacao = null;
            }
        },

        /*
         * Atualiza a fila e o atendimento atual.
         */
       async atualizarDadosAutomaticamente() {
            if (
                !this.guicheSelecionado ||
                this.executandoOperacao ||
                this.carregandoFila ||
                this.atualizandoAutomaticamente
            ) {
                return;
            }

            this.atualizandoAutomaticamente = true;

            try {
                await this.carregarFila();
                await this.$nextTick();

            } catch (error) {
                console.error('Erro na atualização automática:', error);
            } finally {
                this.atualizandoAutomaticamente = false;
            }
        },
        /*
         * Consulta os tipos aceitos pelo guichê.
         */
        async carregarTiposGuiche() {
            try {
                const relacionamentos =
                    await API.getTiposGuiche(this.guicheSelecionado);

                this.tiposGuiche = relacionamentos
                    .map(relacionamento =>
                        this.tipos.find(
                            tipo =>
                                Number(tipo.id) ===
                                Number(relacionamento.tipoAtendimentoId)
                        )
                    )
                    .filter(tipo => tipo !== undefined);

            } catch (error) {
                console.error('Erro ao carregar tipos do guichê:', error);
                this.erro = 'Não foi possível carregar os tipos do guichê.';
            }
        },

        /*
         * Consulta as senhas aguardando compatíveis com o guichê.
         */
        async carregarFila() {
            this.carregandoFila = true;

            try {
                const novaFila = await API.getFila(this.guicheSelecionado);

                // Only update the displayed queue if its contents changed.
                const filaMudou =
                    JSON.stringify(this.fila) !== JSON.stringify(novaFila);

                if (filaMudou) {
                    this.fila = novaFila;
                }

            } catch (error) {
                this.erro = error.message;
            } finally {
                this.carregandoFila = false;
            }
        },

        /*
         * Recupera um atendimento já chamado ou iniciado
         * pelo guichê selecionado.
         */
        async carregarAtendimentoAtual() {
            try {
                const senhas = await API.getSenhas();

                const atendimentos = senhas.filter(senha =>
                    Number(senha.guicheId) ===
                        Number(this.guicheSelecionado) &&
                    ['CHAMADA', 'EM_ATENDIMENTO'].includes(senha.status)
                );

                this.senhaAtual =
                    atendimentos.find(
                        senha => senha.status === 'EM_ATENDIMENTO'
                    ) ||
                    atendimentos.find(
                        senha => senha.status === 'CHAMADA'
                    ) ||
                    null;

            } catch (error) {
                console.error('Erro ao recuperar atendimento atual:', error);
                this.erro = 'Não foi possível recuperar o atendimento atual.';
            }
        },

        /*
         * Solicita ao backend a próxima senha.
         */
        async chamarProxima() {
            if (!this.guicheSelecionado || this.senhaAtual) {
                return;
            }

            this.executandoOperacao = true;
            this.erro = null;
            this.mensagem = null;

            try {
                const senha = await API.chamarProxima(
                    this.guicheSelecionado
                );

                if (!senha) {
                    this.mensagem = 'Não há senhas aguardando atendimento.';
                    return;
                }

                this.senhaAtual = senha;
                this.mensagem = `Senha ${senha.numero} chamada com sucesso.`;

                await this.carregarFila();

            } catch (error) {
                console.error('Erro ao chamar próxima senha:', error);
                this.erro = error.message ||
                    'Não foi possível chamar a próxima senha.';
            } finally {
                this.executandoOperacao = false;
            }
        },

        /*
         * Inicia o atendimento da senha atual.
         */
        async iniciarAtendimento() {
            if (!this.senhaAtual) {
                return;
            }

            this.executandoOperacao = true;
            this.erro = null;
            this.mensagem = null;

            try {
                await API.iniciar(
                    this.senhaAtual.id,
                    this.guicheSelecionado
                );

                this.senhaAtual.status = 'EM_ATENDIMENTO';
                this.mensagem =
                    `Atendimento da senha ${this.senhaAtual.numero} iniciado.`;

                await this.carregarFila();

            } catch (error) {
                console.error('Erro ao iniciar atendimento:', error);
                this.erro = error.message ||
                    'Não foi possível iniciar o atendimento.';
            } finally {
                this.executandoOperacao = false;
            }
        },

        /*
         * Finaliza o atendimento da senha atual.
         */
        async finalizarAtendimento() {
            if (!this.senhaAtual) {
                return;
            }

            this.executandoOperacao = true;
            this.erro = null;
            this.mensagem = null;

            try {
                await API.finalizar(
                    this.senhaAtual.id,
                    this.guicheSelecionado
                );

                const numero = this.senhaAtual.numero;

                this.senhaAtual = null;
                this.mensagem = `Senha ${numero} finalizada com sucesso.`;

                await this.carregarFila();

            } catch (error) {
                console.error('Erro ao finalizar atendimento:', error);
                this.erro = error.message ||
                    'Não foi possível finalizar o atendimento.';
            } finally {
                this.executandoOperacao = false;
            }
        },

        /*
         * Marca a senha atual como ausente.
         */
        async marcarAusente() {
            if (!this.senhaAtual) {
                return;
            }

            this.executandoOperacao = true;
            this.erro = null;
            this.mensagem = null;

            try {
                await API.ausente(
                    this.senhaAtual.id,
                    this.guicheSelecionado
                );

                const numero = this.senhaAtual.numero;

                this.senhaAtual = null;
                this.mensagem = `Senha ${numero} marcada como ausente.`;

                await this.carregarFila();

            } catch (error) {
                console.error('Erro ao marcar senha como ausente:', error);
                this.erro = error.message ||
                    'Não foi possível marcar a senha como ausente.';
            } finally {
                this.executandoOperacao = false;
            }
        },

        /*
         * Obtém o nome de um tipo de atendimento pelo ID.
         */
        nomeTipo(tipoId) {
            const tipo = this.tipos.find(
                tipo => Number(tipo.id) === Number(tipoId)
            );

            return tipo ? tipo.nome : 'Não identificado';
        }
    }
}).mount('#app');
