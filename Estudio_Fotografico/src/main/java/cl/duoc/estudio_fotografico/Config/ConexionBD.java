package cl.duoc.estudio_fotografico.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "Benjamin.2003";
    private static final String SERVICIO = "examenpoo_low";
    private static final String WALLET = "C:/Users/benja/Downloads/Estudio_Fotografico/Wallet_ExamenPOO";

    public static Connection conectar() throws SQLException {
        System.setProperty("oracle.net.tns_admin", WALLET);
        String url = "jdbc:oracle:thin:@" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
}
