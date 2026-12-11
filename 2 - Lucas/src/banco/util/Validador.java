package banco.util;

import java.util.Scanner;

public class Validador {

    private Validador() {
    }

    public static int lerInteiro(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite apenas números inteiros.");
            }
        }
    }

    public static double lerValor(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Exemplo: 150,50");
            }
        }
    }

    public static String lerTexto(Scanner scanner, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                System.out.println("Este campo é obrigatório.");
            } else if (entrada.contains(";")) {
                System.out.println("O caractere ';' não é permitido.");
            } else {
                return entrada;
            }
        }
    }

    public static String normalizarCpf(String cpf) {
        return cpf.replace(".", "").replace("-", "").trim();
    }

    public static boolean cpfValido(String cpf) {
        return normalizarCpf(cpf).matches("\\d{11}");
    }

    public static void validarValorPositivo(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }
}
