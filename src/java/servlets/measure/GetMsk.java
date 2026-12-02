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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author User
 */
public class GetMsk extends HttpServlet {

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
            out.println("<title>Servlet GetMsk</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet GetMsk at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    public static Vector getMsk(String spc, int filtr){
         Vector msk = new Vector();
             
   
        try {
            
            Connection base = Connect.getConnection("mySql");
            Statement st = base.createStatement();
            String sql1 = null;
            if (filtr==0){
                sql1="SELECT *  from `psi` where Name='"+spc+"' Order by msk";
                
            }
            if (filtr==1){
                sql1="SELECT *  from `psi` where Name='"+spc+"' and Status='Передано' Order by msk";
                
            }
            if (filtr==2){
                sql1="SELECT *  from `psi` where Name='"+spc+"' and Status='Сдано' Order by msk";
                
            }
            PreparedStatement statement = base.prepareStatement(sql1);
            ResultSet rs = statement.executeQuery();
           
            if (rs.first()){ 
                  msk.addElement(rs.getString(1));
                        
                 while(rs.next()){
                    msk.addElement(rs.getString(1));
                 } 
            }    
            st.close();
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get msk");
        
        }
        
        
        return msk;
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
                        String spc = (String) echo.get(0);
                        int filtr = (Integer) echo.get(1);
                        Vector t =getMsk(spc,filtr);  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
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
