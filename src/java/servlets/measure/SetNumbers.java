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
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author User
 */
public class SetNumbers extends HttpServlet {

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
            out.println("<title>Servlet SetNumbers</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SetNumbers at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
    private  void writeNumbers(Vector n, String filename, String msk, String Machine , int id){
     
     int k=n.size();
       
   
        try {
            
            Connection base = Connect.getConnection("mySql");
            String sql;
            for (int i=0; i<k;i++){
                Vector temp = (Vector) n.get(i);
                sql="Insert into `new_Setup_Numbers` (SetupID,Position,Number,FileName,Machine,MSK) Values ('"+id+"','"+
                        temp.get(0)+"','"+temp.get(1)+"','"+filename+"','"+Machine+"','"+msk+"') ";
             PreparedStatement statement = base.prepareStatement(sql);
            statement.executeUpdate();
            statement.close();
            }

            base.close();
        }
        catch (SQLException ex) {
            
        System.err.print("Error  write numbers string");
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
                        Vector numbers = (Vector) echo.get(0);
                        String filename = (String) echo.get(1);
                        String msk = (String) echo.get(2);
                        String machine = (String) echo.get(3);
                        int id = (Integer)echo.get(4);
                        writeNumbers(numbers,filename,msk,machine,id);
                        String t="Success";  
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
