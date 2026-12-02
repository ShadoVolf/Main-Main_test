/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.marker;

/**
 *
 * @author User
 */
public class freqtype {
   public static String changetype (Double t){
       String temp = null;
       boolean yy=false;
       String text=String.valueOf(t);
       boolean k=false;
       int count = 0;
       for (int i=0; i<text.length();i++){
           String h=text.substring(i, i+1);
           
           if(h.equals(".") ||h.equals(",") ){
               k=true;
               count=i;
           }
       }
       if(!k){
           temp=text;
       }
       else{
          
           int count1=0;
           
           for (int j=text.length();j>count;j--){
             if (!text.substring(j-1, j).equals(".") & !text.substring(j-1, j).equals(",") ){  
               if(Integer.parseInt(text.substring(j-1, j))==0){
                 count1++;  
               }
               else {
                   break;
               }
             }
               else{
                 yy=true;
                   break;
               }
           }
           if(yy){
           temp=text.substring(0,text.length()-count1-1);
           }
           else{
            temp=text.substring(0,text.length()-count1);   
           }
       }
       
       return temp;
   }
    
}
