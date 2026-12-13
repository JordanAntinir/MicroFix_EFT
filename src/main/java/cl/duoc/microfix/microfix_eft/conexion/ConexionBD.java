package cl.duoc.microfix.microfix_eft.conexion;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

public class ConexionBD {

    private static final String SERVICIO_TNS = "microfix_low";
    private static final String USUARIO = "ADMIN";
    private static final String PASSWORD = "Jaas_40460562";

    public static Connection conectar() throws SQLException {
        String rutaWallet = resolverRutaWallet().replace("\\", "/");

        System.setProperty("oracle.net.tns_admin", rutaWallet);
        System.setProperty("TNS_ADMIN", rutaWallet);

        String url = "jdbc:oracle:thin:@" + SERVICIO_TNS;

        Properties props = new Properties();
        props.setProperty("user", USUARIO);
        props.setProperty("password", PASSWORD);

        return DriverManager.getConnection(url, props);
    }

    private static String resolverRutaWallet() {
        String envWallet = System.getenv("MICROFIX_WALLET_PATH");
        if (envWallet != null && !envWallet.isBlank()) {
            return envWallet.trim();
        }

        String tnsAdmin = System.getenv("TNS_ADMIN");
        if (tnsAdmin != null && !tnsAdmin.isBlank()) {
            return tnsAdmin.trim();
        }

        String userHome = System.getProperty("user.home");
        List<Path> candidatos = List.of(
                Paths.get("Wallet_MicroFix"),
                Paths.get("MicroFix_EFT/Wallet_MicroFix"),
                Paths.get("src/main/resources/Wallet_MicroFix"),
                Paths.get(userHome, "Wallet_MicroFix"),
                Paths.get(userHome, "Downloads/MicroFix_EFT-master/MicroFix_EFT/Wallet_MicroFix"),
                Paths.get(userHome, "Desktop/Duoc/POO/MicroFix_EFT/Wallet_MicroFix")
        );

        for (Path candidato : candidatos) {
            if (Files.exists(candidato.resolve("tnsnames.ora"))) {
                return candidato.toAbsolutePath().toString();
            }
        }

        return Paths.get("Wallet_MicroFix").toAbsolutePath().toString();
    }
}