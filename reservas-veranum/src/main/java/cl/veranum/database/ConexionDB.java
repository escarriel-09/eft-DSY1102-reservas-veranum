package cl.veranum.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;



public class ConexionDB {

    //     MySQL  -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    private static final String URL = "jdbc:mysql://localhost:3306/veranum_db";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionDB(){
    }

    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL,USUARIO,CLAVE);
    }

    /**
        @return
        @throws SQLException
    */    

}