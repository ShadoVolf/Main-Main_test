/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.service;


import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author Dima
 */
public class Search {
    
     public Vector SearchSimple(Vector data, HashMap base, Vector Fields, String Sort){
     Vector result = new Vector();
     result.addElement(Fields);
         for (Iterator it = data.iterator(); it.hasNext();) {
             Object data1 = it.next();
             GetElementsArray temp = new GetElementsArray(base.get("DB").toString(),base.get("Table").toString());
             HashMap usl = new HashMap();
             usl.put("MSK", (String)data1);
             usl.put("Sort", Sort);
             Vector result_i= temp.GetElementsVector(usl, Fields, "Asc");
             result.addElement(result_i);
         }
     return result;
 }   
     
  public Vector SearchPSI(Vector data){
      Vector result = new Vector();
      Vector resultHead = new Vector();
      resultHead.addElement("Номер");
      resultHead.addElement("МСК");
      resultHead.addElement("Замер");
      resultHead.addElement("Спецификация");
      resultHead.addElement("Оператор");
      resultHead.addElement("Файл");
      resultHead.addElement("Дата");
      resultHead.addElement("Всего");
      resultHead.addElement("Годных");
      resultHead.addElement("Брак");
      resultHead.addElement("Номер");
      resultHead.addElement("Аномальных");
      resultHead.addElement("Незамеров");
      resultHead.addElement("Выход годных");
      result.add(resultHead);
       Vector Fields = new Vector();
          Fields.addElement("N");
          Fields.addElement("MSK");
          Fields.addElement("Measure_ID");
           Fields.addElement("File");
           Fields.addElement("Operator");
            Fields.addElement("Spc");
        Vector FieldsPSI = new Vector();
        FieldsPSI.addElement("atall");
        FieldsPSI.addElement("DateEnd");
        FieldsPSI.addElement("Good");
        FieldsPSI.addElement("Bad");
        FieldsPSI.addElement("Anomal");
        FieldsPSI.addElement("Nezamer");
        FieldsPSI.addElement("transatN");
        Vector FieldsJournalPsi = new Vector();
        FieldsJournalPsi.addElement("alln");
        FieldsJournalPsi.addElement("Good");
        FieldsJournalPsi.addElement("Bad");
        FieldsJournalPsi.addElement("Dater");
        FieldsJournalPsi.addElement("Per");
        FieldsJournalPsi.addElement("Anomal");
        FieldsJournalPsi.addElement("Nezamer");
        FieldsJournalPsi.addElement("Machine");
      for (Iterator it=data.iterator();it.hasNext();){
          Object data1=it.next();
          Vector resultPSI = new Vector();
          GetElementsArray t = new GetElementsArray("mySql","psidata");
          HashMap usl = new HashMap();
          usl.put("Sort", "N");
          usl.put("N", data1.toString());
          try {
              resultPSI=t.GetElementsHashMap(usl, Fields,0,0);
          } catch (SQLException ex) {
              Logger.getLogger(Search.class.getName()).log(Level.SEVERE, null, ex);
          }
           for (Object resultPSI1 : resultPSI) {
              GetElementsArray psi = new GetElementsArray("mySql","psi_journal");
              Vector resultJPsi= new Vector();
              HashMap uslPsi = new HashMap();
              uslPsi.put("Sort", "0");
              HashMap temp = (HashMap) resultPSI1;
              if (!temp.get("Measure_ID").toString().equals("-1")){
                  uslPsi.put("Measure_ID",temp.get("Measure_ID").toString());
              }
              else {
                  uslPsi.put("MSK",temp.get("MSK").toString());
              }
              try {
                  resultJPsi=psi.GetElementsHashMap(uslPsi, FieldsJournalPsi,0,0);
              } catch (SQLException ex) {
                  Logger.getLogger(Search.class.getName()).log(Level.SEVERE, null, ex);
              }
              if (resultJPsi.size()>0){ 
                  GetElementByID  tt = new GetElementByID("mySql","machines");
                  HashMap jornal = (HashMap) resultJPsi.get(0);
                  String mac = null;
                  try {
                      mac= tt.get(jornal.get("Machine").toString(),"Name", "ID");
                  } catch (SQLException ex) {
                      Logger.getLogger(Search.class.getName()).log(Level.SEVERE, null, ex);
                  }
                  jornal.put("Machine", mac);
                  temp.putAll(jornal);
                 
              }
              else {
              GetElementsArray psi1 = new GetElementsArray("mySql","psi");
              Vector resultJPsi_1= new Vector();
              HashMap uslPsi_1 = new HashMap();
              uslPsi_1.put("Sort", "0");
              HashMap temp1 = (HashMap) resultPSI1;
              if (!temp1.get("Measure_ID").toString().equals("-1")){
                  uslPsi_1.put("Measure_ID",temp.get("Measure_ID").toString());
              }
              else {
                  uslPsi_1.put("Msk",temp.get("MSK").toString());
              }
              try {
                  resultJPsi_1=psi1.GetElementsHashMap(uslPsi, FieldsPSI,0,0);
              } catch (SQLException ex) {
                  Logger.getLogger(Search.class.getName()).log(Level.SEVERE, null, ex);
              }
              if (resultJPsi_1.size()>0){  
                  HashMap psiHash = (HashMap)resultJPsi.get(0);
                  temp1.put("Machine", psiHash.get("transatN").toString());
                  temp1.put("Good", psiHash.get("Good").toString());
                  temp1.put("Bad", psiHash.get("Bad").toString());
                  temp1.put("alln", psiHash.get("atall").toString());
                  temp1.put("Dater", psiHash.get("DateEnd").toString());
                  temp1.put("Anomal", psiHash.get("Anomal").toString());
                  temp1.put("Nezamer", psiHash.get("Nezamer").toString());
                  Integer good = Integer.parseInt(psiHash.get("Good").toString());
                  Integer all =Integer.parseInt(psiHash.get("atall").toString());
                  if (all>0){
                      float per=(good/all)*100;
                    temp1.put("Per", String.valueOf(per));  
                  }
                  
                 
              }
              }
              
          }
           
           for (Iterator it2= resultPSI.iterator(); it2.hasNext();){
              Vector resulttemp= new Vector();
              HashMap resultData=(HashMap)it2.next();
              resulttemp.addElement(resultData.get("N").toString());
              resulttemp.addElement(resultData.get("MSK").toString());
              resulttemp.addElement(resultData.get("Measure_ID").toString());
              resulttemp.addElement(resultData.get("Spc").toString());
              resulttemp.addElement(resultData.get("Operator").toString());
              resulttemp.addElement(resultData.get("File").toString());
              resulttemp.addElement(resultData.get("Dater").toString());
              resulttemp.addElement(resultData.get("alln").toString());
              resulttemp.addElement(resultData.get("Good").toString());
              resulttemp.addElement(resultData.get("Bad").toString());
              resulttemp.addElement(resultData.get("Anomal").toString());
              resulttemp.addElement(resultData.get("Nezamer").toString());
              resulttemp.addElement(resultData.get("Per").toString());
              resulttemp.addElement(resultData.get("Machine").toString());
              result.add(resulttemp);
           }
         
          
      }
      return result;
  }   
     public Vector SearchByN(Vector data, HashMap base, Vector Fields){
         Vector result = new Vector();
         Vector Fields1=new Vector();
                         Fields1.addElement("MSK");
                        Fields1.addElement("Спецификация");
                        Fields1.addElement("Begin");
                        Fields1.addElement("End");
                        Fields1.addElement("Количество");
                        Fields1.addElement("Дата");
                        Fields1.addElement("Код МСК");
                        Fields1.addElement("Код Номенклатуры");
                        Fields1.addElement("Оператор");
         result.addElement(Fields1);
         try
           {
                Connection con = Connect.getConnection(base.get("DB").toString());
                
                for(Iterator it = data.iterator(); it.hasNext();){
                    Object data1 = it.next();
                    Statement st=con.createStatement();
                    String N = data1.toString();
                    int n= Integer.parseInt(N.substring(2));
                    String sql="Select * from `marker` where `begin` like '%"+N.substring(0,2)+"%' or `end` like '%"+N.substring(0,2)+"%'";
                    ResultSet rs=st.executeQuery(sql);
                      String begin;
                      String end;
                      if (Fields==null){
                              ResultSetMetaData meta = (ResultSetMetaData) rs.getMetaData();
                             Fields =new Vector();
                             for (int y=0;y<meta.getColumnCount();y++){
                                Fields.addElement(meta.getColumnLabel(y+1));
                                  }
                        }
                while (rs.next()){
                    begin=rs.getString("Begin");
                    end=rs.getString("End");
                 if (begin.substring(0,2).equals(end.substring(0,2))){
                    if (n>=Integer.parseInt(begin.substring(2)) &  n<=Integer.parseInt(end.substring(2))){
                        Vector g = new Vector();
                        g.addElement(N);
                        for (Iterator it1 = Fields.iterator(); it1.hasNext();) {
                              Object Field = it1.next();
                                g.addElement(rs.getString(Field.toString()));
                              }
                        result.addElement(g);
                    }
                }
                else if (begin.substring(0,2).equals(N.substring(0,2))){
                    if (n>=Integer.parseInt(begin.substring(2)) &  n<=9999){
                        Vector g = new Vector();
                        g.addElement(N);
                       for (Iterator it1 = Fields.iterator(); it1.hasNext();) {
                              Object Field = it1.next();
                                g.addElement(rs.getString(Field.toString()));
                              }
                        result.addElement(g);
                    }
                }
                else if (end.substring(0,2).equals(N.substring(0,2))){
                    if (n<=Integer.parseInt(end.substring(2)) &  n>0){
                        Vector g = new Vector();
                        g.addElement(N);
                        for (Iterator it1 = Fields.iterator(); it1.hasNext();) {
                              Object Field = it1.next();
                                g.addElement(rs.getString(Field.toString()));
                              }
                        result.addElement(g);
                    }
                } 
            }
               
                st.close();
                
                }
            con.close();    
           }
           catch (SQLException e)
           {   
               
              
           } catch (NumberFormatException e) {
         }

         return result;
     }
     
    
}
