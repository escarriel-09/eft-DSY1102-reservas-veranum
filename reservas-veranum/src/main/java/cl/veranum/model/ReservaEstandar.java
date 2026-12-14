package cl.veranum.model;



public class ReservaEstandar extends Reserva{
    private boolean incluyeDesayuno;

    public ReservaEstandar(int id, String codigoReserva, int rutCliente, String nombreCliente, int noches, int tarifaBase, String estado, boolean incluyeDesayuno) {
            super(id, codigoReserva, rutCliente, nombreCliente, noches, tarifaBase, estado);
            setIncluyeDesayuno(incluyeDesayuno);
    }
    public boolean isIncluyeDesayuno() {
        return incluyeDesayuno;
    }

    public void setIncluyeDesayuno(boolean incluyeDesayuno) {
        this.incluyeDesayuno = incluyeDesayuno;
    }

    @Override
    public String getTipoHabitacion() {
        return "ESTANDAR";
    }

    @Override
    public int calcularTotalEstadia() {
        int total = getTarifaBase() * getNoches();
        if (incluyeDesayuno) {
            total += 8000 * getNoches();
        }
        return total;
    }
}