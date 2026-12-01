
const { createApp } = Vue;

createApp({
    data() {
        return {
            chamadas: [],
            tipos: [],
            intervaloAtualizacao: null,
            erro: null
        };
    },

    computed: {
        chamadasPorGuiche() {
            const guiches = [1, 2, 3];

            return guiches.map(guicheId => {
                const senha = this.chamadas.find(senha =>
                    Number(senha.guicheId) === guicheId &&
                    ['CHAMADA', 'EM_ATENDIMENTO'].includes(senha.status)
                );

                return {
                    guicheId,
                    senha: senha || null
                };
            });
        },

        ultimasChamadas() {
            return this.chamadas
                .filter(senha =>
                    !['CHAMADA', 'EM_ATENDIMENTO'].includes(senha.status)
                )
                .slice(0, 5);
        }
    },

    async mounted() {
        await this.carregarTipos();
        await this.atualizarPainel();

        this.intervaloAtualizacao = setInterval(() => {
            this.atualizarPainel();
        }, 3000);
    },

    beforeUnmount() {
        clearInterval(this.intervaloAtualizacao);
    },

    methods: {

        async carregarTipos() {
            try {
                this.tipos = await API.getTipos();
            } catch (error) {
                console.error('Erro ao carregar tipos:', error);
                this.erro = 'Não foi possível carregar os tipos de atendimento.';
            }
        },

        nomeTipo(tipoId) {
            const tipo = this.tipos.find(tipo =>
                Number(tipo.id) === Number(tipoId)
            );

            return tipo ? tipo.nome : 'Serviço não identificado';
        },

        async atualizarPainel() {
            try {
                this.chamadas = await API.getPainel();
                this.erro = null;
            } catch (error) {
                console.error('Erro ao atualizar painel:', error);
                this.erro = 'Não foi possível atualizar o painel.';
            }
        }
    }
}).mount('#app');
