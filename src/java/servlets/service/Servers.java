/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;


import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;




/**
 *
 * @author dima
 */
public class Servers {
    public boolean ApplicationTest(){
       int ID=getServerID(); 
       boolean test=false;
       if (ID>0){
     GetElementByID r =  new GetElementByID("mySql","ServerList");
        try {
            HashMap usl = new HashMap();
            usl.put("Type", "Aplication");
            usl.put("ServerN",String.valueOf(ID));
            String status=r.get(usl, "Active");
            test = status.equals("1");
        } catch (SQLException ex) {
            String mes="Ошибка получения статуса активного сервера Servers/ApplicationTest";
            Error(mes); 
        }
       }
       else {
         String mes="Ошибка получения ID текущего сервера Servers/ApplicationTest";
            Error(mes);   
       }
 
        return test;
    }

/**
 * Получает ID текущего сервера на основе таблицы ServerList и текущего IP адреса
 * @return 
 */
    public int getServerID  () {
    int programID=0;    
    //String config="C:\\appserver.config";
    String ID = null;
    String iplocal = getHostName();
    Admin.DB.Read.GetElementsArray t = new Admin.DB.Read.GetElementsArray("mySql","ServerList");
        try {
            HashMap usl = new HashMap();
            usl.put("Type", "Aplication");
            ArrayList ServerList = t.GetArray(usl, null, 0, 0);
            for (Object row:ServerList){
                HashMap temp = (HashMap)row;
                if (iplocal != null && temp.get("Name") != null && iplocal.contains(temp.get("Name").toString()) && temp.get("ID") != null) { ID = temp.get("ID").toString(); }
            }
        } catch (SQLException ex) {
            Logger.getLogger(Servers.class.getName()).log(Level.SEVERE, null, ex);
        }
     if (ID != null && ID.trim().length() > 0) { try { programID = Integer.parseInt(ID.trim()); } catch (NumberFormatException ignored) {} }
  
  
    return programID;
        
}

 /**
  * Получает директории для записи файлов при синхронизации
  * @return 
  */   
 public  HashMap getSyncDirectory(){
     HashMap result = new HashMap();
     Admin.DB.Read.GetElementsArray t = new Admin.DB.Read.GetElementsArray("mySql","servers_options");
     HashMap usl = new HashMap();
     usl.put("Server_ID", String.valueOf(getServerID()));
        try {
            ArrayList temp = t.GetArray(usl, null,0, 0);
            if (temp.isEmpty()) {
               String mes="Ошибка получения директорий для синхронизации файлов";
               Error(mes);
            } else {
               result = (HashMap) temp.get(0);
            }
        } catch (SQLException ex) {
            String mes="Ошибка получения директорий для синхронизации файлов/ ошибка доступа БД";
            Error(mes);
        }
     
     
     return result;
 }   
   /**
  * Возвращает значение имени текущего компьютера
  * @return 
  */
  public  String getHostName(){
 InetAddress in = null;
        try {

            Enumeration e = NetworkInterface.getNetworkInterfaces();
            while(e.hasMoreElements())
            {
                NetworkInterface n = (NetworkInterface) e.nextElement();
                Enumeration ee = n.getInetAddresses();
                while (ee.hasMoreElements())
                {
                    InetAddress i = (InetAddress) ee.nextElement();
                    String tr = i.getHostAddress();
                    if (tr.contains("172")){
                        in=i;
                    }
                }
            }
            
        } catch (SocketException ex) {
             String mes="Ошибка получения IP адреса текущего сервера Servers/getIPLocal()";
            Error(mes); 
            
        }
        if (in != null) return in.getHostName(); try { return InetAddress.getLocalHost().getHostName(); } catch (Exception e) { return "localhost"; }
    }  
  
    public String getIPLocal(){
 
     InetAddress in = null;
  
        try {
            in= InetAddress.getLocalHost();
        } catch (UnknownHostException ex) {
            String mes="Ошибка получения IP адреса текущего сервера Servers/getIPLocal()";
            Error(mes); 
        }
               
     return in.toString();
    }
    
  public HashMap getActiveServer(String Type){
      HashMap data = new HashMap();
      GetElementsArray t = new GetElementsArray("mySql","ServerList");
      HashMap usl = new HashMap();
      usl.put("Sort", "0");
      usl.put("Online", "1");
      usl.put("Active", "1");
      usl.put("Type", Type);
        try {
            Vector res = t.GetElementsHashMap(usl, null, 0, 0);
            if (res.size()>1){
            String mes="Внимание обнаружено несколько активных серверов типа "+Type;
            Error(mes);      
            }
            else if (res.isEmpty()){
              String mes="Внимание Не обнаружено активных серверов типа "+Type;
            Error(mes);    
            }
           data=(HashMap)res.get(0);
        } catch (SQLException ex) {
           String mes="Ошибка получения IP адреса  Активного сервера Servers/getActiveServer";
            Error(mes); 
        }
      return data;        
  }
  public ArrayList listServers(String Type){
      
      ArrayList data = new ArrayList();
      GetElementsArray t = new GetElementsArray("mySql","ServerList");
      HashMap usl = new HashMap();
      usl.put("Sort", "0");
      usl.put("Online", "1");
      usl.put("Type", Type);
        try {
            Vector res = t.GetElementsHashMap(usl, null, 0, 0);
             if (res.isEmpty()){
              String mes="Внимание Не обнаружено  серверов типа "+Type;
            Error(mes);    
            }
        for (int i=0; i<res.size();i++){
            HashMap temp= new HashMap();
          temp=(HashMap)res.get(i);
          data.add(temp);
        }    
         
        } catch (SQLException ex) {
           String mes="Ошибка получения списка серверов типа "+Type;
            Error(mes); 
        }
      return data;        
  }
  
   public boolean TestServer(){
      
      boolean result=false;
      GetElementsArray t = new GetElementsArray("mySql","ServerList");
      HashMap usl = new HashMap();
      usl.put("Sort", "0");
      usl.put("Online", "1");
      usl.put("Type", "Aplication");
        try {
            Vector res = t.GetElementsHashMap(usl, null, 0, 0);
             if (res.isEmpty()){
              String mes="Внимание Не обнаружено  серверов типа "+"Aplication";
            Error(mes);    
            }
             else {
                 result=true;
             }
         
        } catch (SQLException ex) {
           String mes="Ошибка получения списка серверов типа "+"Aplication";
            Error(mes); 
            result=false;
        }
      return result;        
  }
  private void Error(String Mes){
      LogError log  = new LogError();
      log.ErrorLog(Mes);
      log.ErrorMail(Mes);
  }
}     