package banco.view;

import banco.model.Cliente;
import banco.model.Transacao;
import banco.repository.ArquivoRepository;
import banco.service.AuthService;
import banco.service.BancoService;
import banco.util.Validador;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Menu {

    private static final int MAX_TENTATIVAS_LOGIN = 3;
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Scanner scanner = new Scanner(System.in);
    private final BancoService bancoService;
    private final AuthService authService;

    public Menu() {
        this.bancoService = new BancoService(new ArquivoRepository());
        this.authService = new AuthService(bancoService);
    }

    public void iniciar() {
        int opcao;
        do {
            System.out.println();
            System.out.println("===== BANCO DIGITAL =====");
            System.out.println("1 - Cadastrar cliente");
            System.out.println("2 - Login");
            System.out.println("0 - Sair");
            opcao = Validador.lerInteiro(scanner, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarCliente();
                case 2 -> login();
                case 0 -> System.out.println("Sistema encerrado. Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void cadastrarCliente() {
        System.out.println();
        System.out.println("----- CADASTRO DE CLIENTE -----");
        String nome = Validador.lerTexto(scanner, "Nome: ");
        String cpf = Validador.lerTexto(scanner, "CPF (11 números): ");
        String senha = Validador.lerTexto(scanner, "Senha: ");
        double saldoInicial = Validador.lerValor(scanner, "Saldo inicial: R$ ");

        try {
            Cliente cliente = bancoService.cadastrarCliente(nome, cpf, senha, saldoInicial);
            System.out.println("Cliente cadastrado com sucesso! Número da conta: " + cliente.getConta().getNumero());
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void login() {
        System.out.println();
        System.out.println("----- LOGIN -----");
        for (int tentativa = 1; tentativa <= MAX_TENTATIVAS_LOGIN; tentativa++) {
            String usuario = Validador.lerTexto(scanner, "Número da conta ou CPF: ");
            String senha = Validador.lerTexto(scanner, "Senha: ");

            if (authService.autenticarAdmin(usuario, senha)) {
                menuAdministrador();
                return;
            }

            Cliente cliente = authService.autenticarCliente(usuario, senha);
            if (cliente != null) {
                menuCliente(cliente);
                return;
            }

            int restantes = MAX_TENTATIVAS_LOGIN - tentativa;
            if (restantes > 0) {
                System.out.println("Dados de login incorretos. Tentativas restantes: " + restantes);
            }
        }
        System.out.println("Número máximo de tentativas atingido. Voltando ao menu principal.");
    }

    private void menuCliente(Cliente cliente) {
        int opcao;
        do {
            System.out.println();
            System.out.println("===== BEM-VINDO(A), " + cliente.getNome() + " =====");
            System.out.println("1 - Consultar saldo");
            System.out.println("2 - Depositar");
            System.out.println("3 - Transferir");
            System.out.println("4 - Extrato");
            System.out.println("0 - Sair da conta");
            opcao = Validador.lerInteiro(scanner, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> System.out.println("Saldo atual: " + moeda(cliente.getConta().getSaldo()));
                case 2 -> depositar(cliente);
                case 3 -> transferir(cliente);
                case 4 -> extrato(cliente);
                case 0 -> System.out.println("Você saiu da conta.");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void depositar(Cliente cliente) {
        double valor = Validador.lerValor(scanner, "Valor do depósito: R$ ");
        try {
            bancoService.depositar(cliente, valor);
            System.out.println("Depósito realizado. Saldo atual: " + moeda(cliente.getConta().getSaldo()));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void transferir(Cliente cliente) {
        int destino = Validador.lerInteiro(scanner, "Número da conta de destino: ");
        double valor = Validador.lerValor(scanner, "Valor da transferência: R$ ");
        try {
            bancoService.transferir(cliente, destino, valor);
            System.out.println("Transferência realizada. Saldo atual: " + moeda(cliente.getConta().getSaldo()));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void extrato(Cliente cliente) {
        List<Transacao> transacoes = bancoService.extrato(cliente);
        System.out.println();
        System.out.println("----- EXTRATO - CONTA " + cliente.getConta().getNumero() + " -----");
        if (transacoes.isEmpty()) {
            System.out.println("Nenhuma movimentação registrada.");
        }
        for (Transacao transacao : transacoes) {
            String sinal = transacao.isSaida() ? "- " : "+ ";
            System.out.printf("%s | %-22s | %s%s%n",
                    transacao.getData().format(FORMATO_DATA),
                    transacao.getTipo(),
                    sinal,
                    moeda(transacao.getValor()));
        }
        System.out.println("Saldo final: " + moeda(cliente.getConta().getSaldo()));
    }

    private void menuAdministrador() {
        int opcao;
        do {
            System.out.println();
            System.out.println("===== ÁREA ADMINISTRATIVA =====");
            System.out.println("1 - Listar clientes");
            System.out.println("2 - Modificar dados do cliente");
            System.out.println("0 - Sair da conta");
            opcao = Validador.lerInteiro(scanner, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> listarClientes();
                case 2 -> modificarCliente();
                case 0 -> System.out.println("Você saiu da área administrativa.");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void listarClientes() {
        List<Cliente> clientes = bancoService.listarClientes();
        System.out.println();
        System.out.println("----- CLIENTES CADASTRADOS -----");
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        System.out.printf("%-8s | %-30s | %-11s | %s%n", "CONTA", "NOME", "CPF", "SALDO");
        for (Cliente cliente : clientes) {
            System.out.printf("%-8d | %-30s | %-11s | %s%n",
                    cliente.getConta().getNumero(),
                    cliente.getNome(),
                    cliente.getCpf(),
                    moeda(cliente.getConta().getSaldo()));
        }
    }

    private void modificarCliente() {
        int numero = Validador.lerInteiro(scanner, "Número da conta do cliente: ");
        Cliente cliente = bancoService.buscarPorConta(numero);
        if (cliente == null) {
            System.out.println("Erro: conta não encontrada.");
            return;
        }

        int opcao;
        do {
            System.out.println();
            System.out.println("----- MODIFICAR CLIENTE: " + cliente.getNome() + " (conta " + numero + ") -----");
            System.out.println("1 - Alterar nome");
            System.out.println("2 - Alterar CPF");
            System.out.println("3 - Alterar senha");
            System.out.println("0 - Voltar");
            opcao = Validador.lerInteiro(scanner, "Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> {
                        bancoService.alterarNome(cliente, Validador.lerTexto(scanner, "Novo nome: "));
                        System.out.println("Nome alterado com sucesso.");
                    }
                    case 2 -> {
                        bancoService.alterarCpf(cliente, Validador.lerTexto(scanner, "Novo CPF (11 números): "));
                        System.out.println("CPF alterado com sucesso.");
                    }
                    case 3 -> {
                        bancoService.alterarSenha(cliente, Validador.lerTexto(scanner, "Nova senha: "));
                        System.out.println("Senha alterada com sucesso.");
                    }
                    case 0 -> {
                    }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    private String moeda(double valor) {
        return String.format(BRASIL, "R$ %,.2f", valor);
    }
}
