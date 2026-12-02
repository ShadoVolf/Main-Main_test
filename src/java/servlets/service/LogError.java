/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;

import Admin.DB.Connect.Connect;
import Utils.ServerDate;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.HashMap;
import servlets.Options.NPK2ServerConstants;


/**
 *
 * @author dima
 */
public class LogError {
    public  boolean ErrorLog(String Mes){
        boolean t= false;
         HashMap temp= new HashMap();
       Date currentDate = new Date();
       Admin.Servers.Servers s = new Admin.Servers.Servers();
       String ID=String.valueOf(s.getServerID());
       String IP=s.getIPLocal();
       temp.put("ID", ID);
       temp.put("IP", IP);
       temp.put("Date", currentDate.toString());
       temp.put("Message", Mes);
       temp.put("Type", "Application Server");
       t=ErrorLog(temp);
        
        return t;
    }
   public  boolean ErrorMail(String Mes){
        boolean t;
       HashMap temp= new HashMap();
       Admin.Servers.Servers s = new Admin.Servers.Servers();
       String ID=String.valueOf(s.getServerID());
       String IP=s.getIPLocal();
       temp.put("ID", ID);
       temp.put("IP", IP);
       temp.put("Date", ServerDate.get());
       temp.put("Message", Mes);
       temp.put("Type", "Application Server");
       temp.put("FROM", NPK2ServerConstants.EMAIL);
       t=ErrorMail(temp);
    
       return t;
    } 
   public boolean ErrorLog(HashMap temp){
       boolean t= false;
       if (NPK2ServerConstants.LOG_ERRORS_DB){
       String sql="insert into ErrorLog (`Type`,`Program_ID`,`Message`,`Date`,`IP`) values ('";
       sql=sql+temp.get("Type").toString()+"','";
       sql=sql+temp.get("ID").toString()+"','";
       sql=sql+temp.get("Message").toString()+"','";
       sql=sql+temp.get("Date").toString()+"','";
       sql=sql+temp.get("IP").toString()+"')";
        try {
            Connection base = Connect.getConnection("mySql");
            Statement st=base.createStatement();
            st.executeUpdate(sql);
            st.close();
            t=true;
        } catch (SQLException ex) {
           NPK2ServerConstants.LOG_ERRORS_DB=false;
           String Mes1="Ошибка записи Лога Ошибок в БД LogERROR";
           ErrorMail(Mes1);
           t=false;
        }
       }
       else {
           t=true;
       }
      return t; 
   }
   
   public  boolean ErrorMail(HashMap temp){
        boolean t= false;
        if (NPK2ServerConstants.LOG_ERRORS_MAIL){
            temp.put("LogType", "ErrorLog");
         Loging log = new Loging();   
         t=log.LogMail(temp);
        }
        else {
            t=true;
        }
       return t;
    }  
}
