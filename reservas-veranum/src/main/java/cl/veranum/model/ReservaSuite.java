package cl.veranum.model;

public class ReservaSuite extends Reserva {
    private boolean accesoSpa;
    private int cantidadHuespedes;

    public ReservaSuite(int id, String codigoReserva, int rutCliente, String nombreCliente, int noches, int tarifaBase, String estado, boolean accesoSpa, int cantidadHuespedes) {
        super(id, codigoReserva, rutCliente, nombreCliente, noches, tarifaBase, estado);
        setAccesoSpa(accesoSpa);
        setCantidadHuespedes(cantidadHuespedes);
    }

    public boolean isAccesoSpa() {
        return accesoSpa;
    }

    public void setAccesoSpa(boolean accesoSpa) {
        this.accesoSpa = accesoSpa;
    }

    public int getCantidadHuespedes() {
        return cantidadHuespedes;
    }

    public void setCantidadHuespedes(int cantidadHuespedes) {
        if (cantidadHuespedes < 1 || cantidadHuespedes > 6) {
            throw new IllegalArgumentException("La cantidad de huéspedes debe estar entre 1 y 6.");
        }
        this.cantidadHuespedes = cantidadHuespedes;
    }

    @Override
    public int calcularTotalEstadia() {
        int total = getTarifaBase() * getNoches();
        if (accesoSpa) {
            total += 25000;
        }
        return total;
    }

    @Override
    public String getTipoHabitacion() {
        return "SUITE";
    }
}