/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.SyncFiles;

import java.io.File;
import java.io.FilenameFilter;


/**
 *
 * @author User
 */
public class FileMask implements FilenameFilter{
  
  String mask;
  
  FileMask(String Mask){
      mask=Mask;
    
  }
    public boolean accept(File dir, String name) {
        String f=getPointIndex(name);
       if (f.equals(mask)){
           return true;
       } 
       else {
           return false;
       }
             
    
    }
   public static String getPointIndex(String fileName){
      int k=-1;
      String name;
       for (int i=0; i<fileName.length(); i++){
          if (fileName.substring(i, i+1).equals(".")){
              k=i;
              break;
            }
      }
       if (k<0){
           return fileName;
       }
       name=fileName.substring(0, k);


      return name;
   }
}
