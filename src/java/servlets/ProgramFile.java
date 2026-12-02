/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

/**
 *
 * @author User
 */
public class ProgramFile {
  public String getName(){return Name;}
   public void setName(String Name){this.Name = Name;}
   public int getID(){return ID;}
   public void setID(int ID){this.ID = ID;}
   public String getNote(){return Note;}
   public void setNote(String Note){this.Note = Note;}
   public String getRazdel(){return Razdel;}
   public void setRazdel(String Razdel){this.Razdel = Razdel;}
   public String getSubRazdel(){return SubRazdel;}
   public void setSubRazdel(String SubRazdel){this.SubRazdel = SubRazdel;}
   public String getFileName(){return FileName;}
   public void setFileName(String FileName){this.FileName = FileName;}
   public String getAuthorID(){return AuthorID;}
   public void setAuthorID(String AuthorID){this.AuthorID = AuthorID;}
   public String getVersion(){return Version;}
   public void setVersion(String Version){this.Version = Version;}
   public String getDate(){return Date;}
   public void setDate(String Date){this.Date = Date;}
   public long getSize(){return Size;}
   public void setSize(long Size){this.Size = Size;}
   public int getUserID(){return ID;}
   public void setUserID(int ID){this.ID = ID;}
   private int ID;
   private String Name;
   private String Note;
   private String Razdel;
   private String SubRazdel;
   private String FileName;
   private String AuthorID;
   private String Version;
   private String Date;
   private long Size;
  
}
