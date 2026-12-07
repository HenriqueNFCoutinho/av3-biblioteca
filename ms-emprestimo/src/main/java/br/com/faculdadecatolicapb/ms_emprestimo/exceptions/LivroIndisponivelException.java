package br.com.faculdadecatolicapb.ms_emprestimo.exceptions;

public class LivroIndisponivelException extends RuntimeException {
    public LivroIndisponivelException(String message) {
        super(message);
    }
}
