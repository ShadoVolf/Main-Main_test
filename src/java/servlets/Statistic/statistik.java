/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Statistic;

import Admin.DB.Connect.Connect;
import static java.lang.Math.abs;
import static java.lang.Math.pow;
import static java.lang.Math.sqrt;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;



/**
 *
 * @author dima
 */
public class statistik {
    private class number {
        public String Serial;
        public int N=0;
        
      public String getNString(){
          String t = null;
          StringBuilder s= new StringBuilder();
          s.append(Serial);
          if (N<10){
              s.append("000");
          }
          else if (N>=10 & N<100){
              s.append("00");
          }
          else if (N>=100 & N<1000){
              s.append("0");
          }
          s.append(String.valueOf(N));
          t=s.toString();
          return t;
       }  
      public  void parseNumber(String t){
        Serial=t.substring(0,2);
        N=Integer.valueOf(t.substring(2));
       
    }
        
    }
    
    public Vector getMsk(HashMap data) throws SQLException, ParseException{
        Vector result = new Vector();
        Connection base = Connect.getConnection("mySql");
        String pattern = "MM/dd/yyyy";
        String sql="Select MSK,Begin,End,Name,Date,NomKod from marker where Name='"+
                data.get("Spc").toString()+"'";
        Date firstDate = null,lastDate = null;
        if (data.get("FirstDate")!=null){
            HashMap datalocal = (HashMap)data.get("FirstDate");
            sql=sql+" AND Year>='"+datalocal.get("year").toString()+"'";
            String first=datalocal.get("month").toString()+"/"+datalocal.get("day").toString()+"/"+datalocal.get("year").toString();
            firstDate= parseStrToDate(first,pattern);
        }
        if (data.get("LastDate")!=null){
           HashMap datalocal = (HashMap)data.get("LastDate"); 
           sql=sql+" AND Year<='"+datalocal.get("year").toString()+"'";
           String last=datalocal.get("month").toString()+"/"+datalocal.get("day").toString()+"/"+datalocal.get("year").toString();
            lastDate= parseStrToDate(last,pattern);
        }
      Vector Fields = new Vector();
      Fields.addElement("MSK");
      Fields.addElement("Begin");
      Fields.addElement("End");
      Fields.addElement("Name");
      Fields.addElement("Date");
      Fields.addElement("NomKod");
        Statement st = base.createStatement();
        ResultSet rs=st.executeQuery(sql);
        
         while(rs.next()){
             Vector temp = new Vector();
             String DateBD=rs.getString("Date");
                 Date local =parseStrToDate(DateBD,"MM/dd/yy h:mm a");
             if (firstDate!=null & lastDate!=null){
                 if (local.compareTo(firstDate)>=0 & local.compareTo(lastDate)<=0){
                     for (Object Field : Fields) {
                           temp.addElement(rs.getString(Field.toString()));
                       }
                     result.addElement(temp);
                 }    
             }
             else if(firstDate!=null & lastDate==null){
                 if (local.compareTo(firstDate)>=0){
                     for (Object Field : Fields) {
                           temp.addElement(rs.getString(Field.toString()));
                       }
                     result.addElement(temp);
                 }    
             }
             else if(firstDate==null & lastDate!=null){
                  if (local.compareTo(lastDate)<=0){
                     for (Object Field : Fields) {
                           temp.addElement(rs.getString(Field.toString()));
                       }
                     result.addElement(temp);
                 }    
             }
             
         }
        return result;
    }
    public Vector solveStatistik(Vector data){
        ArrayList list = (ArrayList)data.get(0);
        int ID =(Integer)data.get(1);
        Vector result = new Vector();
        Map <String,HashMap> lot = new HashMap<String,HashMap>();
        for (Iterator it = list.iterator(); it.hasNext();) {
            Map  d = new HashMap();
            HashMap list1 = (HashMap) it.next();
            ArrayList mskList = (ArrayList)list1.get("MSK");
            HashMap mskData =(HashMap)list1.get("MSKdata");
            HashMap r=getMskNumbers(mskList,mskData,ID); 
            
            createTempSqlTable((ArrayList)r.get("N"),(ArrayList) r.get("Date"),ID);
            
            try {
                Connection base = Connect.getConnection("mySql");
               Statement st = base.createStatement();
                ArrayList P = (ArrayList)list1.get("Parameters");
                ResultSet rs = st.executeQuery(getSelectSqlStr(ID,P));
                  ResultSetMetaData meta = (ResultSetMetaData) rs.getMetaData();
                  int k=meta.getColumnCount();
                  Vector Fields =new Vector();
                  for (int y=0;y<k;y++){
                 Fields.addElement(meta.getColumnLabel(y+1));
                 }
               
                ArrayList datalist=new ArrayList();
                ArrayList nums = new ArrayList();
                
                while (rs.next()){
                     
                     HashMap t = new HashMap();
                    for (Iterator it1 = Fields.iterator(); it1.hasNext();) {
                        String Field = (String) it1.next();
                        if (Field.equals("DateR")){
                            t.put(Field, parseStrToDate(rs.getString(Field),"dd.MM.yyyy hh:mm:ss"));
                        }
                        else if (Field.equals("DateMarker")){
                            t.put(Field, parseStrToDate(rs.getString(Field),"MM/dd/yy h:mm a"));
                        }
                        else {
                            t.put(Field, rs.getString(Field));
                        }
        
                        
                    } 
                    if (nums.contains(rs.getString("N"))){
                        Integer index= nums.indexOf(rs.getString("N"));
                        HashMap h = (HashMap)datalist.get(index);
                        if (Integer.valueOf(h.get("ID").toString())<Integer.valueOf(rs.getString("ID"))){
                            datalist.set(index, t);
                            
                        }
                    }
                    else {
                       datalist.add(t); 
                       nums.add(rs.getString("N"));
                    }
                    
                }
               
                d.put("Data", datalist);
                d.put("N", nums);
                LinkedHashMap avg= new LinkedHashMap();
                LinkedHashMap t_an_anomal=SolveStat(datalist,Integer.valueOf(list1.get("DateType").toString()),Integer.valueOf(list1.get("Period").toString()),avg,false);
                d.put("Stat",t_an_anomal);
                LinkedHashMap t_anomal=SolveStatA(datalist,Integer.valueOf(list1.get("DateType").toString()),Integer.valueOf(list1.get("Period").toString()),t_an_anomal,false,avg);
                d.put("Stat_A",t_anomal);
            } catch (SQLException ex) {
                Logger.getLogger(statistik.class.getName()).log(Level.SEVERE, null, ex);
            }
            
           lot.put(String.valueOf(list.indexOf(list1)), (HashMap) d);
        }
        result.addElement(lot);
        return result;
                
    }
    private HashMap getMskNumbers(ArrayList Msk,HashMap MskData,Integer ID){
        ArrayList result_N = new ArrayList();
        ArrayList result_date = new ArrayList();
        HashMap result = new HashMap();
        for (Iterator it = Msk.iterator(); it.hasNext();) {
            String Msk1 = (String)it.next();
            HashMap Mskdata=(HashMap)MskData.get(Msk1);
            String Begin =Mskdata.get("Begin").toString();
            String End =Mskdata.get("End").toString();
            String Msk_Date=Mskdata.get("Date").toString();
            if (Begin.length()==6 & End.length()==6){
               number BeginN= new number();
               BeginN.parseNumber(Begin);
               number EndN= new number();
               EndN.parseNumber(End);
               ArrayList <String> temp = new ArrayList <String>(EndN.N-BeginN.N);
               ArrayList <String>  temp_date = new ArrayList<String>(EndN.N-BeginN.N);
               if (EndN.N>=BeginN.N){
                   
                   for (int i=BeginN.N;i<=EndN.N;i++){
                       number tempN = new number();
                       tempN.N=i;
                       tempN.Serial=BeginN.Serial;
                       temp.add(tempN.getNString());
                       temp_date.add(Msk_Date);
                   }
                   
               }
               else {
                    for (int i=BeginN.N;i<=999;i++){
                        number tempN = new number();
                       tempN.N=i;
                       tempN.Serial=BeginN.Serial;
                       temp.add(tempN.getNString());
                       temp_date.add(Msk_Date);
                   }
                   for (int i=1;i<=EndN.N;i++){
                        number tempN = new number();
                       tempN.N=i;
                       tempN.Serial=BeginN.Serial;
                       temp.add(tempN.getNString());
                       temp_date.add(Msk_Date);
                   }
               }
              result_N.addAll(temp); 
              result_date.addAll(temp_date);
            }
        }
        result.put("N", result_N);
        result.put("Date", result_date);
        return result;
    }
    
