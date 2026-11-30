package persistence;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Empresa;

public class EmpresaDAO implements Repositorio<Empresa> {

    private String caminhoArquivo;

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public void setCaminhoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    @Override
    public void salvar(Empresa objeto) throws IOException {
    }

    @Override
    public List<Empresa> listar() throws IOException {
        List<Empresa> empresas = new ArrayList<>();
        Empresa teste = new Empresa();
        teste.setCnpj("12345678000199");
        empresas.add(teste);
        return empresas;
    }

    @Override
    public Empresa buscar(String chave) throws IOException {
        for (Empresa e : listar()) {
            if (e.getCnpj().equals(chave)) {
                return e;
            }
        }
        return null;
    }

    @Override
    public void excluir(String chave) throws IOException {
    }
}