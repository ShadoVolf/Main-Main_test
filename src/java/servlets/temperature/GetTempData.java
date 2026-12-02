/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.temperature;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import servlets.service.GetElementByID;
import servlets.service.GetElementsArray;
import servlets.service.SplitString;

/**
 *
 * @author User
 */
public class GetTempData extends HttpServlet {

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
        String name=request.getParameter("Name");
        GetElementsArray t = new GetElementsArray("mySql","profiledata");
        GetElementByID code = new GetElementByID("mySql","temperatureprofile");
        
        String res = null;
        try {
             Vector field = new Vector();
            Vector f1=new Vector();
            f1.addElement("Temperatures");
            f1.addElement("code");
            Vector vf = code.getRow(name, "ID", f1);
            Vector temp1=SplitString.split(vf.get(0).toString(), " ");
           // res=SplitString.addSplit(temp1, ",");
            field.addElement("Temperature");
            field.addElement("Time");
            Vector hj=t.GetElements(name, "ProfileIndex", field, "N");
                String time = null;           
                Vector tt = (Vector)hj.get(0);
                 time=tt.get(1).toString();
                 String codes = null;
                 if(vf.get(1)==null){
                     codes="no";
                 }
                 else{
                   codes=vf.get(1).toString();  
                 }
            res=res+"|"+time+"|"+codes;
        } catch (SQLException ex) {
            Logger.getLogger(GetTempData.class.getName()).log(Level.SEVERE, null, ex);
        }
        try {
           out.print(res);         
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
