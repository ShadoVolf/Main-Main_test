/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Login;
import Admin.DB.Read.GetElementsArray;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.service.GetElementByID;
import servlets.service.SaveIntoBase;



/**
 *
 * @author Dima
 */
public class UserClass {
    
    /**
     *
     * @return Выдает список пользователей упакованных в вектор в формате Логин пользоватетя - ID
     */
    public  Vector listAllUsers(){    
     Vector users = new Vector();
       
  
              GetElementsArray tt = new GetElementsArray("mySql","пользователи");
       try {
           
          Vector usersall= tt.GetElementsHashMap("0", null, null, "0");
          
         for (Iterator it = usersall.iterator(); it.hasNext();) {
             Object user = it.next();
             HashMap usersHashMap = (HashMap) user;
             Vector temp = new Vector();
             temp.addElement(usersHashMap.get("Name").toString());
             temp.addElement(usersHashMap.get("ID").toString());
             users.addElement(temp);
         }
           
       } catch (SQLException ex) {
           Logger.getLogger(UserClass.class.getName()).log(Level.SEVERE, null, ex);
       }

       
       return users;
   }

    /**
     *
     * @param name - ID пользователя
     * @param pass - пароль пользователя 
     * @return - Массив с данными пользователя ФИО уровень доступа и.т.д.
     */
    public User findUser(String name,String pass){
       User user;
       user=HashMapToUser(findUserHashMap(name,pass));
       
   return user;    
  }

    /**
     *
     * @param name- ID пользователя
     * @param pass-пароль пользователя 
     * @return Массив с данными пользователя ФИО уровень доступа и.т.д. в ыормате hashmap
     */
    public HashMap findUserHashMap(String name,String pass){
          HashMap data= new HashMap();
       data.put("ID", name);
       data.put("Password", pass);
       HashMap user = getUser(data); 
   return user;    
  }
    public HashMap findUserByLogin(String name,String pass){
          HashMap data= new HashMap();
       data.put("Name", name);
       data.put("Password", pass);
       HashMap user = getUser(data); 
   return user;    
  } 
    /**
     *
     * @param barcode - Личный идентификатор пользователя
     * @return - Класс user c данными пользователя
     */
    public User findUser(String barcode){
       User user=HashMapToUser(findUserHashMap(barcode));
  
   return user;    
  }

    /**
     *
     * @param barcode Личный идентификатор пользователя
     * @return HashMap с данными пользователя
     */
    public HashMap findUserHashMap(String barcode){
        HashMap data= new HashMap();
       data.put("BarCodeData", barcode);
       HashMap user = getUser(data);  
   return user;    
  }
    
