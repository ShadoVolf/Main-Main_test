/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.measure;

import Admin.DB.Connect.Connect;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author User
 */
public class SetStatus extends HttpServlet {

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
            out.println("<title>Servlet SetStatus</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SetStatus at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private  void setStatusV(int ID){
         
         
   
        try {
           
                Connection base = Connect.getConnection("mySql");
            PreparedStatement statement = base.prepareStatement("Update new_Setup set StatusVisible='0' where ID='"+ID+"'");
            statement.executeUpdate();
            statement.close();
            base.close();
        }
        catch (SQLException ex) {
            
        System.err.print("Error  Update status string");
        }
    }
    private  void setStatus(int ID){
         
       
        try {
            
                Connection base = Connect.getConnection("mySql");
            Locale en = new Locale("en");
            DateFormat sdf = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, en);
            Date datet = new Date();
            String sql="Update new_Setup set Status='Завершено',DateComplete='"+sdf.format(datet)+"' where ID='"+ID+"'";
            PreparedStatement statement = base.prepareStatement(sql);
            statement.executeUpdate();
            statement.close();
            base.close();
        }
        catch (SQLException ex) {
            
        System.err.print("Error  Update status string");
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
        try {
			response.setContentType("application/x-java-serialized-object");

			
			InputStream in = request.getInputStream();
			ObjectInputStream inputFromApplet = new ObjectInputStream(in);
			Vector echo = (Vector) inputFromApplet.readObject();
                        int ID=(Integer) echo.get(0);
                        String tp =(String) echo.get(1);
                        if (tp.equals("Status")){
                            setStatus(ID);
                        }
                        if (tp.equals("StatusVisible")){
                            setStatusV(ID);
                        }
			
                        String msg ="Success";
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
