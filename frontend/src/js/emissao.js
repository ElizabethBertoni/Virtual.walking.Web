
const { createApp } = Vue;

createApp({
    data() {
        return {
            tipos: [],
            tipoSelecionado: '',
            prioridade: false,

            senhaEmitida: null,

            carregandoTipos: false,
            emitindoSenha: false,

            erro: null
        };
    },

    async mounted() {
        await this.carregarTipos();
    },

    methods: {
        /*
         * Busca os tipos de atendimento disponíveis.
         */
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

        /*
         * Solicita a emissão de uma senha.
         */
        async emitirSenha() {
            if (!this.tipoSelecionado) {
                this.erro = 'Selecione um tipo de atendimento.';
                return;
            }

            this.emitindoSenha = true;
            this.erro = null;
            this.senhaEmitida = null;

            try {
                const dados = {
                    tipoId: Number(this.tipoSelecionado),
                    prioridade: this.prioridade
                };

                this.senhaEmitida = await API.emitirSenha(dados);

                // Limpa os campos após a emissão.
                this.tipoSelecionado = '';
                this.prioridade = false;

            } catch (error) {
                console.error('Erro ao emitir senha:', error);

                this.erro =
                    error.message || 'Não foi possível emitir a senha.';

            } finally {
                this.emitindoSenha = false;
            }
        },

        /*
         * Emissão de uma nova senha.
         */
        novaEmissao() {
            this.senhaEmitida = null;
            this.erro = null;
            this.tipoSelecionado = '';
            this.prioridade = false;
        }
    }
}).mount('#app');
