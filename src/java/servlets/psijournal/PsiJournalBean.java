/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

/**
 *
 * @author User
 */
public class PsiJournalBean {
  public String getYear(){return Year;}
   public void setYear(String Year){this.Year = Year;}
   private String Year;
    public String getMounth(){return Mounth;}
   public void setMounth(String Mounth){this.Mounth = Mounth;}
   private String Mounth;
   public String getDate(){return Date;}
   public void setDate(String Date){this.Date = Date;}
   private String Date;   
   public String getSpc(){return Spc;}
   public void setSpc(String Spc){this.Spc = Spc;}
   private String Spc; 
   public String getOperator(){return Operator;}
   public void setOperator(String Operator){this.Operator = Operator;}
   private String Operator; 
   public String getSort(){return Sort;}
   public void setSort(String Sort){this.Sort = Sort;}
   private String Sort; 
   public String getMachine(){return Machine;}
   public void setMachine(String Machine){this.Machine = Machine;}
   private String Machine; 
   public String getPage(){return Page;}
   public void setPage(String Page){this.Page = Page;}
   private String Page; 
    public String getType(){return Type;}
   public void setType(String Type){this.Type = Type;}
   private String Type; 
}
