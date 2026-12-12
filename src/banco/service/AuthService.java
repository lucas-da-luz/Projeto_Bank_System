package banco.service;

import banco.model.Cliente;

public class AuthService {

    private static final String ADMIN_USUARIO = "admin";
    private static final String ADMIN_SENHA = "admin123";

    private final BancoService bancoService;

    public AuthService(BancoService bancoService) {
        this.bancoService = bancoService;
    }

    public boolean autenticarAdmin(String usuario, String senha) {
        return ADMIN_USUARIO.equals(usuario) && ADMIN_SENHA.equals(senha);
    }

    public Cliente autenticarCliente(String usuario, String senha) {
        Cliente cliente = bancoService.buscarPorCpf(usuario);
        if (cliente == null) {
            try {
                cliente = bancoService.buscarPorConta(Integer.parseInt(usuario));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if (cliente != null && cliente.getSenha().equals(senha)) {
            return cliente;
        }
        return null;
    }
}
