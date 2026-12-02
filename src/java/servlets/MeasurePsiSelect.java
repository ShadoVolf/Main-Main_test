/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import Login.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import servlets.Ugol.PsiUgolBean;
import servlets.archive.ArchiveFiltrBean;
import servlets.psijournal.PsiJournalBean;

/**
 *
 * @author User
 */
public class MeasurePsiSelect extends Dispatcher {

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
            out.println("<title>Servlet MeasurePsiSelect</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet MeasurePsiSelect at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }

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
        ServletContext ctx = getServletContext();
        HttpSession session = request.getSession();
        
      if (session.getAttribute("loginuser")!=null){  
        User user =(User)session.getAttribute("loginuser");
                    if (user.getAccessLevel()<=8){
                     String temp= request.getParameter("Psi");
                     int sw = Integer.valueOf(temp);
                     switch (sw){
                         case 2:
                       this.forward("/WEB-INF/src/psiOld.jsp", request, response);
                             break;
                         case 5:   
                        this.forward("/WEB-INF/src/psi.jsp", request, response);
                             break;
                        case 6:  
                          String Page1=request.getParameter("page");
                         PsiJournalBean temp1 = new PsiJournalBean();   
                          if(user.getAccessLevel()<3){
                         temp1.setOperator("0");
                         }
                         else{
                          temp1.setOperator(String.valueOf(user.getUserID()));   
                         }
                          if (Page1==null){
                                temp1.setPage("1");
                                temp1.setDate("0");
                                temp1.setMounth("0");
                                temp1.setYear("0");
                                temp1.setSort("ID");
                                temp1.setMachine("0");
                                temp1.setSpc("0");
                                temp1.setType("0");
                            }
                         else{
                               temp1=(PsiJournalBean) ctx.getAttribute("psijournal");   
                               temp1.setPage(Page1);   
                             }

                         ctx.setAttribute("psijournal", temp1);
                        this.forward("/WEB-INF/src/Journal.jsp", request, response);
                             break;  
                            
                        case 7:
                             if (user.getAccessLevel()<3){
   
                            this.forward("/WEB-INF/src/TempInterval.jsp", request, response);     
                             } 
                          break;
                        case 8:
                         String Page=request.getParameter("page");
                         
                             ArchiveFiltrBean tt = new ArchiveFiltrBean();
            if (Page==null){
            tt.setPage("1");
            tt.setDate("0");
            tt.setMonth("0");
            tt.setYear("0");
            tt.setSort("0");
            tt.setMachine("0");
            }
            else{
             tt=    (ArchiveFiltrBean) ctx.getAttribute("archiveFiltr");   
             tt.setPage(Page);   
            }
            ctx.setAttribute("archiveFiltr", tt);
            this.forward("/WEB-INF/src/ArchiveFiles.jsp", request, response);    
                              
                          break;
                        case 9:
                            String Page2=request.getParameter("page");
                            PsiUgolBean temp2=new PsiUgolBean();
                           if (user.getAccessLevel()<=8){
                                  if (Page2==null){
                                temp2.setPage("1");
                                temp2.setDate("0");
                                temp2.setMounth("0");
                                temp2.setYear("0");
                                temp2.setSort("ID");
                                temp2.setKonvert("0");
                                temp2.setKorpus("0");
                                temp2.setOsnovanie("0");
                                temp2.setUgol("0");
                                temp2.setZaiavka("0");
                                temp2.setSpc("0");
                                temp2.setElectrod("0");
                                temp2.setKlei("0");
                                temp2.setElectrodW("0");
                                temp2.setType("0");
                            }
                         else{
                               temp2=(PsiUgolBean) ctx.getAttribute("psiugol");   
                               temp2.setPage(Page2);   
                             }

                         ctx.setAttribute("psiugol", temp2);
                            this.forward("/WEB-INF/src/Ugol.jsp", request, response);     
                             }  
                                                       
                         break;   
                            
                     }
                     
                     }
                    else {
                       this.forward("/WEB-INF/src/errorAccesLevel.jsp", request, response);
                    }
        
        }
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
        processRequest(request, response);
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
