package cl.duoc.luzescena.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConexionTest {

    public static void main(String[] args) {
        String sql = "SELECT DATABASE() AS bd, COUNT(*) AS total_reservas FROM reservas";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Conexión exitosa a MySQL.");
                System.out.println("Base de datos activa: " + rs.getString("bd"));
                System.out.println("Reservas de prueba encontradas: " + rs.getInt("total_reservas"));
            }

        } catch (SQLException e) {
            System.err.println("Error al conectar o consultar la base de datos.");
            System.err.println("Detalle: " + e.getMessage());
            System.err.println("Código SQL: " + e.getSQLState());
        }
    }
}