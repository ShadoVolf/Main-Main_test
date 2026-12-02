/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.archive;

import Admin.DB.Read.GetElementsArray;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import servlets.PageCount;

/**
 *
 * @author User
 */
public class ArchiveData {
    public  int getPageNumbers(HashMap Filtr){
        int k;
        PageCount c = new PageCount("mySql","archive_files");
        k=c.getPageCount(Filtr, 200);     
        return k;
    }
   public Vector getYear(){
        Vector temp;
        GetElementsArray tt=  new GetElementsArray("mySql","archive_files");
        HashMap<String,String> tempM = new HashMap<String,String>();
        tempM.put("Sort", "0");
        temp=tt.GetDistinctElements(tempM, "Year");
        return temp;
    }
    public Vector getMonth(String Year){
        Vector temp;
        GetElementsArray tt=  new GetElementsArray("mySql","archive_files");
        HashMap<String,String> tempM = new HashMap<String,String>();
        tempM.put("Year", Year);
        tempM.put("Sort", "Month");
        temp=tt.GetDistinctElements(tempM, "Month");
        return temp;
    }
       public Vector getDate(String Year,String Month){
        Vector temp;
        GetElementsArray tt=  new GetElementsArray("mySql","archive_files");
        HashMap<String,String> tempM = new HashMap<String,String>();
        tempM.put("Year", Year);
        tempM.put("Month", Month);
        tempM.put("Sort", "Date");
        temp=tt.GetDistinctElements(tempM, "Date");
        return temp;
    }
  /**
   * Получаем таблицу данных в соотвесвии с фильтром таблицы archive_files
   * @param Filtr
   * @return 
   */
   public Vector getTable(HashMap Filtr){
       Vector data = new Vector();
       
       HashMap usl=new HashMap();
           Set gg=Filtr.keySet();
    Object[] te=gg.toArray();
       for (int i=0;i<Filtr.size();i++){
        if (!te[i].toString().equals("Page")){
            usl.put(te[i].toString(), Filtr.get(te[i].toString()));
        }   
       }
       Integer Page=Integer.parseInt(Filtr.get("Page").toString());
       GetElementsArray tr= new GetElementsArray("mySql","archive_files");
        try {
            data=tr.GetElementsHashMap(usl, null, (Page-1)*200, 200);
        } catch (SQLException ex) {
            Logger.getLogger(ArchiveData.class.getName()).log(Level.SEVERE, null, ex);
        }
       return data;
   }
}
