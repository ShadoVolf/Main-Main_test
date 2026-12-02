/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

import java.util.HashMap;
import Admin.DB.Read.ID_By_Name;

/**
 *
 * @author dima
 */
public class GetMskCode {
 
     public static String getMskKod(String msk){
        String result = "";
        HashMap temp = new HashMap();
         temp.put("DB", "MSSql");
         temp.put("Table", "МСК");
         temp.put("Name", msk);
         temp.put("Name_Field", "мскРеал");
         temp.put("ID", "мск");
         result=ID_By_Name.get(temp);
  
     return result;

    }
     public static String getTypeKod(String Type){
        String result = "";
        HashMap temp = new HashMap();
          temp.put("DB", "MSSql");
         temp.put("Table", "НомРКНомера");
         temp.put("Name", Type);
         temp.put("Name_Field", "НомерРК");
         temp.put("ID", "Код");
         result=ID_By_Name.get(temp);
  
     return result;

    }
     public static String getTypeName(String Type){
        String result = "";
        HashMap temp = new HashMap();
          temp.put("DB", "MSSql");
         temp.put("Table", "НомРКНомера");
         temp.put("Name", Type);
         temp.put("Name_Field", "Код");
         temp.put("ID", "НомерРК");
         result=ID_By_Name.get(temp);
  
     return result;

    }
}