   public HashMap findUserEKey(String key){
       HashMap data= new HashMap();
       data.put("eKey", key);
       HashMap user = getUser(data);
    
   return user;    
  } 
   public HashMap authorization(HashMap data){
       HashMap result= new HashMap();
       if (data.containsKey("Password")){
           result=findUserByLogin(data.get("Login").toString(),data.get("Password").toString());
       }
       if (data.containsKey("BarCode")){
           result=findUserHashMap(data.get("BarCode").toString());
       }
       if (data.containsKey("EKey")){
           ArrayList eKeys=(ArrayList)data.get("EKey");
           for (int i=0;i<eKeys.size();i++){
               HashMap usertemp=findUserEKey(eKeys.get(i).toString());
               if (usertemp.size()>0){
                   result=usertemp;
                   break;
               }
           }
       }
       if (result.containsKey("Name")){
           result.put("authorization",true);
       }
       else {
           result.put("authorization",false);
       }
       return result;
   }
   /**
    * Возвращает данные из таблицы пользователи по установленным условиям
    * @param data
    * @return 
    */
   public HashMap getUser(HashMap data){
       HashMap user = new HashMap();
       GetElementsArray tt = new GetElementsArray("mySql","пользователи");
       try {
           HashMap usl = new HashMap();
           usl.putAll(data);
           ArrayList temp=tt.GetArray(usl, null, 0, 0);
           if (temp!=null){
               if (!temp.isEmpty()){
                user=(HashMap) temp.get(0);
               }
           }
           
       } catch (SQLException ex) {
           Logger.getLogger(UserClass.class.getName()).log(Level.SEVERE, null, ex);
       }
       
   return user;    
  }
   /**
    * Вовращает Данные по доступу для пользователя с заданным ID
    * @param UserID
    * @return 
    */
   public HashMap getUserRole(String UserID){
       HashMap result =  new HashMap();
       HashMap Userusl= new HashMap();
       Userusl.put("ID", UserID);
       HashMap User = getUser(Userusl);
       GetElementsArray t = new GetElementsArray("mySql","users_roles_data");
       HashMap usl = new HashMap();
       usl.put("Role_ID", User.get("Role").toString());
        try {
            ArrayList resultArr=t.GetArray(usl, null, 0, 0);
            for (Object row: resultArr){
                HashMap temp = (HashMap)row;
                result.put(temp.get("Name").toString(), temp.get("Status").toString());
            }
        } catch (SQLException ex) {
            Logger.getLogger(UserClass.class.getName()).log(Level.SEVERE, null, ex);
        }
       return result;
   }
    /**
     *Преобразует класс HashMap с данными пользователя в класс user
     * @param userhash -HashMap с данными пользователя
     * @return- Класс user 
     */
    public User HashMapToUser (HashMap userhash){
      User user = new User(); 
      if (userhash.get("NName")!=null){
       user.setName(userhash.get("NName").toString());
      }
      if (userhash.get("Fname")!=null){
       user.setFName(userhash.get("Fname").toString());
      }
      if (userhash.get("PName")!=null){
       user.setPName(userhash.get("PName").toString());
      }
      if (userhash.get("Комплекс")!=null){
       user.setComplex(userhash.get("Комплекс").toString());
      }
       if (userhash.get("Отдел")!=null){
       user.setOtdel(userhash.get("Отдел").toString());
      }
       if (userhash.get("Email")!=null){
       user.setEmail(userhash.get("Email").toString());
      } 
       if (userhash.get("Phone")!=null){
       user.setPhone(userhash.get("Phone").toString());
      } 
       if (userhash.get("AccessLevel")!=null){
       user.setAccessLevel(Integer.valueOf(userhash.get("AccessLevel").toString()));
      } 
      
       user.setUserID(Integer.parseInt(userhash.get("ID").toString()));
       if (userhash.get("Email_pass")!=null){
       user.setEmailPass(userhash.get("Email_pass").toString());
       }
       if (userhash.get("morion_email")!=null){
       user.setMorionEmail(userhash.get("morion_email").toString());
       }
      return user;
   }
  public HashMap UserToHashMap (User user){
      HashMap userhash = new HashMap(); 
      userhash.put("Name", user.getUser());
                userhash.put("NName", user.getName());
                userhash.put("Fname", user.getFName());
                userhash.put("PName", user.getPName());
                userhash.put("AccessLevel", user.getAccessLevel());
                userhash.put("email", user.getEmail());
                userhash.put("phone", user.getPhone());
                userhash.put("Комплекс", user.getComplex());
                userhash.put("Отдел", user.getOtdel());
                userhash.put("Password", user.getPassword());
      return userhash;
   }
    public boolean saveUser(User user){
    boolean t=true;
         try
           {
                SaveIntoBase sv= new SaveIntoBase("mySql","пользователи");
                t=sv.insert(UserToHashMap(user));
           }
           catch (Exception e)
           {   
               t=false;
               
               System.err.println ("Cannot connect to database server");
           }
         return t;
}      
     public  String getLogin (int login){
       String templogin = null;
        GetElementByID t = new GetElementByID("mySql","пользователи");
        try {
            templogin=t.get(String.valueOf(login),"Name","ID");
        } catch (SQLException ex) {
            Logger.getLogger(UserClass.class.getName()).log(Level.SEVERE, null, ex);
        }
       return templogin; 
        
   }
}
