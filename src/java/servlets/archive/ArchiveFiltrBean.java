/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.archive;

/**
 *
 * @author User
 */
public class ArchiveFiltrBean {
    public String getDate(){return Date;}
   public void setDate(String Date){this.Date = Date;}
   private String Date;
    public String getMonth(){return Month;}
   public void setMonth(String Month){this.Month = Month;}
   private String Month; 
  public String getYear(){return Year;}
   public void setYear(String Year){this.Year = Year;}
   private String Year;
   public String getMachine(){return Machine;}
   public void setMachine(String Machine){this.Machine = Machine;}
   private String Machine; 
   public String getSort(){return Sort;}
   public void setSort(String Sort){this.Sort = Sort;}
   private String Sort; 
   public String getPage(){return Page;}
   public void setPage(String Page){this.Page = Page;}
   private String Page; 
}
