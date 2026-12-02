/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.Servers;

import java.util.HashMap;
import servlets.Options.NPK2ServerConstants;

/**
 * Класс для хранения настроек серверов БД.
 * @author dima
 */
public class Server_Options {
    
   private final String IP;
   private final String Port;
   private final String DATABASE;
   private final String Driver;
   private  String Type;
   private final String USER;
   private final String Password;
   /**
    * 
    * @param type Тип сервера (mySql,MSSQL)
    * @param data HashMap c данными сервера обязательные поля (IP, Port, Role, Login, Password)
    */
   public Server_Options(String type, HashMap data){
       Type=type;
       if (data.containsKey("Driver")){
           Type = data.get("Driver").toString();
       }
       switch (Type) {
           case "mySql":
               Driver="com.mysql.jdbc.Driver";
               break;
           case "MSSql":
               Driver="com.microsoft.sqlserver.jdbc.SQLServerDriver";
               break;
           case "MariaDB":
                Driver="org.mariadb.jdbc.Driver";
                break;   
           default:
               Driver="com.mysql.jdbc.Driver";
               break;
       }
     IP=data.get("IP").toString();
     Port=data.get("Port").toString();
     if (Type.equals("mySql") || Type.equals("MariaDB")){
           switch (data.get("Role").toString()) {
               case "Master":
               case "Slave":
                   DATABASE="coordinator";
                   break;
               case "Control":
                   DATABASE="control";
                   break;
               case "mySql_SHEMA":
                 DATABASE="information_schema";
                 break;
               default:
                   DATABASE="";
                   break;
           }
     }
     else {
        DATABASE="RqSql";  
     }
     
     USER=data.get("Login").toString();
     Password=data.get("Password").toString();
       
   }
   /**
    * Задает сервер по умолчанию.
    * @param type Тип сервера (mySql,MSSQL)
    */
   public Server_Options(String type){
       Type=type;
       switch (Type) {
           case "mySql":
               Driver="com.mysql.jdbc.Driver";
               IP=NPK2ServerConstants.MYSQL_Main_Server.get("IP");
               Port=NPK2ServerConstants.MYSQL_Main_Server.get("Port");
               DATABASE=NPK2ServerConstants.MYSQL_Main_Server.get("DB");
               USER=NPK2ServerConstants.MYSQL_Main_Server.get("Login");
               Password=NPK2ServerConstants.MYSQL_Main_Server.get("Password");
               break;
           case "MSSql":
               Driver="com.microsoft.sqlserver.jdbc.SQLServerDriver";
               IP=NPK2ServerConstants.MSSQL_Server.get("IP");
               DATABASE=NPK2ServerConstants.MSSQL_Server.get("DB");
               Port=NPK2ServerConstants.MSSQL_Server.get("Port");
               USER=NPK2ServerConstants.MSSQL_Server.get("Login");
               Password=NPK2ServerConstants.MSSQL_Server.get("Password");
               break;
            case "MariaDB":
               Driver="org.mariadb.jdbc.Driver";
               IP=NPK2ServerConstants.MYSQL_Main_Server.get("IP");
               Port=NPK2ServerConstants.MYSQL_Main_Server.get("Port");
               DATABASE=NPK2ServerConstants.MYSQL_Main_Server.get("DB");
               USER=NPK2ServerConstants.MYSQL_Main_Server.get("Login");
               Password=NPK2ServerConstants.MYSQL_Main_Server.get("Password");
               break;   
           default:
               Driver="com.mysql.jdbc.Driver";
               IP=NPK2ServerConstants.MYSQL_Main_Server.get("IP");
               Port=NPK2ServerConstants.MYSQL_Main_Server.get("Port");
               DATABASE="information_schema";
               USER=NPK2ServerConstants.MYSQL_Main_Server.get("Login");
               Password=NPK2ServerConstants.MYSQL_Main_Server.get("Password");
               break;
       }
        
   }
   
   /**
    * 
    * @return Возвращает пользователя сервера
    */
   public String getUser(){
       return USER;
   }
   /**
    * 
    * @return Возвращает пароль сервера
    */
   public String getPassword(){
       return Password;
   }
   /**
    * 
    * @return Возвращает класс драйвера 
    */
   public String getDriver(){
       return Driver;
   }
   /**
    * 
    * @return Возвращает строку соединения
    */
   public String getURL(){
       String url = null;
       if (Type.equals("MSSql")){
           url="jdbc:sqlserver://"+IP+";databaseName="+DATABASE;
       }
       else if(Type.equals("mySql")){
           url="jdbc:mysql://"+IP+":"+Port+"/"+DATABASE;
       }
        else if(Type.equals("MariaDB")){
           url="jdbc:mariadb://"+IP+":"+Port+"/"+DATABASE;
       }
       return url;
   }

    
}
