/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.marker;

import MSK.RQ.MSK;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import marker.Data;


/**
 *
 * @author User
 */
public class GetText extends HttpServlet {
    private String garmonica;
    private String cp;
   private String korpus;
   private Double freq;
   private String spc;
   private String climat;
   private String Cn;
   
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        try {
            /* TODO output your page here
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet GetText</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet GetText at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
  /*  private Vector getText(String msk){
        Vector textVector = new Vector();
        String text="";
        String text1="";
        String NomKod;
        boolean Anritsu=false;
        
        try {
            
            HashMap mskOptions=getTextOptions.getMskOptions(msk);
            Double cp1=Double.valueOf(mskOptions.get("НагрузочнаяЕмкость").toString());
            cp=freqtype.changetype(cp1);       
            NomKod=mskOptions.get("КодНоменклатуры").toString();
            HashMap options=getTextOptions.getNomOptions(NomKod);
            
            korpus=options.get("Корпус").toString();
            freq=Double.valueOf(options.get("частота").toString());
            String freqt=freqtype.changetype(freq);
            spc=options.get("НомерСпецификации").toString();
            garmonica=options.get("Гармоника").toString();       
            climat=options.get("Всеклиматические").toString();
            Double Cn1=Double.valueOf(options.get("Емкость").toString());
            Cn=freqtype.changetype(Cn1);
            String type1=GetMskCode.getTypeName(options.get("РКНомер").toString());
            if (options.get("наименование").toString().equals("РК533C-50М-QR00139МRev2")){
                type1="3-630-130";
                Anritsu=true;
            }
             if (options.get("наименование").toString().equals("РК533C-100М-QR0138MRev1")){
                type1="3-630-129";
                Anritsu=true;
            }
               if (options.get("наименование").toString().equals("РК533C-100М5-7/QR0180M")){
                type1="201909-09";
                Anritsu=true;
            }
                if (options.get("наименование").toString().equals("РК447-5М (QR0183M-KVG-5M)")){
                type1="205917-03";
                Anritsu=true;
            }
                 if (options.get("наименование").toString().equals("РК447-5М (QR0183M-KVG-5M Rev.1)")){
                type1="205917-01";
                Anritsu=true;
            }
            Vector opt=getTextOptions.getOptions(options.get("РКНомер").toString(),options.get("ТУ").toString()); 
            String korpusID=opt.get(7).toString();
            Integer isType=Integer.parseInt(opt.get(0).toString());
            Integer isKorpus=Integer.parseInt(opt.get(6).toString());
            Integer isCap =Integer.parseInt(opt.get(2).toString());
            Integer isClimat =Integer.parseInt(opt.get(3).toString());
            Integer isSpc =Integer.parseInt(opt.get(4).toString());
            Integer isDop =Integer.parseInt(opt.get(9).toString());
            Integer isGarmonica =Integer.parseInt(opt.get(10).toString());
            if (opt.size()>0){
            String KorpusSql;
             if(Integer.parseInt(korpusID)>0){
              KorpusSql=korpusID;   
            }
            else {
             KorpusSql=korpus;    
            }
            GetElementByID rsf = new GetElementByID("MSSql","НомКорпусы");
            String KorpusString=rsf.get(KorpusSql,"Корпус", "код");
            
            
            if (isType>0){
                if (Anritsu){
                   text1=type1; 
                }
                else if (type1.equals("РК533A") || type1.equals("РК533B") || type1.equals("РК533C") ||  type1.equals("РК533D")){
                   text1=type1.substring(2);
                }
                else {
                    text1=type1;
                }
                
            }
            
            if(isKorpus>0){
                text1=text1+KorpusString+"-"+freqt;
                
            }
            
            else{
                if (Integer.parseInt(garmonica)>1){
                          double temptext=Double.parseDouble(freqt);
                          BigDecimal f=BigDecimal.valueOf(temptext).movePointLeft(3);
                          freqt=f.toString();
                          double ttt=Double.valueOf(freqt);
                          freqt=freqtype.changetype(ttt);
                }
               
                
            }
            if (Integer.parseInt(garmonica)>1){
                if (isDop>0){
                     GetElementByID t1 = new GetElementByID("MSSql","НомРТДополнения");
                     String Dopol=t1.get(options.get("Дополнение").toString(),"Дополнение", "Код");
                  text=freqt +"М-"+Dopol;  
                }
                else{
   
                text=freqt +"M";
                  if (type1.equals("ФП2Р1-731")){
                      if (options.get("текстМаркировки").toString().equals("0")||options.get("текстМаркировки").toString().equals("")){
                          text=FreqKodFormat(mskOptions.get("примечания").toString());
                      }
                      else {
                      text=FreqKodFormat(options.get("текстМаркировки").toString());
                      }
                      
                  }
                }
            }
            else{
                if (isDop>0){
                    GetElementByID t1 = new GetElementByID("MSSql","НомРТДополнения");
                     String Dopol=t1.get(options.get("Дополнение").toString(),"Дополнение", "Код");
                text=freqt +"K-"+Dopol; 
                }
                else{
                 text=freqt+"K";    
                }
            }
            if(isCap>0 & (Float.parseFloat(cp)>0 || Float.parseFloat(Cn)>0)){
            text=text+"-П";
            }
            if(isGarmonica>0){
                text=text+"/"+garmonica;
            }
            if(isClimat>0 & Integer.parseInt(climat)>1){
            text=text+"-В";
            } 
            if (NomKod.equals("101")||NomKod.equals("1038") || NomKod.equals("2338") ){
                text="Г-"+text;
            }
            if(isSpc>0){
                if (isType>0){
                     if (spc!=null & !spc.equals("0")){
                          text1=text1+"-"+spc;
                                 }
                }
                else {
                  if (spc!=null){ 
                      if (type1.equals("РК533C")){
                         text1=spc; 
                      }
                      else {
                       text=spc+"-"+text;    
                      }
                   
                  }
                }
            } 
            
        
        
        }
        }    
        catch (SQLException ex) {
        System.err.print("Error  get marker text");
        ex.printStackTrace();
        }
         if (Anritsu){
           textVector.addElement(text1);
           textVector.addElement(text);
            }
         else 
         {
           textVector.addElement(text);
        textVector.addElement(text1);  
         }

        return textVector;
    }
    */
    
  /*  private String FreqKodFormat(String freqkod){
        String fkf = null;
        String temp;
        if (freqkod.substring(0, 1).equals("(")){
            temp=freqkod.substring(1);
            if (temp.substring(temp.length()-1, temp.length()).equals(")")){
                temp=temp.substring(0,temp.length()-1);
                  
                      
                      
                  }
            }
        else {
            temp=freqkod;
        }
        fkf=temp;
        for (int i=0; i<temp.length();i++){
                       if (temp.substring(i, i+1).equals(",")){
                           fkf=temp.substring(0, i)+"."+temp.substring(i+1);
                           break;
                       }
        }
        
        return fkf;
    }
*/
    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /** 
     * Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
         try {
			response.setContentType("application/x-java-serialized-object");

			
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			String echo = (String) inputFromApplet.readObject();
                        //String Msk;
                        boolean Code;
                        if (echo.contains("-")){
                            //Msk=GetMskCode.getMskKod(echo);
                            Code=false;
                        }else
                        {
                            //Msk=echo;  
                            Code=true;
                            }
                        HashMap MskData=MSK.getMsk(echo, Code);
                        String NomStr=RQ.Nomenklatura.RK.Data.getNomByID(MskData.get("КодНоменклатуры").toString());
                        //Vector t =getText(Msk);  
                        Data d= new Data();
                        HashMap MSK= new HashMap();
                        MSK.put("Nomenklatura", NomStr);
                        MSK.put("MSK", MskData.get("мскРеал").toString());
                        Vector t = new Vector(d.getText(MSK));
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
			oos.flush();
			oos.close();
                       
		} catch (IOException | ClassNotFoundException e) {
		}
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
}
