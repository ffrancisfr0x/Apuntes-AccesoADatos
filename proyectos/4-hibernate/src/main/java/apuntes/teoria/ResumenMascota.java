package apuntes.teoria;

// DTO para el "select new" de la teoría 5: solo los datos que interesan, no la entidad entera
public record ResumenMascota(String mascota, String duenio, double peso) {
}
