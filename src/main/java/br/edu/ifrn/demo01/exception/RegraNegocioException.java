package br.edu.ifrn.demo01.exception;

/**
 * Exceção unchecked de negócio. Estende {@link RuntimeException}, portanto não exige
 * declaração ou captura obrigatória; interrompe o fluxo quando uma regra é violada
 * e é convertida em resposta HTTP pelo {@link GlobalExceptionHandler}.
 */
public class RegraNegocioException extends RuntimeException {

    /** Cria a exceção com uma mensagem que descreve a regra violada. */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}