package banco.service;

import banco.model.Cliente;
import banco.model.Conta;
import banco.model.Transacao;
import banco.repository.ArquivoRepository;
import banco.util.Validador;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BancoService {

    private static final int PRIMEIRO_NUMERO_CONTA = 1001;

    private final ArquivoRepository repository;
    private final List<Cliente> clientes;
    private final List<Transacao> transacoes;

    public BancoService(ArquivoRepository repository) {
        this.repository = repository;
        this.clientes = repository.carregarClientes();
        this.transacoes = repository.carregarTransacoes();
    }

    public Cliente cadastrarCliente(String nome, String cpf, String senha, double saldoInicial) {
        String cpfNormalizado = Validador.normalizarCpf(cpf);
        if (!Validador.cpfValido(cpfNormalizado)) {
            throw new IllegalArgumentException("CPF inválido. Digite 11 números.");
        }
        if (buscarPorCpf(cpfNormalizado) != null) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo inicial não pode ser negativo.");
        }

        Conta conta = new Conta(gerarNumeroConta(), saldoInicial);
        Cliente cliente = new Cliente(nome, cpfNormalizado, senha, conta);
        clientes.add(cliente);
        repository.salvarClientes(clientes);

        if (saldoInicial > 0) {
            registrarTransacao(conta.getNumero(), Transacao.DEPOSITO, saldoInicial);
        }
        return cliente;
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }

    public Cliente buscarPorConta(int numero) {
        for (Cliente cliente : clientes) {
            if (cliente.getConta().getNumero() == numero) {
                return cliente;
            }
        }
        return null;
    }

    public Cliente buscarPorCpf(String cpf) {
        String cpfNormalizado = Validador.normalizarCpf(cpf);
        for (Cliente cliente : clientes) {
            if (cliente.getCpf().equals(cpfNormalizado)) {
                return cliente;
            }
        }
        return null;
    }

    public void depositar(Cliente cliente, double valor) {
        Validador.validarValorPositivo(valor);
        cliente.getConta().creditar(valor);
        repository.salvarClientes(clientes);
        registrarTransacao(cliente.getConta().getNumero(), Transacao.DEPOSITO, valor);
    }

    public void transferir(Cliente origem, int numeroDestino, double valor) {
        Cliente destino = buscarPorConta(numeroDestino);
        if (destino == null) {
            throw new IllegalArgumentException("Conta de destino não encontrada.");
        }
        if (destino == origem) {
            throw new IllegalArgumentException("Não é possível transferir para a própria conta.");
        }
        Validador.validarValorPositivo(valor);
        if (valor > origem.getConta().getSaldo()) {
            throw new IllegalArgumentException("Saldo insuficiente.");
        }

        origem.getConta().debitar(valor);
        destino.getConta().creditar(valor);
        repository.salvarClientes(clientes);
        registrarTransacao(origem.getConta().getNumero(), Transacao.TRANSFERENCIA_ENVIADA, valor);
        registrarTransacao(destino.getConta().getNumero(), Transacao.TRANSFERENCIA_RECEBIDA, valor);
    }

    public List<Transacao> extrato(Cliente cliente) {
        List<Transacao> resultado = new ArrayList<>();
        for (Transacao transacao : transacoes) {
            if (transacao.getNumeroConta() == cliente.getConta().getNumero()) {
                resultado.add(transacao);
            }
        }
        return resultado;
    }

    public void alterarNome(Cliente cliente, String novoNome) {
        cliente.setNome(novoNome);
        repository.salvarClientes(clientes);
    }

    public void alterarCpf(Cliente cliente, String novoCpf) {
        String cpfNormalizado = Validador.normalizarCpf(novoCpf);
        if (!Validador.cpfValido(cpfNormalizado)) {
            throw new IllegalArgumentException("CPF inválido. Digite 11 números.");
        }
        Cliente existente = buscarPorCpf(cpfNormalizado);
        if (existente != null && existente != cliente) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
        }
        cliente.setCpf(cpfNormalizado);
        repository.salvarClientes(clientes);
    }

    public void alterarSenha(Cliente cliente, String novaSenha) {
        cliente.setSenha(novaSenha);
        repository.salvarClientes(clientes);
    }

    private int gerarNumeroConta() {
        int maior = PRIMEIRO_NUMERO_CONTA - 1;
        for (Cliente cliente : clientes) {
            maior = Math.max(maior, cliente.getConta().getNumero());
        }
        return maior + 1;
    }

    private void registrarTransacao(int numeroConta, String tipo, double valor) {
        Transacao transacao = new Transacao(numeroConta, tipo, valor, LocalDateTime.now().withNano(0));
        transacoes.add(transacao);
        repository.salvarTransacao(transacao);
    }
}
