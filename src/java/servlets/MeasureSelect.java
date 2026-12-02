/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import Login.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author User
 */
public class MeasureSelect extends Dispatcher {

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
            out.println("<title>Servlet MeasureSelect</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet MeasureSelect at " + request.getContextPath () + "</h1>");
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
         
         HttpSession session = request.getSession();
      if (session.getAttribute("loginuser")!=null){  
        User user =(User)session.getAttribute("loginuser");
                  String temp=request.getParameter("Select");
                  int k=Integer.parseInt(temp);
                  switch (k){
                      case 1:
                        if (user.getAccessLevel()<4){
                     this.forward("/WEB-INF/src/measure.jsp", request, response);
                     }
                     else {
                       this.forward("/WEB-INF/src/errorAccesLevel.jsp", request, response);
                    }
                          break;
                      case 2:
                      if (user.getAccessLevel()<7){
                     this.forward("/WEB-INF/src/techBase.jsp", request, response);
                     }  
                     else {
                       this.forward("/WEB-INF/src/errorAccesLevel.jsp", request, response);
                    } 
                      break;    
                          
                  }
                  
        
        }
      else {
         this.forward("/login.jsp", request, response); 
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
