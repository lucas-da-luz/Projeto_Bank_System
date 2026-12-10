package banco.model;

import java.time.LocalDateTime;

public class Transacao {

    public static final String DEPOSITO = "DEPOSITO";
    public static final String TRANSFERENCIA_ENVIADA = "TRANSFERENCIA ENVIADA";
    public static final String TRANSFERENCIA_RECEBIDA = "TRANSFERENCIA RECEBIDA";

    private final int numeroConta;
    private final String tipo;
    private final double valor;
    private final LocalDateTime data;

    public Transacao(int numeroConta, String tipo, double valor, LocalDateTime data) {
        this.numeroConta = numeroConta;
        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
    }

    public int getNumeroConta() {
        return numeroConta;
    }

    public String getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public boolean isSaida() {
        return TRANSFERENCIA_ENVIADA.equals(tipo);
    }
}