   private boolean createTempSqlTable(ArrayList N,ArrayList D,Integer ID){
         boolean t= true;
       try {
          
            Connection base = Connect.getConnection("mySql");
            Statement st = base.createStatement();
            st.executeUpdate(createSqlStr(ID));
            StringBuilder s1 = new StringBuilder();
            s1.append("TRUNCATE TABLE `Stat_Numbers_");
            s1.append(String.valueOf(ID));
            s1.append("`");
            st.executeUpdate(s1.toString());
            st.close();
            st=base.createStatement();
            StringBuilder s = new StringBuilder();
            s.append("INSERT INTO `Stat_Numbers_");
            s.append(String.valueOf(ID));
            s.append("` (SN, DateMarker) VALUES ");
             for (int i=0;i<N.size();i++) {
                
                 s.append("('");
                 s.append(N.get(i));
                 s.append("','");
                 s.append(D.get(i));
      
                 s.append("'),");
                 
             }
             s.deleteCharAt(s.length()-1);
             s.append(";");
             st.executeUpdate(s.toString());
             st.close();
             
            
        } catch (SQLException ex) {
            Logger.getLogger(statistik.class.getName()).log(Level.SEVERE, null, ex);
        }
        return t;
   } 
   private String createSqlStr(Integer ID){
       String sql;
       StringBuilder s = new StringBuilder();
       String id = String.valueOf(ID);
        s.append("CREATE TABLE IF NOT EXISTS `Stat_Numbers_");
      // s.append("CREATE TEMPORARY TABLE IF NOT EXISTS `Stat_Numbers_");
       s.append(id);
       s.append("`");
       s.append("(`SN` CHAR(8) character set cp1251 NOT NULL,`DateMarker` CHAR(30) character set cp1251) ENGINE=MEMORY ROW_FORMAT=FIXED DEFAULT CHARSET=cp1251;");
       sql=s.toString();
       return sql;
   }
   private LinkedHashMap SolveStat(ArrayList data,int date_type,int Period,LinkedHashMap lastresult,boolean AVG){
       LinkedHashMap<String,HashMap> result = new LinkedHashMap<String,HashMap>();
       int curentDate=0;
       int saveDate=0;
       int per=0; 
       int count=0;
       HashMap ff = (HashMap)data.get(0);
        Date localDate_s = new Date();
              switch (date_type){
                  case 1:
                      localDate_s=(Date)ff.get("DateMarker");
                      break;
                  case 2:
                      localDate_s=(Date)ff.get("DateR");
                      break;
                      
              }
              GregorianCalendar c_Date_1 = new GregorianCalendar();
              c_Date_1.setGregorianChange(localDate_s);
              if (Period<=2){
                 saveDate=c_Date_1.getWeekYear();
                 per=Period+1;
              }
              else if (Period>2){
                 saveDate=c_Date_1.getGregorianChange().getMonth();
                 switch (Period){
                     case 3:
                         per=1;
                         break;
                     case 4:
                         per=3;
                         break;
                     case 5:
                         per=5;
                         break;
                     case 6:
                         per=12;
                         break;
                 }
              }
         HashMap<String,HashMap> res = new HashMap<String,HashMap>();
       for (Iterator it=data.iterator();it.hasNext();){
           HashMap <String,?> data_h = (HashMap)it.next();
           
            Date localDate = new Date();
              switch (date_type){
                  case 1:
                      localDate=(Date)data_h.get("DateMarker");
                      break;
                  case 2:
                      localDate=(Date)data_h.get("DateR");
                      break;
                      
              }
              GregorianCalendar c_Date = new GregorianCalendar();
              c_Date.setGregorianChange(localDate);
              if (Period<=2){
                 curentDate=c_Date.getWeekYear();  
              }
              else if (Period>2){
                 curentDate=c_Date.getGregorianChange().getMonth();
              }
              if (curentDate-saveDate>=per & res.size()>0){
               result.put(String.valueOf(saveDate), res);
               res = new HashMap();
               saveDate=curentDate;
               count=1;
               }
              else {
                  count++;
              }
           for (String key : data_h.keySet()){
               double sum = 0;
               
             
               if (!key.equals("N") & !key.equals("DateR") & !key.equals("DateMarker") & !key.equals("ID") &!key.equals("Measure_ID")){
                     HashMap<String,String> stat_data;
               if (res.containsKey(key)){
                 stat_data=(HashMap)res.get(key);
               }
               else {
                   stat_data= new HashMap();
               }   
               double g;
                 if (data_h.get(key)!=null){
                    g = Double.valueOf(data_h.get(key).toString());
                 }
                 else {
                     g=0;
                 }
                   sum=0;
                   if (stat_data.containsKey("Sum")){
                          sum=Double.valueOf(stat_data.get("Sum"));
                   }
                   sum =g+sum;
                   
                   double avg=sum/count;
                   
                   stat_data.put("Sum", String.valueOf(sum));
                   stat_data.put("Avg", String.valueOf(avg));
                   stat_data.put("Count", String.valueOf(count));
                   if (lastresult.size()>0 & AVG==true){
                       if (lastresult.containsKey(String.valueOf(curentDate))){
                           HashMap AVG_Par = (HashMap)lastresult.get(String.valueOf(curentDate));
                           if (AVG_Par.containsKey(key)){
                            HashMap AVG_Par_stat = (HashMap)AVG_Par.get(key);
                            double sum2=0;
                            if (stat_data.containsKey("Sum2")){
                                sum2=Double.valueOf(stat_data.get("Sum2"));
                            }
                            double avgf=Double.valueOf(AVG_Par_stat.get("Avg").toString());
                            double sum2_cur=pow((g-avgf),2);
                            sum2=sum2+sum2_cur;
                            stat_data.put("Sum2", String.valueOf(sum2));
                            double sko=sqrt(sum2/count);
                            stat_data.put("stDev", String.valueOf(sko));
                           }
                           
                       }
                   }
        
                   
                   res.put(key, stat_data);
               }
           }    
       }
       result.put(String.valueOf(curentDate), res); 
       if (lastresult.size()==0){
           result=SolveStat(data,date_type,Period,result,true);   
          }
       return result;
   }
    private LinkedHashMap SolveStatA(ArrayList data,int date_type,int Period,LinkedHashMap lastresult,boolean AVG,LinkedHashMap avgResult){
       LinkedHashMap<String,HashMap> result = new LinkedHashMap<String,HashMap>();
       int curentDate=0;
       int saveDate=0;
       int per=0; 
       int count=0;
       HashMap ff = (HashMap)data.get(0);
        Date localDate_s = new Date();
              switch (date_type){
                  case 1:
                      localDate_s=(Date)ff.get("DateMarker");
                      break;
                  case 2:
                      localDate_s=(Date)ff.get("DateR");
                      break;
                      
              }
              GregorianCalendar c_Date_1 = new GregorianCalendar();
              c_Date_1.setGregorianChange(localDate_s);
              if (Period<=2){
                 saveDate=c_Date_1.getWeekYear();
                 per=Period+1;
              }
              else if (Period>2){
                 saveDate=c_Date_1.getGregorianChange().getMonth();
                 switch (Period){
                     case 3:
                         per=1;
                         break;
                     case 4:
                         per=3;
                         break;
                     case 5:
                         per=5;
                         break;
                     case 6:
                         per=12;
                         break;
                 }
              }
         HashMap<String,HashMap> res = new HashMap<String,HashMap>();
       for (Iterator it=data.iterator();it.hasNext();){
           HashMap <String,?> data_h = (HashMap)it.next();
           
            Date localDate = new Date();
              switch (date_type){
                  case 1:
                      localDate=(Date)data_h.get("DateMarker");
                      break;
                  case 2:
                      localDate=(Date)data_h.get("DateR");
                      break;
                      
              }
              GregorianCalendar c_Date = new GregorianCalendar();
              c_Date.setGregorianChange(localDate);
              if (Period<=2){
                 curentDate=c_Date.getWeekYear();  
              }
              else if (Period>2){
                 curentDate=c_Date.getGregorianChange().getMonth();
              }
              if (curentDate-saveDate>=per & res.size()>0){
               result.put(String.valueOf(saveDate), res);
               res = new HashMap();
               saveDate=curentDate;
               count=1;
               }
           if (lastresult.containsKey(String.valueOf(curentDate))){
               HashMap avg_1 = (HashMap)lastresult.get(String.valueOf(curentDate));
               
           for (String key : data_h.keySet()){
               double sum = 0;
               
             if (avg_1.containsKey(key)){
                 HashMap avg_par_1= (HashMap)avg_1.get(key);
               if (!key.equals("N") & !key.equals("DateR") & !key.equals("DateMarker") & !key.equals("ID") &!key.equals("Measure_ID")){
                     HashMap<String,String> stat_data;
               if (res.containsKey(key)){
                 stat_data=(HashMap)res.get(key);
               }
               else {
                   stat_data= new HashMap();
               }  
                   double avg_par =Double.valueOf(avg_par_1.get("Avg").toString());
                   double stdev_par=Double.valueOf(avg_par_1.get("stDev").toString());
                   double count_last=Integer.valueOf(avg_par_1.get("Count").toString());
                   double g;
                   if (data_h.get(key)!=null){
                    g = Double.valueOf(data_h.get(key).toString());
                   }
                   else {
                       g=0;
                   }
                   if (!Anomal(g,avg_par,stdev_par)){
                   sum=0;
                   if (stat_data.containsKey("Sum_A")){
                          sum=Double.valueOf(stat_data.get("Sum_A"));
                   }
                   count=0;
                    if (stat_data.containsKey("Count_A")){
                          count=Integer.valueOf(stat_data.get("Count_A"));
                   }
                   sum =g+sum;
                   count++;
                   double avg=sum/count;
                   
                   stat_data.put("Sum_A", String.valueOf(sum));
                   stat_data.put("Avg_A", String.valueOf(avg));
                   stat_data.put("Count_A", String.valueOf(count));
                   stat_data.put("Count", String.valueOf(count_last));
                   if (avgResult.size()>0 & AVG==true){
                       if (avgResult.containsKey(String.valueOf(curentDate))){
                           HashMap AVG_Par = (HashMap)avgResult.get(String.valueOf(curentDate));
                           if (AVG_Par.containsKey(key)){
                            HashMap AVG_Par_stat = (HashMap)AVG_Par.get(key);
                            double sum2=0;
                            if (stat_data.containsKey("Sum2_A")){
                                sum2=Double.valueOf(stat_data.get("Sum2_A"));
                            }
                            double avgf=Double.valueOf(AVG_Par_stat.get("Avg_A").toString());
                            double sum2_cur=pow((g-avgf),2);
                            sum2=sum2+sum2_cur;
                            stat_data.put("Sum2_A", String.valueOf(sum2));
                            double sko=sqrt(sum2/count);
                            stat_data.put("stDev_A", String.valueOf(sko));
                           }
                           
                       }
                   }
        
                   
                   res.put(key, stat_data);
               }
               }
           }    
           }
       }
       }
       result.put(String.valueOf(curentDate), res); 
       if (avgResult.size()==0){
          result= SolveStatA(data,date_type,Period,lastresult,true,result);   
          }
      /* boolean tst=false;
       for (Iterator it=result.entrySet().iterator();it.hasNext();){
           HashMap<String,HashMap> res_1=(HashMap)it.next();
           for (String key : res_1.keySet()){
               HashMap par_stat= (HashMap)res_1.get(key);
               if (Integer.valueOf(par_stat.get("Count").toString())!=Integer.valueOf(par_stat.get("Count_A").toString())){
                   tst=true;
               }
           }
       }
       if (tst){
         result= SolveStatA(data,date_type,Period,lastresult,true,result);   
       }*/
       return result;
   }
    private boolean Anomal(double value,double avg,double stdev){
        boolean result=false;
        double b=abs((value-avg)/stdev);
        if (b>7){
            result=true;
        }
        return result;
    }
   private String getSelectSqlStr(Integer ID, ArrayList P){
       String result = null;
       StringBuilder s = new StringBuilder();
       HashMap list=ParametersList.get();
       ArrayList<String> p_real=new ArrayList<String>();
       for (Iterator it=P.iterator();it.hasNext();){
           String PP = (String)it.next();
           p_real.add(list.get(PP).toString());
           
       }
       s.append("SELECT `psidata`.`N`,`ID`,`Measure_ID`,`DateR`,`DateMarker`,");
        for (Iterator it = p_real.iterator(); it.hasNext();) {
            String P1 = (String)it.next();
            s.append("`");
            s.append(P1);
            s.append("`,");
        }
        s.deleteCharAt(s.length()-1); 
       s.append(" FROM `psidata`,`Stat_Numbers_");
       s.append(String.valueOf(ID));
       s.append("` WHERE `Stat_Numbers_");
       s.append(String.valueOf(ID));
       s.append("`.`SN`=`psidata`.`N` And Status2='Good' Order By N");
       result=s.toString();
       return result;
   }
   private Date parseStrToDate(String datastr,String pattern){
       Date data = new Date();
        SimpleDateFormat format = new SimpleDateFormat();
        format.applyPattern(pattern);
        try {
            data= format.parse(datastr);
        } catch (ParseException ex) {
            Logger.getLogger(statistik.class.getName()).log(Level.SEVERE, null, ex);
        }
       return data;
   }
    
}
