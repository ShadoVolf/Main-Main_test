/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Ugol;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.Dispatcher;
import servlets.service.SaveIntoBase;
import Login.User;

/**
 *
 * @author User
 */
public class DeleteUgolRow extends Dispatcher {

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
            out.println("<title>Servlet DeleteUgolRow</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet DeleteUgolRow at " + request.getContextPath () + "</h1>");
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
      if (ctx.getAttribute("loginuser")!=null){  
        User user =(User)ctx.getAttribute("loginuser");
                    if (user.getAccessLevel()<=8){
                     String temp= request.getParameter("ID");
                     SaveIntoBase tt = new SaveIntoBase("mySql","psi_ugol");
                try {
                    boolean res=tt.delete("ID",temp);
                    if (res){
                        this.forward("/WEB-INF/src/Ugol.jsp", request, response);
                    }
                    else {
                     this.forward("/WEB-INF/src/errorSave.jsp", request, response);   
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(DeleteUgolRow.class.getName()).log(Level.SEVERE, null, ex);
                }
                        
                              
     
                     }
                     
                     }
                    else {
                       this.forward("/WEB-INF/src/errorAccesLevel.jsp", request, response);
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
