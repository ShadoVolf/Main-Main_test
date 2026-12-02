/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

/**
 *
 * @author User
 */
public class SelectUploadBean {
    public String getUploadID(){return UploadID;}
   public void setUploadID(String UploadID){this.UploadID = UploadID;}
   private String UploadID;
    public String getRefreshID(){return RefreshID;}
   public void setRefreshID(String RefreshID){this.RefreshID = RefreshID;}
   private String RefreshID;
}
