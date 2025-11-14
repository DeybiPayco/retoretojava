import controlador.Controlador;
import modelo.IncidenciaDAO;
import vista.VistaPrincipal;
public class Main {
    public static void main(String[] args) {
// 1. Crear la Vista
        VistaPrincipal vista = new VistaPrincipal();

        // 2. Crear el Modelo (DAO)
        IncidenciaDAO dao = new IncidenciaDAO();

        // 3. Crear el Controlador (y pasarle la vista y el modelo)
        Controlador controlador = new Controlador(dao, vista);

        // 4. Hacer visible la vista
        vista.setVisible(true);
    }
}