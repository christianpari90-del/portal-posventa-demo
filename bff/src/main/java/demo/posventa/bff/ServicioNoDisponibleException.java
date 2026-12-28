package demo.posventa.bff;

class ServicioNoDisponibleException extends RuntimeException {
  ServicioNoDisponibleException(String servicio, Throwable causa) {
    super("El servicio de " + servicio + " no está disponible", causa);
  }
}
