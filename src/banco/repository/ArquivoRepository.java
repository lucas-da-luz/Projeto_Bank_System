package banco.repository;

import banco.model.Cliente;
import banco.model.Conta;
import banco.model.Transacao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ArquivoRepository {

    private static final String SEPARADOR = ";";
    private final Path pastaDados = Paths.get("data");
    private final Path arquivoClientes = pastaDados.resolve("clientes.txt");
    private final Path arquivoTransacoes = pastaDados.resolve("transacoes.txt");

    public List<Cliente> carregarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        if (!prepararArquivo(arquivoClientes)) {
            return clientes;
        }
        try {
            for (String linha : Files.readAllLines(arquivoClientes, StandardCharsets.UTF_8)) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                if (campos.length != 5) {
                    throw new IllegalStateException();
                }
                int numero = Integer.parseInt(campos[0]);
                double saldo = Double.parseDouble(campos[4]);
                clientes.add(new Cliente(campos[1], campos[2], campos[3], new Conta(numero, saldo)));
            }
        } catch (IOException | RuntimeException e) {
            recriarArquivo(arquivoClientes);
            clientes.clear();
        }
        return clientes;
    }

    public List<Transacao> carregarTransacoes() {
        List<Transacao> transacoes = new ArrayList<>();
        if (!prepararArquivo(arquivoTransacoes)) {
            return transacoes;
        }
        try {
            for (String linha : Files.readAllLines(arquivoTransacoes, StandardCharsets.UTF_8)) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                if (campos.length != 4) {
                    throw new IllegalStateException();
                }
                int numeroConta = Integer.parseInt(campos[0]);
                String tipo = campos[1];
                double valor = Double.parseDouble(campos[2]);
                LocalDateTime data = LocalDateTime.parse(campos[3]);
                transacoes.add(new Transacao(numeroConta, tipo, valor, data));
            }
        } catch (IOException | RuntimeException e) {
            recriarArquivo(arquivoTransacoes);
            transacoes.clear();
        }
        return transacoes;
    }

    public void salvarClientes(List<Cliente> clientes) {
        List<String> linhas = new ArrayList<>();
        for (Cliente cliente : clientes) {
            linhas.add(cliente.getConta().getNumero() + SEPARADOR
                    + cliente.getNome() + SEPARADOR
                    + cliente.getCpf() + SEPARADOR
                    + cliente.getSenha() + SEPARADOR
                    + String.format(Locale.ROOT, "%.2f", cliente.getConta().getSaldo()));
        }
        try {
            Files.createDirectories(pastaDados);
            Files.write(arquivoClientes, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo de clientes: " + e.getMessage());
        }
    }

    public void salvarTransacao(Transacao transacao) {
        String linha = transacao.getNumeroConta() + SEPARADOR
                + transacao.getTipo() + SEPARADOR
                + String.format(Locale.ROOT, "%.2f", transacao.getValor()) + SEPARADOR
                + transacao.getData().withNano(0) + System.lineSeparator();
        try {
            Files.createDirectories(pastaDados);
            Files.writeString(arquivoTransacoes, linha, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo de transações: " + e.getMessage());
        }
    }

    private boolean prepararArquivo(Path arquivo) {
        if (Files.exists(arquivo)) {
            return true;
        }
        try {
            Files.createDirectories(pastaDados);
            Files.createFile(arquivo);
            System.out.println("Aviso: arquivo " + arquivo + " não encontrado. Um novo arquivo foi criado.");
        } catch (IOException e) {
            System.out.println("Erro ao criar o arquivo " + arquivo + ": " + e.getMessage());
        }
        return false;
    }

    private void recriarArquivo(Path arquivo) {
        try {
            Files.createDirectories(pastaDados);
            Files.write(arquivo, new byte[0]);
            System.out.println("Aviso: arquivo " + arquivo + " estava corrompido. Um novo arquivo foi criado.");
        } catch (IOException e) {
            System.out.println("Erro ao recriar o arquivo " + arquivo + ": " + e.getMessage());
        }
    }
}
