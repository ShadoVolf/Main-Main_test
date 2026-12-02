/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin.Send;

import Admin.Servers.Servers;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;


/**
 *
 * @author dima
 */
public class Send {
     public static Object  Data(Object temp,String servlet,String Host,Integer Port) {
         Object result =null;
         try {
             
             
             URLConnection con = Connect.Connect(servlet, Host, Port);
             OutputStream outstream = con.getOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(outstream);
             oos.writeObject(temp);
             InputStream instr = con.getInputStream();
             ObjectInputStream inputFromServlet = new ObjectInputStream(instr);
             result = inputFromServlet.readObject();
              
            
         } catch (IOException | ClassNotFoundException ex) {
            
         }

          return result;
    }
  /**
   * Отправляет данные на все  сервера кроме текущего
   * @param temp - данные
   * @param servlet - Сервлет на сервере
   * @return - Даннные массив Object
   */   
     public static Object[] DataToAllServers(Object temp,String servlet){
        Object[] result =null; 
        ArrayList ServerList= Servers.listServers("Aplication");
        Servers s = new Servers();
        int count=0;
        for (Object server:ServerList){
            HashMap ServerMap =(HashMap)server;
           if ( Integer.parseInt(ServerMap.get("ID").toString())!=s.getServerID()){
                 Data(temp, servlet, ServerMap.get("IP").toString(), Integer.parseInt(ServerMap.get("Port").toString()));
            }
            
        }
        
        return result;
     }
    
}
