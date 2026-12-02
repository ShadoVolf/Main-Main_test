/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.temperature;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.Dispatcher;

/**
 *
 * @author User
 */
public class UpdateTempInterval extends Dispatcher {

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
        String ID=request.getParameter("TempInt");
        String Temp=request.getParameter("editTemp");
                //URLEncoder.encode(request.getParameter("Temp"));
        String Code =request.getParameter("editCode");
        String Time =request.getParameter("editTime");
        if (Code==null){
            Code="";
        }
        if (Time==null){
            Time="10";
        }
        
                 
                Vector Data = new Vector();
                Data.addElement(ID);
                Data.addElement(Temp);
                Data.addElement(Code);
                Data.addElement(Time);
                SaveTempInterval g= new SaveTempInterval();
                
                if (g.Update(Data)){    
       this.forward("/WEB-INF/src/TempInterval.jsp", request, response);
       }
       else{
        this.forward("/WEB-INF/src/errorSave.jsp", request, response);   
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
