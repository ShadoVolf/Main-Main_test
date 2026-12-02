/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.nomenklatura.Servlets.Ajax;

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
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


/**
 *
 * @author User
 */
public class GetMskRQ extends HttpServlet {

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
            out.println("<title>Servlet GetMskRQ</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet GetMskRQ at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
             */
        } finally {            
            out.close();
        }
    }
     public static Vector getMsk(String spc){
         Vector msk = new Vector();
            
   
        try {
            
            Connection base = Connect.getConnection("MSSql");
            String sql2="Select * from Номенклатура  where наименование='"+spc+"'";
            PreparedStatement spcst = base.prepareStatement(sql2);
            ResultSet spcrs =spcst.executeQuery();
            spcrs.next();
            
            String sql1 = null;
                sql1="SELECT *  from МСК where КодНоменклатуры='"+spcrs.getInt("номенклатура") +"' Order by мскРеал";
  
            PreparedStatement statement = base.prepareStatement(sql1);
            ResultSet rs = statement.executeQuery();
    
                 while(rs.next()){
                    msk.addElement(rs.getString("мскРеал"));
                 } 
             
            spcst.close();
            statement.close();
            base.close();
        
        
        }
        catch (SQLException ex) {
        System.err.print("Error  get msk RQ");
        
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
                        //String spc = inputFromApplet.readObject();
			Vector echo = (Vector) inputFromApplet.readObject();
                        
                        String spc = (String) echo.get(0);
                         Vector t =getMsk(spc);  
                        OutputStream outstr = response.getOutputStream();
			ObjectOutputStream oos = new ObjectOutputStream(outstr);
			oos.writeObject(t);
			oos.flush();
			oos.close();
                       
		} catch (Exception e) {
		System.out.print(e);	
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
