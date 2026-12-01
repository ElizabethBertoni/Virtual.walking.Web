
const { createApp } = Vue;

createApp({
    data() {
        return {
            tipos: [],
            tipoSelecionado: '',
            prioridade: false,

            senhaEmitida: null,
            pessoasAFrente: null,

            carregandoTipos: false,
            emitindoSenha: false,
            carregandoPosicao: false,

            erro: null,
            erroPosicao: null
        };
    },

    async mounted() {
        await this.carregarTipos();
    },

    methods: {
        async carregarTipos() {
            this.carregandoTipos = true;
            this.erro = null;

            try {
                this.tipos = await API.getTipos();
            } catch (error) {
                console.error('Erro ao carregar tipos:', error);

                this.erro =
                    'Não foi possível carregar os tipos de atendimento.';
            } finally {
                this.carregandoTipos = false;
            }
        },


        async emitirSenha() {
            if (!this.tipoSelecionado) {
                this.erro = 'Selecione um tipo de atendimento.';
                return;
            }

            this.emitindoSenha = true;
            this.erro = null;
            this.senhaEmitida = null;
            this.pessoasAFrente = null;
            this.erroPosicao = null;

            try {
                const dados = {
                    tipoAtendimentoId: Number(this.tipoSelecionado),
                    prioridade: this.prioridade
                };

                this.senhaEmitida = await API.emitirSenha(dados);

                this.tipoSelecionado = '';
                this.prioridade = false;

                this.carregandoPosicao = true;

                try {
                    const resultado = await API.getPessoasAFrente(
                        this.senhaEmitida.id
                    );

                    this.pessoasAFrente = resultado.pessoasAFrente;

                } catch (error) {
                    console.error(
                        'Erro ao consultar posição na fila:',
                        error
                    );

                    this.erroPosicao =
                        'Não foi possível consultar sua posição na fila.';
                } finally {
                    this.carregandoPosicao = false;
                }

            } catch (error) {
                console.error('Erro ao emitir senha:', error);

                this.erro =
                    error.message || 'Não foi possível emitir a senha.';

            } finally {
                this.emitindoSenha = false;
            }
        },

        nomeTipoSenha() {
            const tipo = this.tipos.find(
                tipo => Number(tipo.id) ===
                    Number(this.senhaEmitida.tipoAtendimentoId)
            );

            return tipo ? tipo.nome : 'Não identificado';
        },

        novaEmissao() {
            this.senhaEmitida = null;
            this.pessoasAFrente = null;
            this.erro = null;
            this.erroPosicao = null;

            this.tipoSelecionado = '';
            this.prioridade = false;
        }
    }
}).mount('#app');
