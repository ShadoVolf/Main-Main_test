/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets;

import servlets.service.SaveIntoBase;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author User
 */
public class DelRowMarker extends HttpServlet {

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
            out.println("<title>Servlet DelRowMarker</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet DelRowMarker at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private static boolean deleteRow(String ID,String t1){
         boolean result = false;
        try {
            SaveIntoBase sv = new SaveIntoBase("mySql","marker");
            result=sv.delete("N", ID);
            SaveIntoBase sv1 = new SaveIntoBase("mySql","psi");
            if (result){
            result=sv1.delete("MSK", t1);
            }
        } catch (SQLException ex) {
            Logger.getLogger(DelRowMarker.class.getName()).log(Level.SEVERE, null, ex);
        }
         return result;
    }
    private static boolean deleteRowFiltr (String ID){
        boolean result = false;
        SaveIntoBase sv = new SaveIntoBase("mySql","Marker_Filtr");
        try {
            result=sv.delete("ID", ID);
        } catch (SQLException ex) {
            Logger.getLogger(DelRowMarker.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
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
        try {
			response.setContentType("application/x-java-serialized-object");

			
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                        String ID=echo.get(0).toString();
                        String msk =echo.get(1).toString();
                        String Type=echo.get(2).toString();
                        String msg = ""; 
                        if (Type.equals("Resonator")){
                            if (deleteRow(ID,msk)){
                                 msg ="Success";
                            }
                            else {
                                msg="Fail";
                            }
                        }
                        else if (Type.equals("Filtr")){
                            if (deleteRowFiltr(ID)){
                                msg ="Success";
                            }
                            else {
                               msg="Fail"; 
                            }
                        }
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(msg);
			oos.flush();
			oos.close();
                        
		} catch (Exception e) {
			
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
