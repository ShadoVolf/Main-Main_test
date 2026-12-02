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
import servlets.service.GetElementsArray;
import servlets.service.SaveIntoBase;
import servlets.service.SplitString;


/**
 *
 * @author User
 */
public class ChangeChar extends HttpServlet {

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
        GetElementsArray t= new GetElementsArray("mySql","temperatureprofile");
        Vector Fields = new Vector();
        Fields.addElement("ID");
        Fields.addElement("Temperatures");
        try {
            Vector Values=t.GetElements("0","ID" , Fields, "ID");
            for (int i=0;i<Values.size();i++){
                Vector v= (Vector) Values.get(i);
                Vector g=SplitString.split(v.get(1).toString(), ",");
               // String h=SplitString.addSplit(g, " ");
                SaveIntoBase hy=new SaveIntoBase("mySql","temperatureprofile");
                Vector F1=new Vector();
                F1.addElement("Temperatures");
                Vector V1= new Vector();
                //V1.addElement(h);
                hy.update("ID", v.get(0).toString(),F1,V1);
                
            }
        } catch (SQLException ex) {
            Logger.getLogger(ChangeChar.class.getName()).log(Level.SEVERE, null, ex);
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
