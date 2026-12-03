package persistence;

import java.io.IOException;
import java.util.List;

public interface Repositorio<T> {

    void salvar(T objeto) throws IOException;

    List<T> listar() throws IOException;

    T buscar(String chave) throws IOException;

    void excluir(String chave) throws IOException;

}

