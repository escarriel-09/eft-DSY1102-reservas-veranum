package cl.veranum.model;

public abstract class Reserva {
    private int id;
    private String codigoReserva;
    private int rutCliente;
    private int noches;
    private int tarifaBase;
    private String estado;
    private String nombreCliente;
    
    protected Reserva(int id, String codigoReserva, int rutCliente, String nombreCliente,int noches, int tarifaBase, String estado) {
            setId(id);
            setCodigoReserva(codigoReserva);
            setRutCliente(rutCliente);
            setNombreCliente(nombreCliente);
            setNoches(noches);
            setTarifaBase(tarifaBase);
            setEstado(estado);
        }



        public int getRutCliente() {
            return rutCliente;
        }

        public void setRutCliente(int rutCliente) {
            if (rutCliente <= 0) {
                throw new IllegalArgumentException("El RUT del cliente debe ser un número mayor que cero.");
            }
            this.rutCliente = rutCliente;
        }

        public int getNoches() {
            return noches;
        }

        public void setNoches(int noches) {
            if (noches <= 0) {
                throw new IllegalArgumentException("La cantidad de noches debe ser mayor que 0.");
            }
            this.noches = noches;
        }
        public int getId() {
            return id;
        }

        public void setId(int id) {
            if (id < 0) {
                throw new IllegalArgumentException("El ID no puede ser menor que 0.");
            }
            this.id = id;
        }

        public String getCodigoReserva() {
            return codigoReserva;
        }

        public void setCodigoReserva(String codigoReserva) {
            if (codigoReserva == null || codigoReserva.isBlank()) {
                throw new IllegalArgumentException("El código de reserva no puede estar vacío.");
            }
            this.codigoReserva = codigoReserva.trim();
        }

        public String getNombreCliente() {
            return nombreCliente;
        }

        
        public void setNombreCliente(String nombreCliente) {
            if (nombreCliente == null || nombreCliente.isBlank()) {
                throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
            }
            String limpio = nombreCliente.trim();
            if (limpio.length() <= 3) {
                throw new IllegalArgumentException("El nombre del cliente debe tener más de 3 caracteres.");
            }
            this.nombreCliente = limpio;
        }

        public int getTarifaBase() {
            return tarifaBase;
        }

        public void setTarifaBase(int tarifaBase) {
            if (tarifaBase <= 0) {
                throw new IllegalArgumentException("La tarifa base debe ser mayor que 0.");
            }
            this.tarifaBase = tarifaBase;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            if (estado == null || estado.isBlank()) {
                throw new IllegalArgumentException("El estado no puede estar vacío.");
            }
            String normalizado = estado.trim().toUpperCase();
            if (!normalizado.equals("ACTIVO") && !normalizado.equals("PENDIENTE") && !normalizado.equals("CANCELADO")) {
                throw new IllegalArgumentException("Estado inválido. Debe ser ACTIVO, PENDIENTE o CANCELADO.");
            }
            this.estado = normalizado;
        }

        public abstract int calcularTotalEstadia();
        public abstract String getTipoHabitacion();

    }