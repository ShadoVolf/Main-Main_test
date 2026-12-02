/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Login;

import java.util.HashMap;

/**
 *
 * @author DIma
 */
public class User {
   
   public String getUser(){return user;}
   public void setUser(String user){this.user = user;}
   public String getPassword(){return password;}
   public void setPassword(String password){this.password = password;}
   public String getEmail(){return email;}
   public void setEmail(String email){this.email = email;}
   public String getPhone(){return phone;}
   public String getMorionEmail(){return MorionEmail;}
   public void setMorionEmail(String MorionEmail){this.MorionEmail = MorionEmail;}
   public String getEmailPass(){return EmailPass;}
   public void setEmailPass(String EmailPass){this.EmailPass = EmailPass;}
   public void setPhone(String phone){this.phone = phone;}
   public String getComplex(){return complex;}
   public void setComplex(String complex){this.complex = complex;}
   public String getOtdel(){return otdel;}
   public void setOtdel(String otdel){this.otdel = otdel;}
   public String getName(){return name;}
   public void setName(String name){this.name = name;}
   public String getFName(){return Fname;}
   public void setFName(String Fname){this.Fname = Fname;}
   public String getPName(){return Pname;}
   public void setPName(String Pname){this.Pname = Pname;}
   public int getAccessLevel(){return AccessLevel;}
   public void setAccessLevel(int AccessLevel){this.AccessLevel = AccessLevel;}
   public int getUserID(){return ID;}
   public void setUserID(int ID){this.ID = ID;}
   public String getEKey(){return eKey;}
   public void setEKey(String ID){this.eKey = ID;}
   public final static String[] UserTables={"ID","Name","Password","Допуск","SaundersID","MarkerID","DataBaseID","AccessLevel",
       "Email","Phone","Комплекс","Отдел","Access","Printer","Fname","PName","NName","BarCodeData","morion_email","Email_pass",
       "PH_Login","eKey"};   
   private int ID;
   private String user;
   private String password;
   private String email;
   private String MorionEmail;
   private String EmailPass;
   private String phone;
   private String complex;
   private String otdel;
   private String name;
   private String Fname;
   private String Pname;
   private int AccessLevel;
   private String eKey;
}
