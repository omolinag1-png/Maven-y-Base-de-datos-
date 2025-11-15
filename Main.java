import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {
        System.out.println(" TAREA JDBC Y MAVEN: INICIO DE OPERACIONES");

        // 1. Insertar al menos 3 estudiantes (y guardar sus IDs para los cursos)
        int idEst1 = insertarEstudiante("marjori reyes", 22);
        int idEst2 = insertarEstudiante("Sofia ramirez", 21);
        int idEst3 = insertarEstudiante("Carlos rodas", 23);

        if (idEst1 > 0 && idEst2 > 0 && idEst3 > 0) {
            // 2. Asignar >= 2 cursos por estudiante
            asignarCurso(idEst1, "Fisica I", "MAR-JUE 16:00");
            asignarCurso(idEst1, "Calculo III", "LUN-MIE 10:00");
            asignarCurso(idEst2, "Marketing Digital", "VIE 14:00");
            asignarCurso(idEst2, "Contabilidad", "MAR-JUE 08:00");
            asignarCurso(idEst3, "Estructuras de Datos", "SAB 09:00");
            asignarCurso(idEst3, "Base de Datos", "MIE-VIE 17:00");
        }

        System.out.println("\n");
        // 3. Listar: Muestra en consola id_estudiante, nombre_estudiante, nombre_curso, horario
        listarEstudiantesYCursos();
        System.out.println("\n");
        // 4. Actualizar: cambia el horario de un curso asignado
        actualizarHorarioCurso(idEst1, "Fisica I", "MAR-JUE 17:00");

        System.out.println("\nRESULTADO UPDATE ");
        listarEstudiantesYCursos(); // Volvemos a listar para ver el cambio

        System.out.println("\n");
        // 5. Eliminar un estudiante y sus respectivos cursos asignados (Usando DELETE)
        eliminarEstudiante(idEst2);

        System.out.println("\n RESULTADO DELETE ");
        listarEstudiantesYCursos(); // Volvemos a listar para ver que Sofia ya no está

        System.out.println("\nTAREA JDBC Y MAVEN: FIN DE OPERACIONES");
    }

    /**
     * Implementa el INSERT para la tabla 'estudiante'.
     * @return El ID generado del nuevo estudiante o -1 en caso de error.
     */
    private static int insertarEstudiante(String nombre, int edad) {
        String SQL = "INSERT INTO estudiante (nombre, edad) VALUES (?, ?)";
        int idGenerado = -1;

        // Try-with-resources: asegura que la Connection y PreparedStatement se cierren automáticamente
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, nombre);
            pstmt.setInt(2, edad);
            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        System.out.println("✅ Inserción exitosa: Estudiante '" + nombre + "' con ID: " + idGenerado);
                    }
                }
            }
        } catch (SQLException e) {
            // Manejo de excepciones robusto
            System.err.println("❌ Error al insertar estudiante '" + nombre + "': " + e.getMessage());
        }
        return idGenerado;
    }

    /**
     * Implementa el INSERT para la tabla 'cursos_asignados'.
     */
    private static void asignarCurso(int estudianteId, String nombreCurso, String horario) {
        String SQL = "INSERT INTO cursos_asignados (estudiante_id, nombre_curso, horario) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {
            pstmt.setInt(1, estudianteId);
            pstmt.setString(2, nombreCurso);
            pstmt.setString(3, horario);

            pstmt.executeUpdate();
            System.out.println("   ➕ Curso asignado: '" + nombreCurso + "' al estudiante con ID: " + estudianteId);

        } catch (SQLException e) {
            System.err.println("❌ Error al asignar curso '" + nombreCurso + "': " + e.getMessage());
        }
    }

    /**
     * Implementa el SELECT/JOIN para listar la información requerida (Punto 3).
     */
    private static void listarEstudiantesYCursos() {
        System.out.println("--- LISTADO DE ESTUDIANTES Y CURSOS ASIGNADOS ---");
        String SQL = "SELECT e.id, e.nombre, c.nombre_curso, c.horario " +
                "FROM estudiante e JOIN cursos_asignados c " +
                "ON e.id = c.estudiante_id " +
                "ORDER BY e.id, c.nombre_curso";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SQL)) {

            System.out.printf("%-10s | %-20s | %-25s | %s\n", "ID Est.", "Nombre Estudiante", "Curso", "Horario");
            System.out.println("");
            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String curso = rs.getString("nombre_curso");
                String horario = rs.getString("horario");

                System.out.printf("%-10d | %-20s | %-25s | %s\n", id, nombre, curso, horario);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al listar datos: " + e.getMessage());
        }
    }

    /**
     * Implementa el UPDATE para cambiar el horario de un curso (Punto 4).
     */
    private static void actualizarHorarioCurso(int estudianteId, String nombreCurso, String nuevoHorario) {
        String SQL = "UPDATE cursos_asignados SET horario = ? WHERE estudiante_id = ? AND nombre_curso = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setString(1, nuevoHorario);
            pstmt.setInt(2, estudianteId);
            pstmt.setString(3, nombreCurso);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Actualización exitosa: Se cambió el horario de '" + nombreCurso + "' a " + nuevoHorario);
            } else {
                System.out.println("⚠ Actualización fallida: No se encontró el curso o estudiante para actualizar.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al actualizar curso: " + e.getMessage());
        }
    }

    /**
     * Implementa el DELETE para eliminar un estudiante (Punto 5).
     * Gracias a ON DELETE CASCADE, sus cursos se eliminan automáticamente.
     */
    private static void eliminarEstudiante(int estudianteId) {
        String SQL = "DELETE FROM estudiante WHERE id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(SQL)) {

            pstmt.setInt(1, estudianteId);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("✅ Eliminación exitosa: Estudiante con ID " + estudianteId + " y sus cursos relacionados (CASCADE) han sido eliminados.");
            } else {
                System.out.println("⚠ Eliminación fallida: No se encontró el estudiante con ID " + estudianteId + ".");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error al eliminar estudiante: " + e.getMessage());
 }
}
}