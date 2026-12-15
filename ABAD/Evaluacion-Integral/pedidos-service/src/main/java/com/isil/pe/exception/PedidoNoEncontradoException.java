package com.isil.pe.exception;

/**/
public class PedidoNoEncontradoException extends RuntimeException {
    public PedidoNoEncontradoException(long pedidoId) {
        super("No existe el pedido con ID " + pedidoId + ".");
    }
}
