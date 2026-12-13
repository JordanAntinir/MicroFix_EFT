package cl.duoc.microfix.microfix_eft.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "Jaas_40460562";
    private static final String SERVICIO = "microfix_low";

    // Reemplaza esta ruta por la carpeta exacta donde descomprimiste tu Wallet en MacOS:
    private static final String WALLET = "/Users/jordan/Desktop/Duoc/POO/MicroFix_EFT/Wallet_MicroFix";

    public static Connection conectar() throws SQLException {
        System.setProperty("oracle.net.tns_admin", WALLET);
        String url = "jdbc:oracle:thin:@" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
}