package demo.posventa.bff;

class ClienteNoEncontradoException extends RuntimeException {
  ClienteNoEncontradoException(String clienteId) {
    super("No existe el cliente " + clienteId);
  }
}
